# Jugg Internal：纯本地编译加速版

## 目标及验证前证据

基于公开分支 `0911870b376bf473f7f16aaae77f49bed37590f6`（上游复审 3.6.11）。上轮下载实际历史插件 ZIP 与源码包，核对资产哈希、3270 文件含 3 个 LFS 内容和 904 复审哈希。未发现已关闭的原官方上传调用恢复。但发布包实际 Python CLI 在未排除 localhost 代理时请求被本地模拟代理收到；发布 ZIP 编译出的 XmlParser 在 JDK21 上访问了模拟外部 DTD。MCP 仍默认启动且无鉴权、遗留 SSH 信息可由用户确认后返回、ASK AI 会复制 APK/日志/状态。未使用真实业务资料测试，没有证据表明曾发生实际业务上传。

## 方案

- 仅保留本地 Android Studio 编译/部署、Gradle 基线、增量编译、必要日志和应用热重载。关闭 MCP listener、工具分发入口和设备端视图树 socket；递增设备 agent 版本到 1.0.94，避免缓存旧 runtime。
- Python/JVM CLI 拒绝运行，Agent Skills/Hooks/Codex 权限规则及更新入口失效，插件 ZIP 排除脚本资源，移除历史安装对话框、安装器及更新器的写文件实现、旧功能成功用例，以禁用合同测试替代；不修改用户旧安装文件。
- 禁用 ASK AI、自动失败证据与诊断包导出；保持正常编译完成回调和输出。移除 UI 入口。
- 关闭 remote SSH info、远程配置密钥复制、远程命令、显式 CLI 自定义编译器加载；遗留配置转本地，保存时清除远程字段。保留本地编译命令。
- 统一 XML 安全解析与序列化，禁用 DOCTYPE、外部实体、外部 DTD/Schema 和 XInclude，安全功能配置失败不降级。
- 移除生产 HTTP/SSH 客户端（旧测试依赖仅 test scope），维护构建器拒绝含禁用入口、网络库、CLI 技能包的 ZIP；分发构建必须从干净的已提交源创建仅含跟踪文件的归档。上游 workflow 保持禁用，保留独立 plugin ID 和许可。
- 普通项目 Gradle 依赖下载、IDE 自身联网、用户构建脚本、其他插件不在本插件控制范围。旧 CLI/hooks/规则及历史调查数据在用户电脑需单独迁移；不自动删除。

## 验证

已复现问题后定向验证：JDK17/Kotlin 1.9.23 定向编译四个 XML parser 及测试，14 项 JUnit 全部通过（含本地 HTTP sink 0 次请求、文件 marker 拒绝、合法 Manifest/Compose 及 init script 回归）；Python CLI 判定和 hook 回归包含代理环境下不发请求的新增测试；维护脚本测试覆盖脏分发、禁止资源/传输、复审门禁。

完整 Gradle 插件构建、分发 ZIP 校验和真实 IDE/设备验证须分别确认，不能用定向测试推定全部功能已通过。当前未启动用户 IDE 或连接真实设备。具体构建状态以实际发布产物及 BUILD.json 为准；没有新 ZIP 时不得安装旧 ZIP 充当加固版。

## 依据

AGENTS.md，ai_knowledge/00_overview.md、99_index.md、98_code_map.md、05_utilities.md、06_testing.md、08_mcp_design.md、10_wiki_authoring.md、03_runtime_jvmti.md；JuggManager、CLI/AI/MCP/remote 配置入口、XML parse/transform、发布脚本与实际历史包审计。
