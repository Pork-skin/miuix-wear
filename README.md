# miuix-wear 1.0.0

供第三方 Android 手表应用使用的圆屏控件库。包含鱼眼列表、可拖动圆弧滚动条、拉伸底键、描边材质、圆屏选择器，以及用 Kotlin 实现的 Android View、Drawable 和 Dialog。行为研究基于 Xiaomi Watch 6 的 `OS4.0.52.0.VQFACNXM`。

## 运行效果

| 横向卡片 | 折叠卡片 | 鱼眼列表 |
| --- | --- | --- |
| ![户外状态卡片](docs/media/cards.png) | ![运动摘要卡片折叠和展开](docs/media/folding.gif) | ![圆弧滚动条和拉伸底键](docs/media/fisheye.gif) |

素材录自 480 × 480 的 Wear OS 模拟器。示例应用也提供[描边和斜角按钮](docs/media/material.png)、时间滚轮、进度和对话框页面。

## 构建与运行

要求 JDK 17 或以上、Android SDK 36。通过 Android Studio 打开项目根目录，或设置 `ANDROID_HOME` 后执行下面的命令。

```sh
./gradlew :miuix-wear:assembleRelease :demo:assembleDebug
```

- 库产物位于 `library/build/outputs/aar/miuix-wear-release.aar`。
- 将圆屏 Wear OS 模拟器或手表设为运行设备，运行 `demo` 配置。也可以针对指定设备安装 `demo/build/outputs/apk/debug/demo-debug.apk`。
- 预览单个页面时可启动 Activity 并传递 `screen`，可选值为 `cards`、`folding`、`material`、`time`、`progress` 和 `dialog`。

```sh
adb shell am start -n dev.roundwear.demo/.MainActivity --es screen cards
```

## 接入

最低支持 API 33。若应用与库位于同一个 Gradle 工程，在应用模块添加 `implementation(project(":miuix-wear"))`。本地 AAR 的依赖清单、完整 Kotlin 示例和原生入口清单见[使用指南](docs/usage.md)。

Compose 入口位于 `dev.roundwear.widgets`。原生入口包括 `XwNative.view`、`XwNative.drawable`、`XwNative.dialog` 和 `XwNativeView`。原生控件的具体配置类型位于 `dev.roundwear.widgets.nativeview`，也可以直接按类创建。

## 源码结构

| 目录 | 内容 |
| --- | --- |
| `library/src/main/kotlin/dev/roundwear/widgets/` | Compose 控件、原生工厂和枚举 |
| `library/src/main/kotlin/dev/roundwear/widgets/nativeview/` | 原生绘制、布局、交互和对话框 |
| `library/src/main/res/` | 着色器和矢量资源 |
| `demo/` | 可运行的组件示例 |
| `docs/` | 使用指南和演示素材 |

编码与验证约定见 [AGENT.md](AGENT.md)。
