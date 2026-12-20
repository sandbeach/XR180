# XR180 Android 0.2.0

面向 Galaxy S23 等 arm64 手机的 VR180 播放器。手机保留触摸控制，视频通过 XREAL 的外接显示屏输出。安装包要求 Android 13 或更新版本。

[安装与使用指南](../docs/android.md)介绍了连接眼镜、浏览本地和 NAS 缩略图、恢复上次访问的共享目录和检查输出画质的方法。

## 源码及构建

使用 JDK 17、Android SDK 35、Build Tools 36.0.0、NDK 29.0.14206865 和 CMake 3.22.1。将 `ANDROID_HOME` 指向本机 Android SDK。工程已包含 `reference/one-xr` 和原生 SMB 库源码。

在仓库根目录执行以下命令即可生成调试版并运行单元测试。

```sh
cd android
./gradlew :app:assembleDebug :app:testDebugUnitTest :onexr:testDebugUnitTest
```

调试版位于 `app/build/outputs/apk/debug/app-debug.apk`。构建签名的 Release 时，请在本机设置 `VR2XR_VERSION_NAME`、`VR2XR_VERSION_CODE` 和 `VR2XR_UPLOAD_*` 签名环境变量，具体名称见 [app/build.gradle.kts](app/build.gradle.kts)。

## 来源和许可

Android 版本基于 [NeoNatural/vr2xr-neo @ 3fbe75e](https://github.com/NeoNatural/vr2xr-neo/tree/3fbe75ef1d965882892162342fa294e552c57cbb)、[Skarian/vr2xr](https://github.com/Skarian/vr2xr) 和 [Skarian/one-xr @ c7b0004](https://github.com/Skarian/one-xr/tree/c7b000444cacc23090a71867e46cebc549205dd5)。上游版权及许可证保留在源码中。SMB 的第三方许可证与源码来源见 [第三方声明](THIRD_PARTY_NOTICES.md)，APK 内也包含相应声明。
