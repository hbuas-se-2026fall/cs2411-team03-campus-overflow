package com.campusoverflow.bootstrap.demo;

import com.campusoverflow.bootstrap.outbox.OutboxRelay;
import com.campusoverflow.bootstrap.outbox.OutboxRelayGate;
import com.campusoverflow.identity.api.IdentityApi;
import com.campusoverflow.identity.application.AdminUserService;
import com.campusoverflow.identity.application.CourseService;
import com.campusoverflow.identity.application.CreateCourseCommand;
import com.campusoverflow.identity.application.CreateStaffCommand;
import com.campusoverflow.identity.application.RegisterUserCommand;
import com.campusoverflow.identity.application.UserRegistrationService;
import com.campusoverflow.identity.domain.CourseRole;
import com.campusoverflow.qa.application.command.AnswerCommandService;
import com.campusoverflow.qa.application.command.CommentService;
import com.campusoverflow.qa.application.command.PostCommentCommand;
import com.campusoverflow.qa.application.command.PostQuestionCommand;
import com.campusoverflow.qa.application.command.QuestionCommandService;
import com.campusoverflow.qa.application.command.VoteService;
import com.campusoverflow.qa.domain.TargetType;
import com.campusoverflow.reputation.application.BountyService;
import com.campusoverflow.shared.security.Actor;
import com.campusoverflow.shared.security.Role;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * 演示数据（仅 demo profile 生效）：一门课、6 个账号、20 个问题，覆盖提问→回答→投票→认证→采纳→评论→悬赏→悬赏结算全链路。
 * 通知中心因此同时出现「回答被采纳」「获得徽章」「悬赏获奖」三类通知，便于课堂演示与验收。
 * 课堂演示与验收时可直接登录查看效果；所有账号密码均为 {@value #PASSWORD}。
 */
@Component
@Profile("demo")
public class DemoDataSeeder implements ApplicationRunner {

    public static final String PASSWORD = "Campus2026";
    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final IdentityApi identity;
    private final UserRegistrationService registration;
    private final AdminUserService admins;
    private final CourseService courses;
    private final QuestionCommandService questions;
    private final AnswerCommandService answers;
    private final VoteService votes;
    private final CommentService comments;
    private final BountyService bounties;
    private final OutboxRelayGate relayGate;
    private final OutboxRelay relay;

    public DemoDataSeeder(IdentityApi identity, UserRegistrationService registration, AdminUserService admins,
                          CourseService courses, QuestionCommandService questions, AnswerCommandService answers,
                          VoteService votes, CommentService comments, BountyService bounties,
                          OutboxRelayGate relayGate, OutboxRelay relay) {
        this.identity = identity;
        this.registration = registration;
        this.admins = admins;
        this.courses = courses;
        this.questions = questions;
        this.answers = answers;
        this.votes = votes;
        this.comments = comments;
        this.bounties = bounties;
        this.relayGate = relayGate;
        this.relay = relay;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (identity.findByDisplayName("系统管理员").isPresent()) {
            log.info("演示数据已存在，跳过初始化");
            return;
        }
        // 播种期间暂停发件箱中继（#96）：两者同时写 outbox_event / 通知 / 声誉表会互相等锁，
        // 偶发死锁会把播种事务当牺牲品回滚，表现为"后端启动即退出"。
        // 播完立刻恢复，期间产生的事件在恢复后由中继按 id 顺序正常投递。
        relayGate.runPaused(this::seed);
    }

    private void seed() {
        Actor system = new Actor(0L, "system", Role.ADMIN); // 引导用虚拟主体，仅用于创建第一个管理员

        long adminId = admins.createStaff(system, new CreateStaffCommand("admin01", "系统管理员",
                "admin@campus.edu.cn", PASSWORD, Role.ADMIN, "信息中心"));
        Actor admin = new Actor(adminId, "系统管理员", Role.ADMIN);

        long teacherId = admins.createStaff(admin, new CreateStaffCommand("T2001", "王老师", "wang@campus.edu.cn",
                PASSWORD, Role.TEACHER, "计算机工程学院"));
        long taId = admins.createStaff(admin, new CreateStaffCommand("TA3001", "李助教", "li@campus.edu.cn",
                PASSWORD, Role.TA, "计算机工程学院"));
        Actor teacher = new Actor(teacherId, "王老师", Role.TEACHER);
        Actor ta = new Actor(taId, "李助教", Role.TA);

        long mingId = registration.register(new RegisterUserCommand("2023001", "小明", "ming@campus.edu.cn",
                PASSWORD, "计算机工程学院", "计科2301"));
        long hongId = registration.register(new RegisterUserCommand("2023002", "小红", "hong@campus.edu.cn",
                PASSWORD, "计算机工程学院", "计科2301"));
        long gangId = registration.register(new RegisterUserCommand("2023003", "小刚", "gang@campus.edu.cn",
                PASSWORD, "计算机工程学院", "计科2302"));
        Actor ming = new Actor(mingId, "小明", Role.STUDENT);
        Actor hong = new Actor(hongId, "小红", Role.STUDENT);
        Actor gang = new Actor(gangId, "小刚", Role.STUDENT);
        List.of(mingId, hongId, gangId).forEach(id -> admins.verify(admin, id));
        // 开户事件（UserRegistered）要靠中继投递才会被声誉上下文消费。暂停窗口内由播种线程自己推一次，
        // 后面的 bounties.open 才不会撞上"声誉账户不存在"（DemoDataSeederIT 就是在这一步暴露的）。
        relay.relayOnce();

        long courseId = courses.create(teacher, new CreateCourseCommand("CS2001", "数据结构", "2026-秋"));
        courses.join(ta, courseId);
        courses.assignRole(teacher, courseId, taId, CourseRole.TA);
        List.of(ming, hong, gang).forEach(s -> courses.join(s, courseId));

        long q1 = questions.post(ming, new PostQuestionCommand(courseId, "红黑树插入新节点后为什么必须旋转？",
                """
                课上讲到红黑树插入后要做变色和旋转，我理解变色是为了维持“红节点不能相邻”，
                但是为什么某些情况下仅靠变色不够、一定要旋转？有没有一个直观的解释方式？

                ```java
                void insertFixup(Node z) { /* ... */ }
                ```
                """, List.of("数据结构", "红黑树")));

        long a1 = answers.submit(hong, q1, """
                关键在于**黑高**这个不变量：变色只能在局部交换红黑属性，不能改变某条路径上的黑节点个数分布；
                当“父节点与叔节点”颜色不同（叔节点为黑）时，单纯变色会破坏黑高平衡，只能通过旋转把子树结构改成
                可以合法变色的形态。可以这样记：**叔红变色、叔黑旋转**。
                """);
        answers.submit(teacher, q1, """
                补充一个动手的办法：用 5、3、7、1、2 这个序列手工插入一遍，
                在每一步画出树并标注黑高，你会看到第 5 个元素插入时不旋转必然出现两个相邻红节点。
                """);

        votes.cast(gang, TargetType.ANSWER, a1, 1);
        votes.cast(ming, TargetType.ANSWER, a1, 1);
        votes.cast(gang, TargetType.QUESTION, q1, 1);
        answers.endorse(teacher, a1);
        answers.accept(ming, q1, a1);
        comments.post(gang, new PostCommentCommand(TargetType.ANSWER, a1, null, "@小红 “叔红变色、叔黑旋转”这个口诀太好记了，谢谢！"));

        long q2 = questions.post(gang, new PostQuestionCommand(courseId,
                "Spring Boot 中 @Transactional 为什么在同类方法调用时会失效？",
                """
                我在 Service 里写了 `public void a() { b(); }`，其中 `b()` 上标了 `@Transactional`，
                但是抛异常后数据并没有回滚。换成从另一个 Bean 调用 `b()` 就正常了，这是为什么？
                """, List.of("java", "spring-boot", "事务")));
        bounties.open(teacher, q2, 50, 7);
        long a2 = answers.submit(hong, q2, """
                因为 `@Transactional` 依赖 AOP 代理：同类内部调用 `b()` 走的是 `this`，不经过代理，
                事务拦截器根本没有机会介入。把 `b()` 拆到另一个 Bean、注入自身代理，
                或者用 `TransactionTemplate` 显式控制事务边界，三种做法都能解决。
                """);
        votes.cast(ming, TargetType.ANSWER, a2, 1);
        answers.accept(gang, q2, a2); // 采纳后悬赏 50 分自动结算 → 小红收到「悬赏获奖」通知

        questions.post(hong, new PostQuestionCommand(courseId, "MySQL 的 ngram 全文索引是如何支持中文检索的？",
                """
                默认的全文索引按空格分词，对中文几乎无效。课程项目里用到了 `WITH PARSER ngram`，
                想知道它的分词粒度 `ngram_token_size` 如何影响检索效果和索引体积？
                """, List.of("mysql", "全文检索")));

        // 答辩演示数据集：模板要求种子数据不少于 20 个问题，这里补齐到 20 个，覆盖课程与技术标签。
        Actor[] askers = {ming, hong, gang};
        String[][] moreQuestions = {
                {"ArrayList 扩容时为什么是 1.5 倍而不是 2 倍？",
                        "源码里写的是 oldCapacity + (oldCapacity >> 1)。选 1.5 倍和 2 倍，在内存占用与数组复制次数上分别有什么权衡？",
                        "java,集合"},
                {"HashMap 为什么用红黑树而不是 AVL 树？",
                        "链表长度到 8 会转成红黑树。既然都要平衡，为什么不用更严格的 AVL 树？",
                        "数据结构,哈希"},
                {"TCP 三次握手为什么不能简化成两次？",
                        "如果只做两次握手，服务端如何确认客户端真的收到了自己的 SYN-ACK？请举一个失效场景。",
                        "网络,tcp"},
                {"进程与线程的上下文切换开销差在哪里？",
                        "都说线程切换比进程轻，具体轻在哪几个部分？页表和 TLB 在其中起什么作用？",
                        "操作系统,并发"},
                {"索引失效的常见场景有哪些？",
                        "建了索引但 EXPLAIN 里 type 还是 ALL，一般是因为什么？隐式类型转换也会导致失效吗？",
                        "mysql,索引"},
                {"Redis 缓存穿透、击穿、雪崩分别怎么防？",
                        "这三个概念经常被混用。各自对应的场景和防范手段是什么？布隆过滤器应该用在哪一个？",
                        "redis,缓存"},
                {"Git rebase 和 merge 该在什么场景用？",
                        "团队里有人坚持 rebase 保持线性历史，有人习惯 merge。公共分支和个人分支的推荐做法分别是什么？",
                        "git,协作"},
                {"单元测试里 Mock 和 Spy 的区别是什么？",
                        "两者都能替换真实依赖，但一个默认什么都不做、一个默认走真实实现。实际写测试时如何选择？",
                        "测试,java"},
                {"React 中 useEffect 的依赖数组漏写会怎样？",
                        "依赖数组漏了某个状态变量，会出现闭包拿到旧值的问题吗？如何定位这类 bug？",
                        "前端,react"},
                {"Docker 镜像分层是怎么复用已有层的？",
                        "每次改一行代码都重新拉几百兆依赖很慢。多阶段构建和层缓存具体是怎么配合的？",
                        "docker,部署"},
                {"JVM 的 G1 和 CMS 该怎么选？",
                        "低延迟场景下，G1 的可预测停顿模型相比 CMS 优势在哪？JDK 21 还应该考虑 CMS 吗？",
                        "java,jvm"},
                {"B+ 树为什么比 B 树更适合做数据库索引？",
                        "两者都是多路平衡树。B+ 树把所有数据放在叶子节点、叶子之间再加链表，这个设计解决了什么问题？",
                        "数据结构,数据库"},
                {"乐观锁和悲观锁在并发写场景下怎么选？",
                        "冲突少的时候乐观锁更划算，冲突多呢？版本号冲突后的重试应该如何限制？",
                        "并发,数据库"},
                {"静态方法能被 Spring AOP 代理吗？",
                        "给静态方法加 @Transactional 没有任何效果，是因为代理机制本身不支持，还是调用的方式不对？",
                        "spring-boot,aop"},
                {"REST 分页用 page/size 还是 cursor？",
                        "偏移分页在数据变动时会出现重复或漏项，游标分页怎么解决？代价是什么？",
                        "接口设计,性能"},
                {"为什么日志里不建议用字符串拼接？",
                        "log.info(\"user=\" + id) 和 log.info(\"user={}\", id) 在性能与可读性上差异有多大？",
                        "java,日志"},
                {"前端打包体积过大该从哪里下手？",
                        "首屏加载的 JS 有 500 KB 以上，除了拆包还有哪些手段？如何量化优化前后的收益？",
                        "前端,性能"}
        };
        long[] moreIds = new long[moreQuestions.length];
        for (int i = 0; i < moreQuestions.length; i++) {
            moreIds[i] = questions.post(askers[i % askers.length], new PostQuestionCommand(courseId,
                    moreQuestions[i][0], moreQuestions[i][1], List.of(moreQuestions[i][2].split(","))));
        }
        long a4 = answers.submit(teacher, moreIds[1], """
                AVL 树要求左右子树高度差不超过 1，查询略快但插入删除的旋转次数明显更多；
                HashMap 的读写比例远高于增删比例，红黑树用更宽松的平衡换来更少的调整，整体更划算。
                """);
        votes.cast(ming, TargetType.ANSWER, a4, 1);
        long a5 = answers.submit(ta, moreIds[5], """
                穿透是查不存在的数据，用布隆过滤器或空值缓存挡住；击穿是热点 key 过期，用互斥锁或逻辑过期；
                雪崩是大量 key 同时失效，靠过期时间加随机抖动和降级预案。
                """);
        votes.cast(hong, TargetType.ANSWER, a5, 1);
        votes.cast(ming, TargetType.QUESTION, moreIds[5], 1);
        comments.post(gang, new PostCommentCommand(TargetType.ANSWER, a5, null, "三类问题终于分清了。"));

        log.info("演示数据初始化完成：管理员 admin01 / 教师 T2001 / 助教 TA3001 / 学生 2023001-2023003，密码 {}", PASSWORD);
    }
}
