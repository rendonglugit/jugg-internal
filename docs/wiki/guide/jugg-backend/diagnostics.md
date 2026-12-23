---
title: Jugg backend diagnostics reporting
description: Support Jugg usage-event reporting from a self-hosted backend, and understand how it differs from issue log uploads.
status: active
tags:
  - guide
  - backend
  - diagnostics
---

# Jugg backend diagnostics reporting

> **Jugg Internal local-only:** This feature is disabled in this fork. The material below describes upstream behavior only; do not install or enable it for the internal edition. See [internal releases](https://github.com/rendonglugit/jugg-internal/releases).


Backend diagnostics are disabled in this internal build. Events are neither uploaded nor written to `action.db`. Manual/automatic log uploads, inherited/custom backends and server probes are unavailable. Backend configuration cannot re-enable them.

Use the local diagnostic export described in [Report an issue](../report-issue.md).
