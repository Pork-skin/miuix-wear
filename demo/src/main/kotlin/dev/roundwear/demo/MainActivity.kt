package dev.roundwear.demo

import android.os.Bundle
import android.view.WindowInsets
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import dev.roundwear.widgets.EdgeButton
import dev.roundwear.widgets.FisheyeColumn
import dev.roundwear.widgets.XwAcceptDenyDialog
import dev.roundwear.widgets.XwBevelKey
import dev.roundwear.widgets.XwCircleProgress
import dev.roundwear.widgets.XwGlass
import dev.roundwear.widgets.XwListItem
import dev.roundwear.widgets.XwRectProgress
import dev.roundwear.widgets.XwScrollFrame
import dev.roundwear.widgets.XwTextButton
import dev.roundwear.widgets.XwTimePicker
import dev.roundwear.widgets.XwTitleBar
import dev.roundwear.widgets.rememberXwTimePickerState
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialPage = DemoPage.entries.firstOrNull { it.name.equals(intent.getStringExtra("screen"), true) }
        setContent { Gallery(initialPage) }
        window.decorView.windowInsetsController?.hide(WindowInsets.Type.systemBars())
    }
}

private enum class DemoPage(val label: String, val subtitle: String) {
    Cards("Horizontal cards", "Weather and route status"),
    Folding("Folding card", "Workout summary"),
    Material("Glass buttons", "Bloom and bevel"),
    Time("Time wheel", "Rotate or swipe"),
    Progress("Progress", "Drag the meter"),
    Dialog("Confirm action", "Dialog actions")
}

private val CanvasColor = Color(0xFF101817)
private val Tint = Color(0xFF9FE9CF)

@Composable
private fun Gallery(initialPage: DemoPage?) {
    var current by rememberSaveable { mutableStateOf(initialPage) }
    val back = { current = null }
    val page = current
    BackHandler(page != null, onBack = back)
    Box(Modifier.fillMaxSize().background(CanvasColor), contentAlignment = Alignment.Center) {
        when (page) {
            DemoPage.Cards -> CardsPage(back)
            DemoPage.Folding -> FoldingCardPage(back)
            DemoPage.Material -> MaterialPage(back)
            DemoPage.Time -> TimePage(back)
            DemoPage.Progress -> ProgressPage(back)
            DemoPage.Dialog -> DialogPage(back)
            null -> GalleryList { current = it }
        }
    }
}

@Composable
private fun GalleryList(open: (DemoPage) -> Unit) {
    val state = rememberTransformingLazyColumnState()
    val scope = rememberCoroutineScope()
    XwScrollFrame(state, Modifier.fillMaxSize(), autoHide = false) {
        FisheyeColumn(
            count = DemoPage.entries.size + 1,
            excludeFromFisheye = { it == 0 },
            state = state,
            edgeButton = { motion ->
                EdgeButton("Back to top", { scope.launch { state.scrollToItem(0) } }, motion = motion)
            }
        ) { index ->
            if (index == 0) XwTitleBar("Widget gallery")
            else {
                val page = DemoPage.entries[index - 1]
                XwListItem(page.label, subtitle = page.subtitle, onClick = { open(page) })
            }
        }
    }
}

@Composable
private fun MaterialPage(back: () -> Unit) {
    var active by rememberSaveable { mutableStateOf(false) }
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        XwTitleBar("Glass buttons", onBack = back)
        XwTextButton(
            if (active) "Highlight" else "Regular",
            { active = !active },
            material = if (active) XwGlass.Highlight else XwGlass.Regular
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            XwBevelKey("Regular", false, { active = false }) { Label("‹") }
            XwBevelKey("Highlight", true, { active = true }) { Label("›") }
        }
    }
}

@Composable
private fun TimePage(back: () -> Unit) {
    val time = rememberXwTimePickerState(7, 30)
    Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            XwTitleBar("Time wheel", onBack = back)
            XwTimePicker(time, "Hour", "Minute")
        }
    }
}

@Composable
private fun ProgressPage(back: () -> Unit) {
    var fraction by rememberSaveable { mutableFloatStateOf(.65f) }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        XwTitleBar("Drag the meter", onBack = back)
        Row(
            Modifier.padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            XwRectProgress(fraction, onValueChange = { fraction = it }, color = Tint)
            XwCircleProgress((fraction * 100).toInt(), unit = "%", color = Tint, track = Color.DarkGray)
        }
    }
}

@Composable
private fun DialogPage(back: () -> Unit) {
    var showDialog by rememberSaveable { mutableStateOf(true) }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        XwTitleBar("Dialog", onBack = back)
        XwTextButton("Open dialog", { showDialog = true })
    }
    if (showDialog) {
        XwAcceptDenyDialog(
            "Save changes?", "Use these settings for the next session.",
            "Save", "Cancel", { showDialog = false }, { showDialog = false }
        )
    }
}

@Composable
private fun Label(text: String) {
    BasicText(text, style = TextStyle(color = Tint, fontSize = 24.sp))
}
