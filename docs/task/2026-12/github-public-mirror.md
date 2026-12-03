# GitHub 公开仓库托管

用户指定在现有账号 `rendonglugit` 下新建公开仓库 `jugg-internal`，用于管理源码及下载已构建插件。

## 交付与边界

- 只发布当前内部补丁分支及其完整祖先历史，不推送官方其他分支，不重新启用上游自动发布 workflow。
- 仓库默认分支为 `feature/internal-private`，初始已验证二进制对应 `e00bd8d32c25a300ee3609a04c8aa4bda1c3e092`。
- 原始 `origin`/`upstream` 的禁止 push 设置保留；新增 `internal` remote 指向本公开仓库。
- Release 附上已有 ZIP、精确对应源码包、构建元数据与 SHA-256 清单，避免 100 MiB 以上产物进入普通 Git 对象。
- 不发布构建日志、本机设置或凭据；GitHub 身份凭据仅通过系统 Git credential helper 在内存中复用。

## Hot reload 事实核对

`JuggDeployData.deployType` 的 `HOT_RELOAD` 路径、`deploy/run/applychanges/JuggDeployer.codeSwap/fullSwap`、
`DirectHotReloadWriter` 及 Android Agent 源码均未被隐私补丁修改；应用本地 hot reload 保留。
`JuggHotUpdateDownloader` 处理插件自身远程 JAR 更新，已禁用；SSH/rsync 远程编译等其他限制也保留。
根 README 与内部手册明确区分两者，不将当前版本描述为仅关闭上传且其他能力全部相同。

## 验证与依据

实际读取 `00_overview.md`、`99_index.md`、`98_code_map.md`、`05_utilities.md`、`06_testing.md`、
`03_deploy_core.md`，以及上述部署/更新代码与已有 `internal/dist/BUILD.json`。
本次仅维护托管和说明文档，采用静态差异、审计基线、产物 SHA-256、远端分支/可见性/Release 资产核对；
不增加文档字符串单测、不重复编译已有验证产物、不声称新完成 IDE/真机测试。

首次可复现二进制的 SHA-256：

- ZIP：`40c181434dedc288fe86646fda9d3f4b7913487da7fbe03f085971643b453136`。
- 源码包：`90dc929d392efcf03b0eac880d30dffc4c9dd79c7d44db95e08b5743c7d587ca`。

安装和上游合并方法由 `internal/README.md` 承载；本次没有改变产品行为，无需修改 Wiki 或架构知识库。
