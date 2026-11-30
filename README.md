# smokefit

**smokefit** 是一款面向 **Android 15 (`targetSdk 35`)** 与纯 64 位 **`arm64-v8a`** 架构的极简暗黑科技风电子烟烟油配方管理与配比计算器应用。

## 核心功能

- **配比计算器 (Calculator)**
  - 高对比度等宽字体实时显示纯 PG、纯 VG、尼古丁母液、多组香精及稀释纯水的精确用量 (`ml`) 与百分比 (`%`)。
  - 支持快捷总量 (`10/30/60/100 ml`) 与常见 PG/VG 比例预设 (`50/50`, `30/70`, `70/30`, `20/80`)。
  - 自动检测原料体积超限 (>100%) 与 PG+VG 非 100% 提醒，支持直接存为配方或导出/分享 PDF 配方单。
- **烟油配方库 (Recipes)**
  - 基于 Room 本地数据库与 DataStore 持久化保存，支持按名称、香精、备注即时检索。
  - 记录建议醒油天数、半星风味评分、多香精配比明细、口感笔记与封面图（Zero-Permission Android Photo Picker）。
  - 一键载入配比计算器，或导出深色实验室风格 PDF 配方单。

## 技术规格

- **语言与 UI**：Kotlin + Jetpack Compose + Material 3（纯暗黑高对比度配色）
- **目标平台**：Android 15 (`targetSdk = 35`, `minSdk = 26`, `compileSdk = 36`)
- **CPU 架构**：仅打包纯 64 位 `arm64-v8a` (`abiFilters += listOf("arm64-v8a")`)

## 本地构建与测试

```bash
# 运行单元测试与 Robolectric Compose UI 测试
gradle :app:testDebugUnitTest

# 生成 Debug 与 Release APK
gradle :app:assembleDebug :app:assembleRelease
```

## GitHub Actions 自动发布

仓库根目录 `.github/workflows/release.yml` 已配置自动化发布流水线：
- 推送 `v*` 标签（例如 `git tag v1.0.0 && git push origin v1.0.0`）或在 GitHub Actions 页面手动触发 `workflow_dispatch`。
- 自动执行测试、构建纯 64 位 `arm64-v8a` APK 并发布 GitHub Release。
- 可在仓库 **Settings -> Secrets and variables -> Actions** 中配置以下 Secrets 以启用正式发布签名：
  - `KEYSTORE_BASE64`（签名证书文件的 Base64 编码）
  - `KEYSTORE_PASSWORD`
  - `KEY_ALIAS`
  - `KEY_PASSWORD`（可选，默认与 `KEYSTORE_PASSWORD` 相同）
