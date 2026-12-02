---
title: Report an issue
description: Export redacted diagnostics locally in Jugg Internal.
status: active
tags:
  - guide
  - report
  - logs
---

# Report an issue

This internal build only exports redacted diagnostics locally. Open Jugg Running Panel, choose **Export local diagnostics**, review the candidate files, and click **Create Local Diagnostics Bundle**. The file manager selects the generated ZIP.

The bundle contains selected Jugg logs, environment summaries, redacted project snapshots, optional device error logs and hook logs. Known paths, users, credentials and sensitive fields are masked; inspect the content before sharing it.

Manual uploads, automatic failure uploads, public services and inherited/custom backends are disabled. Existing backend settings cannot re-enable them. Local diagnostic bundles retain the seven-day cleanup policy.

Latest build/deployment logs are at `~/.jugg/log/<project>_<path hash>/compile_latest.log`. Local logs can still contain business data.
