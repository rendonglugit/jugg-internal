---
title: 报告问题
description: 使用 Jugg Internal 导出本地脱敏诊断。
status: active
tags:
  - guide
  - report
  - logs
---

# 报告问题

> **Jugg Internal 纯本地版：** 本分支已禁用此能力。下文仅作上游历史参考，不要在内部版安装或启用。见[内部 Releases](https://github.com/rendonglugit/jugg-internal/releases)。


本内部版仅导出本地脱敏诊断包。打开 Jugg Running Panel，点击 **Export local diagnostics**，核对候选文件后点击 **Create Local Diagnostics Bundle**。系统文件管理器会选中新生成的 ZIP。

诊断包包含所选 Jugg 日志、环境摘要、脱敏工程快照、可选设备错误日志及 hook 日志。脱敏会替换已知路径、用户、凭据和敏感字段，但发送给他人前仍需检查内容。

上传、失败日志自动上传、公共服务、历史后台和自定义后台均已关闭。已有后台配置无法重新启用它们。本地诊断临时包仍会按 7 天保留期清理。

最新编译部署日志位于 `~/.jugg/log/<工程名>_<路径 hash>/compile_latest.log`。日志仅保存在本机，仍可能含业务数据。
