# Finish IDE Without Welcome

macOS 上关闭 Android Studio 最后一个项目时，当前 IDE 实例会正常退出。关闭其中一个项目时，其他已打开的项目继续运行。未指定项目的冷启动仍可显示 Welcome。插件通过 IDE 的进程内 API 请求退出，独立运行的 Android Studio 实例各自处理自己的项目。

## 构建

使用 JDK 17 或更新版本运行 Gradle。构建使用本机 Android Studio 261 自带的 Java 编译器和平台 JAR。

```sh
./gradlew buildPlugin
```

Android Studio 安装在其他位置时，传入 `-PstudioHome="/path/to/Android Studio.app"`。安装包位于 `build/distributions/`。

## 安装

在需要此行为的 Android Studio 实例中，从 **Settings → Plugins → ⚙ → Install Plugin from Disk** 选择 ZIP，按 IDE 提示重启。可在同一页面禁用或卸载插件。

插件使用 Android Studio 261 的内部欢迎页扩展点，兼容范围限制在该平台分支。IDE 若因后台任务提示确认退出，取消退出后会显示欢迎页。
