# 参与贡献

感谢愿意改进 `cost`。提交改动前，请先搜索现有 Issue，较大的功能或数据结构调整建议先开 Issue 讨论。

## 开发环境

- JDK 17
- Android SDK Platform 35
- Android Gradle Plugin 8.7.3
- Gradle Wrapper 8.9

Unix 系统运行 `./gradlew`，Windows 运行 `gradlew.bat`。

## 提交前检查

```bash
python tools/verify.py
./gradlew assembleDebug assembleDebugAndroidTest lintDebug
```

如果条件允许，请连接 Android 8.0 或更高版本的设备/模拟器并运行：

```bash
./gradlew connectedDebugAndroidTest
```

新增或修改导入、预算、退款、报销、分期、拆分和报表逻辑时，请同步补充对应的 `androidTest` 回归用例。

## 实现约定

- 账本数据必须继续保存在本机。不要添加网络权限、遥测、广告或隐式上传。
- 保持 `applicationId` 为 `com.lin.ledger`，未经明确的数据迁移方案不要更改。
- 保持备份格式标识 `shizhang-backup` 的兼容性，并在数据库结构变化时提供可重复执行的迁移。
- 调整发布版本时只修改 `version.json`，不要在两个 Gradle 配置位置手写重复版本号。
- 新增界面文案时同时维护中文和英文。
- 修改用户可见行为时同步更新 README、隐私说明或 `docs/decisions-bookkeeping-app.md`。
- 不要提交 APK、AAB、签名密钥、真实账单、小票、导出数据或包含个人路径的配置。

## Pull Request

请让每个 Pull Request 聚焦一个明确目标，说明用户可见变化、验证方式以及可能的数据兼容影响。提交即表示同意改动按项目的 MIT License 发布。
