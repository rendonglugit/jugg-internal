# 无历史上下文的官方同步 Prompt

将下面代码块内的全文复制到一个能访问本仓库的新对话即可。它同时授权更新公开内部仓库和发布构建产物；
若只想本地处理，请先删除第 8 步的推送/发布授权。执行事实以当前 Git、源码和构建日志为准，不依赖旧对话。

```text
请维护当前 checkout 中的 Jugg Internal，同步官方更新、保留隐私边界、完成测试和插件构建，并把结果推送到我们的 GitHub 仓库。

仓库身份与目标：
- 我们的公开仓库：https://github.com/rendonglugit/jugg-internal.git。
- 官方只读源：https://github.com/tencentmusic/jugg.git。
- 内部维护分支通常为 feature/internal-private；名字含 private 不代表仓库私有。
- 产品是用 Gradle 构建的 Android Studio/IntelliJ 插件 ZIP，不是 plugins { id(...) } 接入的 Gradle 插件。

1. 先确认现场，禁止凭记忆操作。
   读取当前 AGENTS.md、docs/ai_knowledge/00_overview.md、99_index.md、98_code_map.md，再读取 internal/README.md、
   internal/manage.py、internal/privacy-baseline.json 和已有 internal/dist/BUILD.json。
   有 .codegraph 索引时先用 CodeGraph 定位代码；没有则不自行索引。
   检查分支、git status、remote 的 fetch/push URL 和分支跟踪关系。保留用户改动，不 reset、clean、强推或偷偷 stash。
   缺少 upstream 时添加官方地址，并将其 push URL 设为 DISABLED。我们的远端可名为 internal，
   新 clone 中也可能是 origin；每次 push 前必须验证目标是我们的仓库，不能向官方 push。

2. 核对官方当前默认分支和版本。
   用 git ls-remote --symref upstream HEAD 查询，不要假设叫 master 或 main。
   fetch 该具体分支，记录本次目标的完整 SHA；检查最新正式 tag/Release 与分支 HEAD 是否一致，说明选择。
   不要用 --force 更新移动的 dev-latest 等 tag，也不要为同步正式版误合入 develop/4.0 等开发分支。
   从隐私基线记录及 git merge-base 确定旧官方基线，比较版本、缺失提交数、文件数、生产代码和 changelog。
   分开说明官方新增功能/修复与内部版有意禁用的能力；不能仅按版本号或 changelog 判断差距。

3. 合并并复审，每个新生产/构建输入都需审计。
   工作区干净后可运行 python3 internal/manage.py sync --ref <已确认的官方分支或 tag>。
   此命令 fetch/merge 并更新 refs/internal/upstream；合并后 audit 因输入改变而非零退出是预期保护，不等于合并失败。
   出现冲突先检查 git status 和 MERGE_HEAD，逐处解决；不能整文件选 theirs/ours，不能为过门禁删除官方新功能。
   按 AGENTS 规范完成合并提交后再接受新基线，否则 merge-base 仍可能记录旧官方提交。
   没有冲突也要审查全部 upstream diff，尤其新增文件、二进制、网络/进程调用、插件加载和打包脚本。
   提交标题必须符合 [prefix][module] subject；保留完整上游历史。

4. 以下内部边界必须保留，不得被默认配置或历史配置重新启用。
   - JuggServer 不采集/上传事件、不执行 report 数据填充回调、不写 action.db；用户名不为上报读取。
   - JuggServerChooser 不发现、探测或继承后台；手动与自动日志上传都禁用。
   - IssueReportUploader 无 HTTP 传输；IssueReportDestination 只允许本地脱敏导出。
   - PublicUpdateChecker/Installer、JuggHotUpdateDownloader 和历史 hot_update JAR 加载不恢复官方二进制。
   - SSH/rsync 远程源码编译、旧 SSH 凭据/命令、后台远程申请、配置驱动的编译器下载继续禁用；ASK AI、自动失败快照、诊断 ZIP 导出均禁用，并保持 XML 外部实体/DTD/Schema/XInclude 拒绝。
   - MCP HTTP listener、工具注册、直接 dispatch 及设备端 ViewHierarchy 禁止启动；Python/JVM CLI 和分发、Skills/Hooks/权限规则安装及自动更新全部禁用。
   - 插件 ID 保持 com.sickworm.jugg.internal，版本包含 internal；官方两个历史 ID 仍声明不兼容。
   - internal/build.gradle 的审计门禁、发布任务禁用、servers.json 排除及对应源码/许可打包保留。
   - 不得重新开启编译失败自动 investigations；保留安全的 7 天历史快照清理，不跟随符号链接。
   - 上游 .github/workflows/*.yml/*.yaml 继续改名禁用，不能触发其上传/Marketplace 发布任务。
   注意：Android 应用的本地增量编译、JVMTI code swap、资源部署和 hot reload 必须保留。
   “应用 hot reload”与“插件自身远程热更新”不是同一能力，不能为了禁用后者关闭前者。
   构建下载依赖、官方 Git fetch、用户本地脚本/ADB 调试不属于遥测；不要承诺 IDE 和所有第三方代码完全离线。

5. 按真实改动选择验证，先读 docs/ai_knowledge/06_testing.md。
   复用新增上游回归和已有行为 owner；不写锁定私有方法或文档字符串的形式测试。
   必须跑 python3 -m unittest internal.test_manage -v 和 :main:internalPrivacyTest。
   对上游变动追加带 --tests 的定向测试；禁止无过滤全量 :main:test / :idea:test。
   编译/部署编排变化要补充已有等价 Flow 或可执行的 L3 验证，并准确写清本地/设备环境边界。
   上游用例依赖 TestGlobal 时检查其 Android SDK 要求，按需安装 SDK，不能把 SDK/依赖缺失说成代码失败。
   BaseCompilerTest、ModulePathMergePolicyTest 是 3.6.11 的相关 owner，以后要按实际 diff 重新选，不能永远只跑这两个。
   发生运行时问题时先读 09_plugin_runtime_debug.md 并保全同一任务日志；不能因同步了新版本就宣称旧故障已修复。

6. 复审后才更新基线与构建。
   记录变动范围和审计结论，再执行 python3 internal/manage.py audit --accept-reviewed。
   这只记录人工审查后的哈希，不是自动隐私审计。确认 baseline.upstream 等于已合入的官方目标 SHA。
   运行定向测试；人工复审哈希更新并提交后，从干净提交执行 python3 internal/manage.py build；缓存完整时可用 build --offline。禁止将未跟踪的本机文件加入源码归档。
   使用 JDK 17、Git LFS、项目要求的 SDK/NDK/CMake；不要给旧 Gradle 误用 JDK 21。
   审计新下载/替换的二进制和打包资源；失败时保留真实错误，不伪造成功或静默跳过必要检查。

7. 留下可复现记录并提交。
   更新 internal/README.md 和本 Prompt 中确实失准的内容；方案/结果保存到 docs/task/YYYY-MM/。
   功能机制变化同步 ai_knowledge；只有用户使用说明失准才按仓库 skill 更新中英文 Wiki。
   记录旧/新官方 SHA、版本、提交/文件差异、冲突处理、隐私复审、测试命令/数量和实际限制。
   提交本次改动后从干净提交再次构建，检查 internal/dist/BUILD.json 的 revision 为 HEAD、dirty 为 false、
   upstream_reviewed 为本次目标；校验 ZIP 内部 ID、无后台配置、传输引用、许可/SBOM 和对应源码。
   internal/dist 内应有本版本 ZIP、精确对应源码包、BUILD.json、SHA256SUMS；不能把旧版本 ZIP 当成新构建交付。

8. 我授权将本次通过验证的更新推送到 rendonglugit/jugg-internal，并发布对应构建。
   仅向核对过的自有远端推送维护分支，不强推、不上传凭据、日志、本机设置或大构建产物到普通 Git 历史。
   新建唯一 Release tag，精确指向已构建提交，先上传 draft 的 ZIP、源码包、BUILD.json 和 SHA256SUMS，
   核对 GitHub 四个资产的大小和服务端 SHA-256 后再发布；没有 IDE/真机验收时标为预发布，保留旧 Release。
   凭据仅通过已有 CLI/Git credential helper 在内存中使用，不显示 token、不写仓库或命令参数。

最后先回答差距大不大，再给出同步结果、保留的限制、提交/下载链接、验证证据与未验证部分。
不得把“编译通过”表述成“IDE/真机 hot reload 已实测正常”。完成当前同步任务后停下汇报。
```
