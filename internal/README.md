# Jugg 内部隐私版

这是 Android Studio/IntelliJ 插件，由 Gradle 构建成 ZIP。官方源码和完整历史保留在本仓库；
`upstream` 指向 `https://github.com/tencentmusic/jugg.git`，内部改动位于 `feature/internal-private`。
原始工作区的 `origin`/`upstream` 仍指向官方且禁止 push；`internal` remote 用于推送本公开仓库。

## GitHub 管理与下载

- 公开源码：[rendonglugit/jugg-internal](https://github.com/rendonglugit/jugg-internal)。
- 插件 ZIP、对应源码和校验清单：[Releases](https://github.com/rendonglugit/jugg-internal/releases)。
- 默认分支：`feature/internal-private`。名称沿用已有内部补丁分支；仓库可见性为公开。
- 保留上游 Git 历史、许可证、第三方声明及 Git LFS 文件；官方更新通过合并引入并重新审计。

新机器先安装 Git LFS，再执行：

```sh
git clone --branch feature/internal-private https://github.com/rendonglugit/jugg-internal.git
cd jugg-internal
git lfs install --local
git lfs pull origin feature/internal-private
git remote add upstream https://github.com/tencentmusic/jugg.git
git remote set-url --push upstream DISABLED
git fetch upstream main
git update-ref refs/internal/upstream upstream/main
python3 internal/manage.py audit
```

首次编译前仍需按下文准备 JDK 17 与 Android 工具链。新 clone 的 `origin` 指向本仓库，可正常 push；
原始工作区使用 `git push internal feature/internal-private`。两者均保留 `upstream` 作为官方只读源。

## Hot reload 与已禁用能力

本地 Android 应用的增量编译、code swap、resource/full swap 与 hot reload 保留；
其实际适用条件及需要重启/重新安装的场景仍遵循官方实现。本分支未修改该部署链路，尚未完成 IDE/真机验收。

“插件自身热更新”是从服务器下载并加载新的插件 JAR，与应用 hot reload 是两条链路。
当前构建关闭了前者，同时关闭官方插件更新、SSH/rsync 远程源码编译、后台申请、CLI/MCP、ASK AI、诊断导出及配置驱动的编译器下载。
因此本版本的差异超出“仅关闭统计上传”，完整清单如下。

## 当前官方基线与下次维护

当前官方基线为 **4.0.9**，目标提交 `0a656bd6a4dcf8fdff97e58567a1fec02cf0215e`（2026-12-30 21:58 +08:00；2026-12-31 核实 main / dev-latest 同指向）。
上次已验证的内部版本是 3.6.11（官方 `4f185477a5616c6c4f79d236c8c8d547773cc934`），此次跨越 416 个上游提交。
保留本地编译、部署、应用 hot reload 和新的编译缓存能力；禁用所有官方联网及 AI/CLI 特性。
官方 4.0.9 改为点击 ASK AI 时才收集失败现场，investigations / diagnostics 过期 7 天，独立 CLI 增加清理。
内部版仍不生成任何 AI 快照，IDE 保留本地过期清理并拒绝跟随符号链接；独立 CLI 仍不可用。

新对话直接使用 **[无上下文同步 Prompt](UPDATE_PROMPT.md)**。它包含仓库身份、不可丢失的内部补丁、
差异分析、测试/构建、提交和 GitHub Release 发布步骤。复制前可按需要删去推送/发布授权。
本次变动与验证边界见 [4.0.9 同步记录](../docs/task/2026-12/internal-sync-4.0.9.md)。历史 [3.6.11 记录](../docs/task/2026-12/internal-sync-3.6.11.md) 保留。

## 隐私边界：纯本地编译加速

- 不收集/持久化/发送事件遥测，不生成 action.db；手动/自动报告及诊断 ZIP 导出均禁用。
- ASK AI、失败现场自动快照（APK、日志、项目状态）、Agent Skills、Hooks、自动权限规则及 CLI 自动更新均禁用。
- MCP 不启动任何 HTTP listener，注册表为空、直接调用返回禁用；设备端 ViewHierarchy LocalSocket 也不能启动。普通本地 ADB 部署、应用热重载继续保留（设备 agent 版本递增，避免复用旧实现）。
- Python CLI 和 standalone JVM 命令行入口/分发任务禁用，不提供任何经代理转发的请求路径；包中不带 docs-skills.zip。
- 后台探测、远程编译/命令/SSH 凭据读取及复制、配置驱动下载和自定义编译器 JAR、插件自身更新、历史加载均禁用。遗留远程配置转为本地参数，保存时清除远程凭据；用户自定义本地编译命令保留。
- XML 解析/转换拒绝 DOCTYPE、外部实体、外部 DTD/Schema、XInclude；不安全的解析器无法配置时明确失败。
- 独立插件 ID `com.sickworm.jugg.internal`；归档拒绝后台配置、旧 HTTP/SSH 客户端及 Agent 脚本包；上游工作流继续禁用。
- 普通编译日志、必要缓存、构建与 ADB 保留。工具链、Android Studio、项目 Gradle/构建脚本及其他插件可能自行联网；本插件不提供操作系统级网络隔离。不能承诺任何项目/设备环境绝对无网络流量。

## Migration / 旧版迁移

旧 `internal-3.6.11-0aef0a04f` 等预发布不是纯本地加固版，不能当成新产物。安装新 ZIP 并重启 IDE；如之前使用过热重载，重新 Run / 重启调试 App，使新版本 agent 替换旧缓存。未实测设备前不宣称真机行为已验证。

历史安装的 Jugg CLI、Agent Skills、Hooks、Codex allow 规则或其他客户端 MCP 配置独立存在，不会因替换插件自动清除。请检查并仅移除 Jugg 所创建的对应项（不要清空其他工具的配置）。历史 `~/.jugg/investigations`、诊断包和编译日志可含敏感信息；自行确认不再需要后清理。旧远程设置请在 IDE 检查并保存本地配置；若曾分享密码，请按所在团队的凭据管理流程处理。

## 编译与安装

需要 Git 和 Git LFS、Python 3.9+、JDK 17、Android SDK。macOS 自动寻找 JDK 17 与 `~/Library/Android/sdk`；
其他平台先设置 `JAVA_HOME`、`ANDROID_HOME`。先安装：

```sh
android sdk install platforms/android-33 ndk/27.0.12077973 cmake/3.22.1
git lfs install --local
git lfs pull upstream main
python3 internal/manage.py audit
python3 internal/manage.py build
```

也可用 SDK Manager 安装 `platforms;android-33`、`ndk;27.0.12077973`、`cmake;3.22.1`。
脚本使用官方 Gradle wrapper，执行 `:main:internalPrivacyTest` 隐私/诊断定向测试、`:idea:buildPlugin`、第三方许可检查和 ZIP 检查。
已有完整缓存时使用 `python3 internal/manage.py build --offline`。

产物在 `internal/dist/`：插件 ZIP、对应源码 `jugg-internal-source.tar.gz`、`BUILD.json`、`SHA256SUMS`。
从 Android Studio → Settings → Plugins → 齿轮 → Install Plugin from Disk 选择 ZIP 并重启。
先禁用/卸载官方版 Jugg；两者的运行配置/扩展名相同，不可同时启用。
源码包保留许可证、第三方源码与内部改动，分发内部二进制时同时提供源码包。

## 更新官方特性

1. 提交当前内部改动，保持工作区干净。始终停留在内部功能分支。
2. 同步官方 `main`（也可指定官方 tag）：

   ```sh
   python3 internal/manage.py sync
   # python3 internal/manage.py sync --ref <official-tag>
   ```

   脚本只 fetch/merge，不 push，不 reset，不自动执行新构建脚本。Git LFS 会在合并时下载上游工具文件；请先安装 Git LFS。
   合并后的审计拒绝是复审门禁，不代表 Git 合并失败；先检查 `git status` 和 `git log` 再继续，不能重复盲目合并。
   冲突时先处理冲突再 `git add ... && git commit`；不想继续则 `git merge --abort`。
3. `audit` 列出所有改变的生产/打包输入并拒绝构建。新增上游 workflow 也需改名为 `.yml.disabled` 后才能通过。这是预期保护。
   用 `git diff <old-upstream>..<new-upstream>` 及 `git diff HEAD^1 HEAD` 查看更新，
   特别检查服务器、诊断、更新、远程编译、MCP、进程执行、构建和新增 JAR/SO。
   保留内部禁用边界，新增上传或外联路径也必须处理。
4. 人工完成上述审计后再更新基线（此命令仅记录批准的哈希，**不替你审计代码**）：

   ```sh
   python3 internal/manage.py audit --accept-reviewed
   git add .
   git commit -m '[feature][build] update reviewed internal plugin'
   python3 internal/manage.py build
   ```

   分发构建必须来自干净提交，检测到未提交或未跟踪文件时拒绝归档。
   若更新失败，保留当前日志/冲突，修复后重试；不会静默接受上游或绕过基线。

审计基线覆盖源码、打包资源、工具二进制、构建与 workflow 文件。哈希门禁能发现变化，
不等于自动判定没有隐私风险；ZIP 检查补充独立 ID、禁用功能入口/脚本包、后台配置和已知 HTTP/SSH 传输引用检查；源码归档只包含干净 checkout 的跟踪文件。

## 校验

```sh
python3 internal/manage.py verify-zip internal/dist/<plugin.zip>
cd internal/dist
shasum -a 256 -c SHA256SUMS
```

本次审计和验证结果见 `docs/task/2026-12/internal-private.md`。

发布新构建时，应先提交源码，再运行构建脚本，将 ZIP、`jugg-internal-source.tar.gz`、`BUILD.json` 和
`SHA256SUMS` 一起附加到对应提交的 GitHub Release；不要将这些大文件加入 Git 历史。
