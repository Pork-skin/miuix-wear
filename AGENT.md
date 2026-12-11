# miuix-wear 项目约定

miuix-wear 是供第三方 Android 手表应用使用的控件库。项目以 Xiaomi Watch 6 的 `OS4.0.52.0.VQFACNXM` 为行为研究样本。控件代码使用 Kotlin 或 Java，Compose API 使用 Kotlin。原生控件由应用的 Android Context 创建。

## 源码位置

- `library/src/main/kotlin/dev/roundwear/widgets/` 存放公开的 Compose 控件、`XwNative` 工厂和类型枚举。
- 同级的 `nativeview/` 按原生控件职责存放绘制、选择控件、列表、输入、容器和对话框。公开属性与事件回调定义在实际控件类中。
- `library/src/main/res/` 存放 Compose 使用的 AGSL 和矢量资源。修改 shader 时同时检查 Kotlin 侧设置的 uniform。
- `demo/` 是 Wear OS Compose 演示应用，直接引用 Gradle 库模块。
- `docs/usage.md` 记录集成步骤、API 示例、原生入口及验证范围。演示素材位于 `docs/media/`，来自示例应用实际运行画面。

## 修改约定

- 保持 `dev.roundwear.widgets` 公共包名及现有签名。改变某个工厂入口返回的具体类型或默认交互时，同步更新使用指南。
- Compose 控件由调用方持有业务状态。原生控件沿用 Android 的 View 生命周期、可点击状态、输入和无障碍接口。
- 多个枚举入口行为一致时，可以共用实现类。不同交互通过明确的模式、属性或公开回调实现。
- 绘制使用 dp 和实际 View 尺寸计算。列表、滚动条和底键共用同一个滚动状态。拖动、手势取消和焦点切换都应能结束交互。
- 常规 Gradle 构建使用 JDK 17 与 Android SDK 36。用 `./gradlew :miuix-wear:assembleRelease :demo:assembleDebug` 构建。在圆屏 Wear OS 上检查本次修改涉及的页面或原生入口。
