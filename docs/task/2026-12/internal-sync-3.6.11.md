# Jugg Internal 同步官方 3.6.11

## 差异与目标

- 核对日期：2026-12-07；官方默认分支为 `main`，没有 `master` 分支。
- 旧官方基线：`e3efca1bae3d9f654aba88c5beb1b39bf39288d3`，内部代码版本 3.6.10。
- 新官方基线：`4f185477a5616c6c4f79d236c8c8d547773cc934`，与正式 tag `3.6.11` 相同。
- 同步前内部 HEAD：`6195c730f7c669fb1dfd20077cd3a1981bd59331`；内部相对官方新增 2 个提交、缺少 2 个官方提交。
- 官方增量为 10 个文件、229 行新增、19 行删除：2 个生产 Kotlin 文件、2 个测试文件、版本/更新日志及官方方案。
- `d9b6df07b` 修复同物理根目录 KMP 源集编译配置错配及 KMP 测试源集过滤；`4f185477a` 更新为 3.6.11。
- 3.6.11 changelog 还列出 aapt2 句柄占用修复，但旧基线 e3efca1ba 已包含它，不将其重复算作本次新增功能。

## 合并与隐私复审

通过正常非快进 merge 保留历史，合并提交 `5461f600e`，没有冲突。没有整文件覆盖内部补丁。
版本自动更新为 3.6.11，内部版本后缀、独立插件 ID、审计/打包接线保留。

逐项审查官方增量：`BaseCompiler` 只改变模块身份解析与分组；`ModulePathMergePolicy` 只增加 JVM 测试源集识别。
没有网络、上传、后台探测、凭据读取、动态下载/加载或新二进制依赖；官方没有修改本地部署/Agent 链路。
内部 server/diagnostics、远程编译拒绝、MCP 回环与 Origin/Host 边界、插件自身热更新禁用及后台配置排除均无变化。
合并后 `audit` 首先按预期拒绝 3 个改变的生产/构建输入，记录在 `internal/upstream-3.6.11-audit-before.log`；
复审后才接受新哈希，基线指向上述新官方 SHA。

## 可重复维护

新增 `internal/UPDATE_PROMPT.md`，使新对话可通过仓库、基线与真实日志恢复上下文，完成比较、合并、审计、测试、构建和发布。
`sync` 的自动合并信息改为仓库规定的英文双 tag 格式；不改变 fetch/merge/审计拒绝流程。
同步知识库中的源集身份与测试过滤机制；本次没有新增用户操作或修改 Wiki 支持范围。

## 验证选择与执行

复用上游 `BaseCompilerTest` 和 `ModulePathMergePolicyTest`，覆盖 KMP 精确源集、同目录多模块、旧快照恢复和测试模块过滤；
补充已有 AndroidTest/APK 归属、项目信息合并与增量编排 Flow 回归，避免只证明新场景。
保留内部隐私/诊断 9 项回归及维护脚本检查，构建并检查 IDE ZIP、源码、许可和校验清单。
本次属于已有上游修复同步，不新增锁定实现细节的形式测试。

第一轮离线验证因上游完整测试任务的 KotlinPoet/KSP 夹具未缓存而失败；这是依赖条件失败，不是源码或断言失败。
通过启用网络补齐依赖改变失败条件，并安装 TestGlobal 要求的 Android SDK 30；日志分别保留在 `internal/upstream-3.6.11-tests.log` 和 `internal/upstream-3.6.11-tests-online.log`。

最终验证结果：

- `python3 -m unittest internal.test_manage -v`：3 项通过。
- `:main:internalPrivacyTest`：9 项通过，0 失败/错误/跳过。
- `:main:test --tests '*BaseCompilerTest' --tests '*ModulePathMergePolicyTest' --tests '*ModuleApkBelongsUtilsAndroidTestTest' --tests '*JuggProjectInfoMergerAndroidTestTest'`：分别 7、21、10、17 项，共 55 项通过，0 失败/错误/跳过；包含上游新增 KMP 回归。补齐依赖后的 Gradle 命令耗时 2m35s。
- `:main:test --tests '*IncrementalCompilerHelperTest' --offline`：18 项本地增量编排 Flow 回归通过，覆盖成功/失败、依赖传播、续轮、重试、取消及降级边界，Gradle 8 秒。属于本地 mock/model 编排验证，不冒充真机 L3。
- `python3 internal/manage.py build --offline`：离线构建通过，Gradle 24 秒；生成 3.6.11 内部 ZIP，Agent/IDE 兼容层、main/idea 编译、第三方许可/SBOM/源码清单和 ZIP 隐私边界检查通过。
- `git diff --check`：通过。官方正式 Release API 确认 3.6.11，发布时间为 2026-12-04。
- `adb devices -l`：没有连接设备，未运行需要真实设备的 L3/IDE 安装回归。不宣称本次已实测 hot reload，亦不将版本同步解释为已定位或解决先前的原生/备用热更新失败。

交付采用提交后的干净重建，以 `internal/dist/BUILD.json` 的 revision、dirty=false 和 upstream_reviewed 为最终溯源。
上传只推送自有公开仓库的维护分支；新建唯一内部 Release，四个附件的大小和服务端 SHA-256 全部核对后才发布，保留旧版本。
最终公开版本元数据与附件可直接从仓库 Releases 核对，日志不进入 Git 或公开发布。

## 依据

实际读取 AGENTS、00_overview、99_index、98_code_map、05_utilities、06_testing、02_compile_core，
官方 KMP 方案、两个生产文件及回归用例、内部维护/打包脚本和隐私测试。SDK 准备使用 android-cli 技能。
