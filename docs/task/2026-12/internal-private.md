# 内部隐私版与上游维护

基线：TencentMusic/Jugg `e3efca1bae3d9f654aba88c5beb1b39bf39288d3`，官方版本 3.6.10。
交付为 Gradle 构建的 Android Studio/IntelliJ 插件 ZIP；用户已确认此形态。

## 约束与已发现证据

- `JuggServer` 创建用户名、Git 项目标识、路径摘要，请求事件/更新接口并写 action.db。
- `IssueReportUploader` 可向公网或自定义后台上传 ZIP；后台可包含原始日志与身份。
- `JuggServerChooser` 恢复历史后台并探测可达性；公网更新与热更新可恢复官方代码。
- 远程 Gradle 经 SSH/rsync 传输源码，必须关闭；本地 Gradle、ADB 与本机 CLI 保留。
- `McpLocalServer` 监听所有网卡且反射任意 Origin，需限制 loopback 并拒绝浏览器 Origin。
- 历史 hot_update JAR 与自定义编译器缓存可绕过新源码，需关闭自动加载。

## 方案

保留上游 API 形态，删除边界内 HTTP、事件采集、后台发现、日志上传与远程源码传输实现。
内部插件使用独立 ID，禁止发布任务与携带 servers.json；诊断入口仅本地脱敏导出。
以 Git 合并保留隐私补丁，提供更新、审计、定向测试、编译、产物检查命令。
生产源码、依赖二进制、构建文件与打包脚本的变化必须重新人工审计后才能编译。

## 验证策略

隐私是可观察契约：HTTP 拦截器记录请求次数为零、上报 lambda 不执行、action.db 不生成、
旧服务器配置不生效、MCP loopback/Origin 与无请求体日志；增加定向回归。
先保存上游行为及失败测试证据，再验证新行为。编译和 ZIP 结构检查补充类型与产物证据。
不改增量编译/部署编排，沿用现有功能；本机未实际启动 IDE/连接设备时不声称端到端验收。

## 执行记录

- 已删除原先 HTTP 请求、后台探测、action.db 写入、远程 SSH/rsync 和热更新安装实现；保留兼容 API 供上游调用链继续编译。
- 内部 ID 为 `com.sickworm.jugg.internal`；官方两个历史 ID 均声明不兼容，避免并行加载或官方更新覆盖。
- 所有诊断目标均解析为本地脱敏导出；UI 无上传选择；遗留服务器配置不生效。
- MCP 仅绑定 `127.0.0.1`；Host/Origin 在 dispatch 前检查，HTTP 层不记录请求/响应正文；本机进程仍可调用。
- Git 完整保留，官方源为 `upstream`，本机两个官方 remote 的 push URL 均为 `DISABLED`。工作流改名禁用。
- `internal/manage.py` 提供 sync、audit、build、verify-zip；904 个生产、二进制、构建和指定测试文件纳入哈希复审。新增/删除/修改输入均阻止构建，显式人工复审后才能更新基线。
- 独立 `internalPrivacy` source set 仅编译 3 个测试文件，`internalPrivacyTest` 不加载上游 KSP/ARouter 编译器夹具。

## 实际验证

- `python3 -m unittest internal.test_manage -v`：3 项通过，覆盖变更/新增/删除门禁、脏工作区禁止同步、ZIP 中后台配置/传输引用拒绝。
- `./gradlew :main:internalPrivacyTest --offline --console=plain --max-workers=4`：9 项通过、0 失败、0 跳过，Gradle 10 秒。覆盖零 HTTP 调用、遥测回调不执行、无 action.db、旧后台设置、远程操作拒绝、诊断脱敏、Origin/Host 校验与回环绑定系统调用。
- 将上游原始 `PublicUpdateChecker`、`IssueReportUploader`、`IssueReportModels`、`McpLocalServer` 编译至独立目录，以相同回归验证：6 项中的 4 项按预期失败（上报尝试、更新外联、Origin 校验、回环绑定）。HTTP 被测试拦截器阻断，未实际上传数据。记录在 `internal/upstream-regression.log`；原始源码证据在 `internal/upstream-evidence.json`。
- `python3 internal/manage.py build`：完整 Gradle 构建成功；Agent 原生/DEX/runtime、所有 IDE 兼容层、main/idea 编译与第三方许可/SBOM/源码清单校验通过，ZIP 检查通过。
- `:idea:publishPlugin :main:prepareInternalServers --dry-run --offline`：按预期失败，明确拒绝 publish 和内置后台打包；日志 `internal/publish-block.log`。`prepareLintJarForPublish` 是本地 Android 打包准备任务，允许正常运行。
- `git diff --check`：通过。源码扫描无原先 `newCall`、`openConnection`、`InetAddress.getByName`、`JSch` 连接调用。
- 最终交付位于 `internal/dist`：ZIP、对应完整修改源码、Git/上游元数据和 SHA-256 清单。提交后的干净构建以 `BUILD.json` 为准。

## 构建环境与边界

使用 JDK 17、Gradle 7.3.3、SDK 33、Build Tools 30.0.3、NDK 27.0.12077973、CMake 3.22.1 与 IntelliJ IC-223.7571.182。已从官方校验列表确认 wrapper JAR，固定 Gradle 分发 SHA-256；中断的 IntelliJ 下载续传后与官方 SHA1 `4d343cadac04a0a31d70f6f96facfaa7f949df01` 匹配，再写入 Gradle 内容缓存。Git LFS 官方二进制校验 SHA-256 后安装到用户目录，仅本仓库启用 filter，三平台 AAPT2 工具已取回。

没有启动用户 IDE 安装此插件或连接真机验收，没有运行全量测试。没有改变本地增量编译/部署编排；保留的本地日志、ADB、MCP、用户脚本及用户主动加载的 CLI 编译器仍具有本地调试能力。本补丁不约束 IDE 自身、业务 Gradle 脚本或其他插件的联网。源码哈希门禁要求人工审计，不承诺自动识别所有未来隐私风险。

## 文档依据与同步

实际读取的前置文档：`AGENTS.md`、`00_overview.md`、`99_index.md`、`98_code_map.md`、`05_utilities.md`、`06_testing.md`、`08_mcp_design.md` 和 `10_wiki_authoring.md`；构建工具准备使用 android-cli 技能。

已同步内部维护手册、根 README、概览/公共工具/代码地图/MCP 知识库，以及中英文安装、问题反馈、后台诊断 Wiki。Wiki 的安装渠道与上传说明原先会引导使用官方更新和上传，现已标注或替换为内部行为；核心编译/部署 Wiki 无变化。被移除的上游外联能力测试保留为忽略的参考，内部拒绝行为由独立隐私回归负责。
