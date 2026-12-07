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
当前构建关闭了前者，同时关闭官方插件更新、SSH/rsync 远程源码编译、后台申请及配置驱动的编译器下载。
因此本版本的差异超出“仅关闭统计上传”，完整清单如下。

## 当前官方基线与下次维护

当前已合入官方 **3.6.11**，目标提交 `4f185477a5616c6c4f79d236c8c8d547773cc934`（2026-12-04）。
官方默认分支是 `main`；下次执行前仍需通过 `git ls-remote --symref upstream HEAD` 重新确认。
从先前基线 `e3efca1ba` 到此版本只有 2 个提交、10 个文件变化，主要修复同目录 KMP 源集的编译配置匹配。
隐私边界和本地 Android hot reload 均保留，没有恢复插件自身远程热更新。

新对话直接使用 **[无上下文同步 Prompt](UPDATE_PROMPT.md)**。它包含仓库身份、不可丢失的内部补丁、
差异分析、测试/构建、提交和 GitHub Release 发布步骤。复制前可按需要删去推送/发布授权。
本次同步事实与验证记录见 [3.6.11 同步记录](../docs/task/2026-12/internal-sync-3.6.11.md)。

## 隐私边界

- 删除事件 HTTP 上报与 action.db 行为记录；不再为上报采集 Git 用户、项目名、路径标识。
- 删除手动/自动诊断上传；入口只允许用户主动创建本地脱敏诊断包。
- 删除默认、继承、自定义后台发现与可达性探测、远程申请、公开更新检查、热更新及下载。
- 禁用 SSH/rsync 远程编译和命令，避免源码、凭据、构建文件流出；请使用本地编译配置。
- 禁用历史热更新 JAR 和配置驱动的自定义编译器自动加载。
- MCP 只绑定 `127.0.0.1`，拒绝带 Origin 的浏览器请求，并校验 Host；不记录请求/响应正文。
- 使用独立插件 ID `com.sickworm.jugg.internal`，避免官方更新替换内部补丁。
- 拒绝 Gradle 发布/上传与内置后台配置打包；上游 GitHub Actions 工作流已在内部副本禁用。

保留本地增量编译、部署、ADB、日志和本机 CLI/MCP。日志和用户主动生成的诊断仍可能含业务数据；
本机进程可调用 MCP，已获用户授权的 AI 工具也可能读取本地资料。本改动不控制 IDE 自身、
Android 项目构建脚本、编译器、用户脚本或其他插件的联网行为。
构建首次会从 Gradle、Google、Maven 和 JetBrains 下载工具链/依赖，更新命令会访问 GitHub。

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
   python3 internal/manage.py build
   git add .
   git commit -m '[feature][build] update reviewed internal plugin'
   ```

   提交后再构建一次，可让 `BUILD.json` 记录干净的精确提交。
   若更新失败，保留当前日志/冲突，修复后重试；不会静默接受上游或绕过基线。

审计基线覆盖源码、打包资源、工具二进制、构建与 workflow 文件。哈希门禁能发现变化，
不等于自动判定没有隐私风险；ZIP 检查仅补充独立 ID、后台配置与已知 HTTP/SSH 传输引用检查。

## 校验

```sh
python3 internal/manage.py verify-zip internal/dist/<plugin.zip>
cd internal/dist
shasum -a 256 -c SHA256SUMS
```

本次审计和验证结果见 `docs/task/2026-12/internal-private.md`。

发布新构建时，应先提交源码，再运行构建脚本，将 ZIP、`jugg-internal-source.tar.gz`、`BUILD.json` 和
`SHA256SUMS` 一起附加到对应提交的 GitHub Release；不要将这些大文件加入 Git 历史。
