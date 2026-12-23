---
title: Jugg 后台诊断上报
description: 说明 Jugg 后台当前支持的使用情况事件上报，以及它与问题日志上传的边界。
status: active
tags:
  - guide
  - backend
  - diagnostics
---

# Jugg 后台诊断上报

> **Jugg Internal 纯本地版：** 本分支已禁用此能力。下文仅作上游历史参考，不要在内部版安装或启用。见[内部 Releases](https://github.com/rendonglugit/jugg-internal/releases)。


本内部版关闭后台诊断上报。事件不上传，也不写入 `action.db`；手动/自动日志上传、后台继承、自定义后台和服务器探测均不可用。后台配置不能重新启用这些能力。

需要排查时，请使用 [问题反馈](../report-issue.md) 中的本地诊断导出。
