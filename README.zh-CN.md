# Jugg Internal · 纯本地编译加速版

[English](README.md) · [内部构建下载](https://github.com/rendonglugit/jugg-internal/releases) · [编译与维护手册](internal/README.md)

基于腾讯音乐开源的 [Jugg](https://github.com/tencentmusic/jugg) 项目维护的公开 Android Studio / IntelliJ 插件分支。以官方 4.0.9（dev-latest 提交 `0a656bd`）为基础，专注**本地增量编译、部署和应用热重载**，主动关闭非必要的联网与 AI 集成能力。

**请使用从纯本地分支构建并校验过的内部 ZIP。旧版内部预发布以及官方 Marketplace 插件不包含本轮完整加固。**

## 保留能力

- Jugg Run Configuration 与原生 Android Run Configuration 并存。
- 本地 Gradle 基线、Java / Kotlin / 资源增量编译，ADB 部署和应用内热重载。
- 常规本地编译输出、错误日志与缓存管理；历史 investigations / diagnostics 文件 7 天过期清理，不生成新的调查快照，不跟随符号链接。
- 继承上游编译与兼容架构；实际 IDE 和真机兼容性仍需在目标环境验收。

## 禁用能力

- 遥测、行为数据库、手动及自动日志上传、诊断包导出、ASK AI、自动失败快照。
- MCP/HTTP 服务、MCP 工具、设备端视图树调试服务、IDE/Agent CLI、独立命令行分发、Skills、Hooks、权限规则安装与自动更新。
- 后台探测、远程编译、SSH/rsync、远程凭据及命令、插件远程更新与历史插件热更新 JAR 加载。
- 配置驱动的编译器下载及独立 CLI 自定义编译器 JAR 加载。
- XML 外部实体、DTD、外部 Schema、XInclude。构建产物不携带 AI/CLI 脚本包及不再使用的 HTTP/SSH 客户端库。

插件不主动开启网络服务；不代表替 IDE、Gradle、构建脚本及其他插件实施网络沙箱。它们仍可能按自己的配置联网。正常编译日志仍可能含业务信息，请勿随意分享。

## 使用方式

1. 禁用或卸载官方 Jugg；内部插件沿用独立 ID。
2. 从[内部 Releases](https://github.com/rendonglugit/jugg-internal/releases) 下载已校验的纯本地 ZIP，或按照[手册](internal/README.md)从当前干净提交构建。Android Studio → Settings → Plugins → 齿轮 → Install Plugin from Disk 安装并重启。
3. 完成项目 Sync 后选择 Jugg Run Configuration，首次建立 Gradle 基线，后续本地增量编译和部署。
4. 如果以前安装过 Jugg CLI、Skills、Hooks 或自动权限规则，需要单独清理旧集成；新插件不会擅自修改或删除历史 Agent/CLI 集成配置。见[旧版迁移](internal/README.md#migration--旧版迁移)。

## 维护合规

[编译、隐私审计和上游同步说明](internal/README.md) · [本轮加固与验证边界](docs/task/2026-12/internal-local-only.md)。仓库保留上游文档、历史与许可证；涉及上述已禁用能力的文档仅作上游参考，不代表本分支支持。

感谢 [TencentMusic/Jugg](https://github.com/tencentmusic/jugg) 及其贡献者。应用 [MIT 许可证](LICENSE)，保留第三方声明、源码与许可证。
