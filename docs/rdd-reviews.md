# RDD reviews

## 2026-12-31: Internet access (REQ-0009 AC-1)

Claude read the manifest and the build file at `df9cee3`. The manifest requests no permissions, and the
app has no libraries that could add one; the two dependencies are used only for tests. The built APK
was not inspected.

## 2026-12-31: Internet access in version 0.7 (REQ-0009 AC-1)

Claude listed the permissions of the built version 0.7 APK with `aapt2 dump permissions`, built at `fe366fb`. It requests only
`SCHEDULE_EXACT_ALARM` (up to Android 12L) and `USE_EXACT_ALARM`, which redraw the widget on time. It does
not request internet access.
