# 从运行中的后端导出接口清单，生成 docs/design/interfaces.md
# 用法：pwsh -File docs/defense/tools/export-openapi.ps1 -BaseUrl http://localhost:8080 -OutFile docs/design/interfaces.md

param(
    [string]$BaseUrl = "http://localhost:8080",
    [string]$OutFile = "docs/design/interfaces.md"
)

$ErrorActionPreference = "Stop"
$json = Join-Path $env:TEMP ("openapi-" + [Guid]::NewGuid().ToString("N") + ".json")
& curl.exe -s "$BaseUrl/v3/api-docs" -o $json
if (-not (Test-Path -LiteralPath $json)) { throw "无法从 $BaseUrl/v3/api-docs 获取接口文档" }

$api = Get-Content -LiteralPath $json -Raw -Encoding UTF8 | ConvertFrom-Json
$rows = foreach ($p in $api.paths.PSObject.Properties) {
    foreach ($m in $p.Value.PSObject.Properties) {
        [pscustomobject]@{
            Method  = $m.Name.ToUpper()
            Path    = $p.Name
            Tag     = if ($m.Value.tags) { $m.Value.tags[0] } else { "其他" }
            Summary = if ($m.Value.summary) { $m.Value.summary } else { "" }
        }
    }
}

$sb = [System.Text.StringBuilder]::new()
[void]$sb.AppendLine("# 接口文档")
[void]$sb.AppendLine()
[void]$sb.AppendLine("> 本文件由 ``docs/defense/tools/export-openapi.ps1`` 从运行中的 ``/v3/api-docs`` 自动导出，共 **$($rows.Count)** 个操作。")
[void]$sb.AppendLine("> 交互式文档：后端启动后访问 ``$BaseUrl/swagger-ui.html``；Postman 集合见 ``docs/api/campus-overflow.postman_collection.json``。")
[void]$sb.AppendLine()
[void]$sb.AppendLine("## 全局约定")
[void]$sb.AppendLine()
[void]$sb.AppendLine("- 所有接口前缀 ``/api/v1``，返回 JSON；错误体为 RFC 9457 Problem Details（``type``/``title``/``status``/``detail``/``instance``）。")
[void]$sb.AppendLine("- 写操作必须带 ``X-XSRF-TOKEN``，值取自登录后 Cookie ``XSRF-TOKEN``（双提交）。")
[void]$sb.AppendLine("- 认证用 HttpOnly ``SESSION`` Cookie，不返回 token；登出即使会话失效。")
[void]$sb.AppendLine("- 分页参数 ``page`` 从 1 开始，``size`` 默认 20；返回 ``{items,total,page,size}``。")
[void]$sb.AppendLine("- 统一错误码见 ``docs/错误码.md``；权限不足返回 403，未登录返回 401，乐观锁冲突返回 409。")
[void]$sb.AppendLine()

foreach ($group in ($rows | Group-Object Tag | Sort-Object Name)) {
    [void]$sb.AppendLine("## $($group.Name)")
    [void]$sb.AppendLine()
    [void]$sb.AppendLine("| 方法 | 路径 | 说明 |")
    [void]$sb.AppendLine("| --- | --- | --- |")
    foreach ($r in ($group.Group | Sort-Object Path)) {
        [void]$sb.AppendLine("| ``$($r.Method)`` | ``$($r.Path)`` | $($r.Summary) |")
    }
    [void]$sb.AppendLine()
}

$full = [IO.Path]::GetFullPath($OutFile)
$parent = Split-Path -Parent $full
if (-not (Test-Path -LiteralPath $parent)) { New-Item -ItemType Directory -Path $parent > $null }
[IO.File]::WriteAllText($full, $sb.ToString(), (New-Object Text.UTF8Encoding($true)))
Write-Output ("已生成 {0}（{1} 个操作）" -f $OutFile, $rows.Count)
Remove-Item -LiteralPath $json -Force
