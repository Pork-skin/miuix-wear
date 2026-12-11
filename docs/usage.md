# miuix-wear 1.0.0 使用指南

主人，这个 AAR 面向第三方 Android 手表应用，取样固件是 Xiaomi Watch 6（`lingxi`）的 `OS4.0.52.0.VQFACNXM`。列表、材质、按钮和滚动条可以直接在 Compose 中组合，也可以通过工厂创建源码实现的原生控件喵。

## 接入

将 `miuix-wear-1.0.0.aar` 放入应用模块的 `libs/`。应用启用 Kotlin Compose 插件和 `buildFeatures.compose`，最低系统版本设为 API 33。本次验证使用 compileSdk 36、Kotlin 2.2.20、JVM 17。使用本地 AAR 时，Gradle 需要显式声明依赖。

```kotlin
// app/build.gradle.kts
dependencies {
    implementation(files("libs/miuix-wear-1.0.0.aar"))
    implementation("androidx.recyclerview:recyclerview:1.4.0")
    implementation("androidx.viewpager2:viewpager2:1.1.0")
    implementation("androidx.compose.foundation:foundation:1.10.1")
    implementation("androidx.wear.compose:compose-foundation:1.5.6")
    implementation("androidx.wear.compose:compose-material:1.5.6")
    implementation("androidx.wear.compose:compose-material3:1.5.6")
}
```

Kotlin 入口位于 `dev.roundwear.widgets`。示例可以放进 Activity 的 `setContent { … }`。材质通过 Android 的 `RuntimeShader` 绘制，使用硬件加速窗口。所有 UI 在调用方的应用进程里运行。

## 鱼眼列表、右侧滚动条和拉伸底键

`XwScrollFrame` 和 `FisheyeColumn` 共用一个状态。外层根据列表位置绘制圆弧，末尾的 `edgeButton` 插槽把当前拉伸量交给底键。

```kotlin
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import dev.roundwear.widgets.*

@Composable
fun WatchOptions(labels: List<String>, onSelect: (Int) -> Unit, onDone: () -> Unit) {
    val scroll = rememberTransformingLazyColumnState()
    XwScrollFrame(state = scroll, modifier = Modifier.fillMaxSize()) {
        FisheyeColumn(
            count = labels.size + 1,
            excludeFromFisheye = { it == 0 },
            state = scroll,
            edgeButton = { motion -> EdgeButton("完成", onDone, motion = motion) }
        ) { index ->
            if (index == 0) XwTitleBar("设置")
            else XwListItem(labels[index - 1], onClick = { onSelect(index - 1) })
        }
    }
}
```

- 在屏幕边缘的条目会缩小。示例让标题随列表滚动，并保持原始比例。
- 滚动条按视口和内容的比例计算滑块长度。按住右侧会拉长轨道，沿轨道拖动即可快速定位。表冠滚动使用蓝色提示，默认空闲约一秒后开始淡出。
- 传入 `autoHide = false` 可常显可滚动内容的指示器。`XwScrollFrame` 也接受竖向 `LazyColumn` 的 `LazyListState` 或 `verticalScroll` 的 `ScrollState`。惰性列表用当前可见条目估计总长度，异高条目的滑块长度可能在滚动中调整。
- 到底后继续上拉，`EdgeButton` 随插槽中的 `motion` 拉伸。图标按钮用 `EdgeIconButton`，固定底键可在列表传入 `fixedEdgeButton = true`。

### 表冠输入

`FisheyeColumn` 自带表冠滚动，列表底键获得焦点时也可以继续转动表冠滚动列表。`XwScrollFrame` 接收 `ScrollState` 或 `LazyListState` 时，也会把表冠事件交给同一个滚动状态。把该状态传给内部列表或 `verticalScroll`，圆弧指示器就会跟随内容。多页界面可用 `hierarchicalFocusGroup` 标记当前页以协调焦点。[Android Developers 的表冠输入说明](https://developer.android.com/training/wearables/compose/rotary-input)

## 描边、斜边键和光晕

普通胶囊按钮、底部边缘按钮、数字键盘两侧的斜边键各自使用固件里的着色器。给自定义内容加玻璃描边时，用 `xwBloomStroke` 指定材质和半径。

```kotlin
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.roundwear.widgets.*

@Composable
fun MaterialSample(onSave: () -> Unit) {
    Box(
        Modifier.size(168.dp, 88.dp).xwBloomStroke(XwGlass.Card, 24.dp),
        contentAlignment = Alignment.Center
    ) {
        XwTextButton("保存", onSave, material = XwGlass.Highlight)
    }
}
```

| 效果 | 入口 |
| --- | --- |
| 常规、厚玻璃、高亮、卡片描边 | `XwGlass.Regular`、`Thick`、`Highlight`、`Card` |
| 文本胶囊、圆形或胶囊图标按钮 | `XwTextButton`、`XwIconButton` |
| 左右镜像的键盘底角按键、完整数字面板 | `XwBevelKey`、`XwNumericPad` |
| 曲率连续的圆角 | `Modifier.clip(XwSmoothShape(14.dp))` |
| 圆形或底部椭圆光晕 | `Modifier.xwGlow(XwGlowShape.Circle)`、`Modifier.xwGlow(XwGlowShape.BottomEllipse)` |
| 触点波纹、局部镂空高亮 | `Modifier.xwRipple()`、`XwHighlightOverlay`。高亮目标矩形采用覆盖层本地像素坐标 |

按钮在按下时缩到原尺寸的 90%，松开或取消操作后恢复。Compose 按钮的触控区域按原始尺寸计算。

## 卡片

`XwHorizontalCard` 默认使用 `XwGlass.Card`。横向卡片的两端按卡面短边的一半计算半径，卡面高度变化时圆角会随之调整。用 `material` 切换材质。圆屏宽度受限时，图标和尾部槽位会按宽度收敛，为标题和描述留出空间。

```kotlin
import androidx.compose.runtime.Composable
import dev.roundwear.widgets.XwHorizontalCard
import dev.roundwear.widgets.XwSwitch

@Composable
fun OfflineMapCard(downloaded: Boolean, onChange: (Boolean) -> Unit) {
    XwHorizontalCard(
        title = "离线地图",
        description = if (downloaded) "路线已下载" else "下载已关闭",
        trailing = { XwSwitch(downloaded, onChange) }
    )
}
```

`XwFoldingCard` 由调用方提供 `fold`，用 `0f` 完全展开，用 `1f` 完全收起。`0.5f` 时内容已经收起，卡片材质仍然可见。卡面随进度缩小，外层在父布局允许时同步收缩。外部的折叠按钮可在卡片完全收起后提供展开操作。`compact = true` 使用较短的展开高度。

```kotlin
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import dev.roundwear.widgets.XwFoldingCard
import dev.roundwear.widgets.XwTextButton

@Composable
fun WorkoutCard(folded: Boolean, onToggle: () -> Unit) {
    val fold by animateFloatAsState(if (folded) 1f else 0f, label = "card fold")
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        XwFoldingCard(fold, compact = true) {
            BasicText(
                text = "晨跑 · 5.2 km",
                modifier = Modifier.align(Alignment.Center),
                style = TextStyle(color = Color.White)
            )
        }
        XwTextButton(if (folded) "展开" else "收起", onToggle)
    }
}
```

## 时间选择器

```kotlin
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import dev.roundwear.widgets.*

@Composable
fun AlarmTime(onConfirm: (Int, Int) -> Unit) {
    val time = rememberXwTimePickerState(initialHour = 7, initialMinute = 30)
    Column {
        XwTimePicker(time, hourLabel = "小时", minuteLabel = "分钟")
        XwTextButton("确定", { onConfirm(time.hourOfDay, time.minuteOfHour) })
    }
}
```

`use24Hour = false` 时增加时段选择。两个参数指定初始时间，读取 `hourOfDay` 始终得到 0–23。只需要一列滚轮时，把 Wear Material 的 `PickerState`、无障碍描述和选项文本函数传给 `XwWheelPicker`。

轻点小时、分钟或时段列可切换表冠焦点，之后旋转表冠只调整当前列。

## Compose 控件索引

| 用途 | 入口 |
| --- | --- |
| 设置行与选择 | `XwListItem`、`XwSwitch`、`XwCheckBox`、`XwRadioButton` |
| 输入、展开、加减档位、侧滑菜单 | `XwInputRow`、`XwExpandableItem`、`XwStepProgressItem`、`XwSwipeItem` |
| Wi-Fi 与连接状态 | `XwWifiItem`、`XwWifiGlyph`、`XwConnectionItem`。连接状态支持断开、连接中、已连接 |
| 横向卡片、折叠卡片 | `XwHorizontalCard`、`XwFoldingCard` |
| 标题、时钟与空态 | `XwTitleBar`、`XwTimeTitleBar`、`XwClock`、`XwArcClock`、`XwEmptyState` |
| 滚轮与时间 | `XwWheelPicker`、`XwTimePicker`、`rememberXwTimePickerState` |
| 翻页与页指示器 | `XwHorizontalPager`、`XwViscousPageIndicator`、`XwPageArcIndicator` |
| 线形、圆形、竖向和轨道进度 | `XwLineProgress`、`XwCircleProgress`、`XwRectProgress`、`XwOrbitProgress`、`XwRateProgress` |
| 提示与对话框 | `XwTip`、`XwAcceptDenyDialog`、`XwNotifyDialog`、`XwTipDialog` |

`XwViscousPageIndicator` 接受页码、页内偏移和页数。Compose Pager 可传 `currentPage` 和 `currentPageOffsetFraction`，ViewPager2 可传 `onPageScrolled` 的 `position` 和 `positionOffset`。`vertical = true` 使用纵向指示器。

## 原生控件

`XwNativeView` 通过 Compose 的 `AndroidView` 挂载项目中的原生实现。使用 XML 或传统 View 页面时，调用 `XwNative.view(context, type)` 后将返回值加到容器即可。对话框用 Activity 的 Context 创建，调用方控制显示与关闭。

原生工厂分别返回 Android 的 `View`、`Dialog` 和 `Drawable`。选择控件可以通过 `Checkable` 或 `CompoundButton` 配置。使用对应的具体类可设置控件自己的属性与回调。

| 需要配置 | 原生类型 |
| --- | --- |
| 列表行标题、描述、状态与尾部控件 | `WearRow.title`、`description`、`rowState`、`setTrailing(View)` |
| 原生圆屏列表和弹性底键 | `NativeListFrame.list.adapter`、`list.scaleItem`、`setBottomAction(label, listener)` |
| 拖动圆弧滚动条 | `ArcScrollIndicator.bindTo(RecyclerView)` 自动更新范围。也可直接设置 `visibleFraction` 和 `scrollFraction` |
| 开关的调色与状态回调 | `SelectionView.checkedTrackColor`、`uncheckedTrackColor`、`setCheckedSilently` |
| 页指示器 | `PageIndicatorView.indicator` 或 `WearPageDrawable` 的 `pageCount` 与 `position` |
| 时间与数字滚轮 | `TimeWheel.is24Hour`、`setTime(hour, minute)`、`hourOfDay`、`onTimeChanged` 与 `WearWheel.value` |
| 原生进度 | `WearProgressView.fraction` 使用 0–1，`WearProgressDrawable.level` 使用 0–10 000 |
| 原生对话框 | `WearDialog.setTitle`、`message`、`content`、`icon`、`optInLabel`、`onConfirm` 与 `onDecline` |

在 `NativeListFrame` 中，列表行随中心距离缩放。滑动列表时滚动条根据滚动范围更新，按住表缘会展开滑块，继续拖动可移动列表。在列表末端继续拉动，会拉高底部操作键，松手后回弹。将标题行从 `list.scaleItem` 中排除可以固定其缩放比例。

原生滚轮现在由 `WearWheel` 绘制。迁移旧版本时用 `WearWheel.value`、`minValue`、`maxValue` 和 `onSelectionChanged` 配置滚轮。给各列设置 `contentDescription` 可以提供本地化的小时、分钟、上午或下午描述；向业务层读取时间时使用 `hourOfDay`。

原生实现类位于 `dev.roundwear.widgets.nativeview`。`className` 便于通过原固件类名定位对应的枚举，实际返回类型以 `XwNative` 工厂为准。使用过固件内部私有方法的调用方可以迁移到本页列出的属性和回调。

### 原生入口清单

下表使用枚举常量名。View、Drawable 和 Dialog 的类型分别是 `XwNativeViewType`、`XwNativeDrawableType` 和 `XwNativeDialogType`。每个类型的 `className` 对应研究时的固件类名。

| 类型 | 控件 |
| --- | --- |
| View · `com.xiaomi.wear.widget` | `EmptyView`、`HCardView`、`InputView`、`NumericInputLayout`、`RippleView`、`TextView`、`TimeTitleBar`、`TimeView`、`TipView`、`TitleBar`、`VCardView` |
| View · `com.xiaomi.wear.widget.blur` | `BlurView` |
| View · `com.xiaomi.wear.widget.button` | `CheckBox`、`ImageButton`、`RadioButton`、`SwitchButton`、`TextButton` |
| View · `com.xiaomi.wear.widget.indicator` | `InfiniteIndicator`、`PageArcIndicator`、`PageIndicator` |
| View · `com.xiaomi.wear.widget.item` | `ListItemBluetoothSignal`、`ListItemDefault`、`ListItemExpandLayout`、`ListItemLayout`、`ListItemRightButton`、`ListItemRightCheckBox`、`ListItemRightImage`、`ListItemRightRadio`、`ListItemRightSwitch`、`ListItemRightText`、`ListItemRightView`、`ListItemStepProgressBar`、`ListItemWifiSignal` |
| View · `com.xiaomi.wear.widget.keyguard` | `PasswordTextView`、`PinPadDot`、`PinPadNonHintingDot`、`PinShapeHintingView`、`PinShapeNonHintingView` |
| View · `com.xiaomi.wear.widget.picker` | `PickerView`、`PickerViewContainer`、`TimePickerView` |
| View · `com.xiaomi.wear.widget.progress` | `ArcProgressView`、`CircleProgressBar`、`CircleProgressView`、`LineProgressView`、`ProgressBar`、`RateProgressView`、`RectProgressView`、`RingCircleProgressView` |
| View · `com.xiaomi.wear.widget.recyclerview` | `BounceEdgeLayout`、`FadingRecyclerView`、`OverScrollRecyclerView`、`RotarySmoothRecyclerView`、`SnapSpeedRecyclerView`、`SwipeRecyclerView` |
| View · `com.xiaomi.wear.widget.recyclerview.swipe` | `BounceMenuView`、`SwipeMenuLayout`、`SwipeMenuView` |
| View · `com.xiaomi.wear.widget.scrollview` | `FadingScrollView`、`OverScrollNestedScrollView`、`RotaryNestedScrollView` |
| View · `com.xiaomi.wear.widget.smooth` | `SmoothFrameLayout` |
| View · `com.xiaomi.wear.widget.textview` | `TextMeasureView` |
| View · `com.xiaomi.wear.widget.viewpager` | `ViewPager2` |
| View · `wear.miuix.basewidget.widget` | `AppCompatCheckedTextView`、`CheckedTextView`、`MiuixCircleProgressBar`、`MiuixProgressBar`、`SeekBar`、`SingleCenterTextView` |
| View · `wear.miuix.cardview` | `HyperCardView` |
| View · `wear.miuix.preference` | `PreferenceCategoryLayout` |
| Drawable · `com.xiaomi.wear.widget.indicator` | `PageArcIndicatorDrawable`、`PageIndicatorDrawable` |
| Drawable · `com.xiaomi.wear.widget.progress.base` | `CircularProgressDrawable` |
| Drawable · `com.xiaomi.wear.widget.smooth` | `SmoothContainerDrawable`、`SmoothGradientDrawable` |
| Drawable · `wear.miuix.drawable` | `BevelStrokeDrawable`、`BloomStrokeDrawable`、`EdgeButtonDrawable` |
| Drawable · `wear.miuix.theme` | `ActionIconDrawable` |
| Drawable · `wear.miuix.theme.symbol` | `SymbolDrawable` |
| Dialog · `com.xiaomi.wear.widget.dialog` | `AcceptDenyDialog`、`BaseAnimationDialog`、`NotifyDialog`、`TipDialog` |

## 固件依据与验证范围

| 取样 APK | 可核对的实现 |
| --- | --- |
| `MiWearSettings.apk` | `ViewGroupFader.CenterDistanceStrategy` 的鱼眼曲线，`InfiniteIndicator` 的圆弧、表冠变色与拖动，`BloomStrokeDrawable`、`BevelStrokeDrawable`、`EdgeButtonDrawable` 的着色器，Wi-Fi 分层动画矢量 |
| `MiWearUpdater.apk` | 带 `OS4.SdkThemeWrapper` 的原生控件和配套资源，覆盖列表、输入、卡片、选择器、页指示器、平滑圆角等 |
| `MiWearBarometric.apk` | `RippleView` 的触点扩散绘制，`DotViscosityPageIndicator.Content` 的翻页状态换算与横纵方向选择 |
| `MiWearAlarm.apk` | 折叠卡片轮廓、时间与进度控件、镂空高亮，以及圆形和椭圆光晕的 AGSL 与默认参数 |

固件取样可以从小米 CDN 获取。[下载原始 OTA](https://miwear.cdn.orig.bigota.d.miui.com/OS4.0.52.0.VQFACNXM/lingxi-ota_full-OS4.0.52.0.VQFACNXM-user-15.0-24f2b3c05f.zip)

这里的 OS4 指研究使用的 OTA。鱼眼列表使用根据小米 View 的缩放行为写出的 Compose 实现。分页适配器使用气压计应用中的状态换算，基础页指示绘制来自 AndroidX Wear Compose。原生鱼眼曲线、滚动条的按压展开与表冠高亮、滚轮的列焦点和三槽布局、列表行的高亮和按压反馈均有对应的固件实现可供对照。原生版本使用项目配色、表面轮廓与 Android 的公开 API，实机表现受系统字体、刷新率和输入硬件影响。480 × 480 的 Wear OS 模拟器已运行独立 AAR 消费应用，完成 72 个 View 的挂载和绘制、10 个 Drawable 的绘制，以及 4 个 Dialog 的显示与关闭。示例应用验证了横向卡片里的开关、卡片折叠和恢复、鱼眼列表滚动以及底键的拉伸。表冠验证使用模拟器注入的 Android 旋转输入事件，检查了列表正反向滚动和时间列间的焦点切换。真机的像素效果、表冠手感及其他交互细节仍待实机对照。

## 从源码构建

配置 Android SDK 36 和 JDK 17 后执行 `./gradlew :miuix-wear:assembleRelease :demo:assembleDebug`。库产物位于 `library/build/outputs/aar/miuix-wear-release.aar`。演示应用直接编译本项目源码。
