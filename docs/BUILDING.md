# 构建与发布

本文说明如何从源码生成调试包、运行检查以及使用独立密钥发布正式 APK。

## 环境

- JDK 17
- Android SDK Platform 35
- Android Gradle Plugin 8.7.3
- Gradle Wrapper 8.9

设置 `JAVA_HOME` 和 `ANDROID_HOME`，或者在未入库的 `local.properties` 中设置：

```properties
sdk.dir=C\:\\Android\\Sdk
```

Windows 使用 `gradlew.bat`，Linux 和 macOS 使用 `./gradlew`。

## 调试构建

```bash
python tools/verify.py
./gradlew assembleDebug
```

调试包输出到 `app/build/outputs/apk/debug/app-debug.apk`。调试包使用 Android 调试证书签名，只适合开发测试，不作为长期公开升级包。

## 自动检查

```bash
python tools/verify.py
./gradlew assembleDebugAndroidTest lintDebug
```

连接 Android 8.0 或更高版本的设备/模拟器后可以运行仪器测试：

```bash
./gradlew connectedDebugAndroidTest
```

`tools/verify.py` 会检查文档链接、版本来源、禁止入库的文件、应用权限和明显的凭据泄露。CI 使用同一组命令。

## 版本

应用版本只保存在 [version.json](../version.json)：

```json
{
  "appVersion": "1.5.22",
  "androidVersionCode": 31
}
```

发布新版本时同时更新 `appVersion` 和递增的 `androidVersionCode`。每个已发布版本的 `androidVersionCode` 不得重复或回退。

## 正式签名

正式发布需要自己生成并长期保存 Android 密钥。密钥、密码和本地签名配置都不得提交到 Git。

1. 使用 `keytool` 创建 `.jks` 密钥库。
2. 将密钥库放在仓库外或工作区中由 `.gitignore` 忽略的位置。
3. 在仓库根目录创建同样不会入库的 `keystore.properties`。

```properties
storeFile=../signing/cost-release.jks
storePassword=在此填写密钥库密码
keyAlias=cost
keyPassword=在此填写密钥密码
```

然后构建：

```bash
./gradlew clean assembleRelease
```

已签名的 APK 位于 `app/build/outputs/apk/release/app-release.apk`。发布前请使用 Android SDK 中的 `apksigner verify --verbose` 验签，并计算 SHA-256。

密钥库和密码一旦丢失，后续版本无法覆盖升级已经安装的应用。备份密钥时不要一并提交 `keystore.properties`。

## 发布清单

1. 更新 [version.json](../version.json)。
2. 运行 `python tools/verify.py`。
3. 运行构建、lint 和可用的仪器测试。
4. 生成并验证正式签名 APK。
5. 在 GitHub Release 中填写版本说明并上传 APK 与 SHA-256。
6. 确认下载包不是在 `app/build/.../debug/` 下生成的调试包。

[返回项目首页](../README.md) · [MIT 许可证](../LICENSE)
