# cost

一款本地优先、完全离线的 Android 记账应用。数据只保存在设备上，不需要注册账号，也没有广告、网络服务或遥测。

**[下载最新安装包](https://github.com/sidestory77/cost/releases/latest)**

<p align="center">
  <img src="docs/images/home.png" width="280" alt="cost 首页">
  &nbsp;&nbsp;
  <img src="docs/images/report.png" width="280" alt="cost 收支报表">
</p>

## 开始使用

- **安装 APK**：支持 Android 8.0（API 26）及以上版本。可从 [Releases 页面](https://github.com/sidestory77/cost/releases/latest) 下载最新安装包；首次安装时，请在系统弹窗中允许“安装未知应用”。
- **从源码运行**：准备 JDK 17 和 Android SDK Platform 35，执行 `./gradlew assembleDebug`，产物位于 `app/build/outputs/apk/debug/app-debug.apk`。
- **发布与签名**：正式版本必须使用固定的发布密钥签名，配置方法和发布步骤见 [构建与发布](docs/BUILDING.md)。

Windows 使用 `gradlew.bat`，Linux 和 macOS 使用 `./gradlew`。首次构建前，请确保 `ANDROID_HOME` 已指向 Android SDK，或在未入库的 `local.properties` 中设置 `sdk.dir`。

## 功能

- **手动记账**：记录收入、支出、退款、报销、资金往来和账户转账，可选附上小票图片。
- **微信账单导入**：导入微信导出的 XLSX 账单，预览新增、重复、异常和待确认记录，确认后写入账本。
- **分类管理**：内置两级收支分类，支持自定义大类和小类、分类预算及自动分类规则。
- **账户与预算**：管理多个账户余额，设置月度总预算和分类预算，在达到 80% 与 100% 时接收本地通知。
- **复杂交易**：支持一笔消费拆到多个分类、消费分期、关联退款与报销，以及不计入收支预算的标记。
- **交易检索与批量修改**：检索包括备注、分类、账户、金额、拆分明细和关联原交易在内的信息，可批量修改类型、分类和账户。
- **统计报表**：提供净资产趋势、收支趋势、消费占比环形图、单类趋势、分类明细和预算执行情况，支持周、月、季度、年及自定义日期范围。
- **个性化**：提供多套配色、四套分类图标、卡片透明度、自定义背景图片与裁切、白天/黑夜/自动模式，以及中文和英文界面。
- **数据导出**：导出 Excel 账单、CSV 明细或完整的 JSON 结构化备份。

## 隐私

- 正式清单不申请 `INTERNET` 权限，应用不会上传账本或图片。
- 数据库、偏好设置和小票图片保存在应用私有目录。
- 导出和图片选择由用户通过 Android 系统文件界面完成。
- 不包含账号系统、广告 SDK、统计 SDK、崩溃上报或云同步。

完整说明见 [PRIVACY.md](PRIVACY.md)。

## 项目结构

```text
app/src/main/java/com/lin/ledger/
├── Database.java              # SQLite 数据库、报表查询与数据迁移
├── MainActivity.java          # Android/WebView 桥接、文件选择、导出与通知
├── Receipts.java              # 小票与背景图片处理
├── WeChatBill.java            # 微信账单 XLSX 解析与分类
└── XlsxWriter.java            # Excel 导出

app/src/main/assets/
├── index.html                 # 页面结构与样式
└── ui.js                      # 交互、图表与界面状态

app/src/androidTest/            # 数据库与微信账单仪器测试
docs/                           # 构建、发布和产品设计文档
tools/verify.py                 # 链接、版本和公开仓库检查
version.json                    # 应用版本与 Android 版本号
```

项目使用 Java、Android SDK/WebView、原生 SQLite 和小型本地前端，不需要后端服务。

## 开发验收

本地检查不依赖额外测试包：

```bash
python tools/verify.py
./gradlew assembleDebug assembleDebugAndroidTest lintDebug
```

连接 Android 8.0 或更高版本的设备/模拟器后，还可以运行：

```bash
./gradlew connectedDebugAndroidTest
```

GitHub Actions 会在每次推送和 Pull Request 时运行相同检查。发布版本只修改 [version.json](version.json)，应用构建会自动读取其中的版本名称和版本号。

## 参与贡献

欢迎提交 Issue 和 Pull Request。开始前请阅读 [CONTRIBUTING.md](CONTRIBUTING.md)。安全问题请按照 [SECURITY.md](SECURITY.md) 处理，不要在公开 Issue 中附带真实账本、小票、导出文件或签名密钥。

[版本来源](version.json) · [构建与发布](docs/BUILDING.md) · [MIT 许可证](LICENSE)
