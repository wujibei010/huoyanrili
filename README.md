# 火焰日历

一款使用 Kotlin 和 Jetpack Compose 开发的 Android 日历应用，提供倒数日、节日、二十四节气及天气查询等功能。

## 功能

- **倒数日**：选择日期创建和管理倒数日，首页展示倒计时，支持搜索、置顶和到期提醒。
- **日历天气**：在首页选择日期查看天气；支持今日实况和最多过去 366 天的历史天气，不提供未来天气预报。天气查询需要网络，数据是否可用取决于服务接口。
- **节日**：独立查看内置节日，可将节日添加到倒数日。
- **二十四节气**：查看节气插画、介绍和距离当前日期最近的节气，可将节气添加到倒数日。节气日期采用常年近似值，可能与实际交节日期有偏差。
- **通知**：支持倒数日提醒、多个倒数日的常驻通知、生日祝福和天气变化提醒；通知效果受系统权限、后台调度和设备省电影响。
- **桌面小组件**：提供单个倒数、多个倒数、天气、节日和生日共五种小组件。
- **设置与引导**：支持主题、生日和通知设置，提供首次使用引导及权限说明。

## 环境与构建

- Android Studio（支持 Android Gradle Plugin 8.5.2）
- JDK 17
- Android SDK 35
- 最低 Android 版本：Android 8.0（API 26）

使用 Android Studio 打开项目根目录，安装缺失的 SDK 组件并同步 Gradle，然后选择设备运行 `app`。也可以在项目根目录使用 Gradle Wrapper 构建调试包：

```bash
./gradlew assembleDebug
```

Windows 命令提示符可运行：

```bat
gradlew.bat assembleDebug
```

构建成功后，APK 位于 `app/build/outputs/apk/debug/app-debug.apk`。构建需要下载 Gradle 和依赖；本机 SDK 路径由 Android Studio 或本地环境配置，不要将个人 `local.properties` 提交到仓库。

## 使用方法

1. 首次打开时阅读应用内协议和权限说明，按引导完成设置。
2. 在“倒数日”页面点击“+”，填写名称和目标日期；也可以在日历中选日期后添加。
3. 在首页日历选择日期，查看该日期的天气；也可通过原有“天气”入口查看实况和历史天气，并设置查询城市。
4. 在“节日”或“节气”页面选择条目，可将其添加到倒数日。
5. 在系统桌面的小组件选择界面添加所需组件；需要通知时，请在系统设置中允许应用发送通知。

## 主要技术与依赖

- Kotlin 1.9.24、JDK 17、Gradle 8.9、Android Gradle Plugin 8.5.2
- Jetpack Compose、Material 3、AndroidX Lifecycle 和 Activity
- Kotlin Coroutines、AndroidX WorkManager
- Android App Widgets、SharedPreferences 和 JSON
- 天气数据使用 uapis.cn 接口，需访问网络；该服务由第三方提供，其可用性和使用条款以服务方为准。

项目第三方依赖及其许可证需要另行核查；本项目的许可声明不改变第三方组件各自的许可条件。

## 许可证

本项目基于 Apache License 2.0 开源。详见 [LICENSE](LICENSE)。
