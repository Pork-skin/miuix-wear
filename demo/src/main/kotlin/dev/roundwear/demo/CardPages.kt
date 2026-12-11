package dev.roundwear.demo

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.roundwear.widgets.XwFoldingCard
import dev.roundwear.widgets.XwHorizontalCard
import dev.roundwear.widgets.XwLineProgress
import dev.roundwear.widgets.XwSwitch
import dev.roundwear.widgets.XwTextButton
import dev.roundwear.widgets.XwTextButtonSize
import dev.roundwear.widgets.XwTitleBar

private val CardAccent = Color(0xFF9FE9CF)

@Composable
internal fun CardsPage(back: () -> Unit) {
    var offline by rememberSaveable { mutableStateOf(true) }
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 19.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        XwTitleBar("Trail status", onBack = back)
        XwHorizontalCard(
            title = "Weather",
            description = "Light rain",
            leading = { RainIcon() },
            trailing = {
                BasicText("14°", style = TextStyle(color = CardAccent, fontSize = 22.sp))
            }
        )
        XwHorizontalCard(
            title = "Offline map",
            description = if (offline) "Downloaded" else "Download off",
            trailing = { XwSwitch(offline, { offline = it }) }
        )
    }
}

@Composable
internal fun FoldingCardPage(back: () -> Unit) {
    var folded by rememberSaveable { mutableStateOf(false) }
    val progress by animateFloatAsState(
        targetValue = if (folded) 1f else 0f,
        animationSpec = tween(durationMillis = 650),
        label = "workout card fold"
    )
    Box(Modifier.fillMaxSize()) {
        XwTitleBar(
            "Workout",
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 23.dp),
            onBack = back
        )
        XwFoldingCard(
            fold = progress,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 55.dp).width(176.dp),
            compact = true
        ) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BasicText("Morning run", style = TextStyle(color = Color(0xFFABC3BC), fontSize = 14.sp))
                BasicText("5.2 km", style = TextStyle(color = Color.White, fontSize = 30.sp))
                XwLineProgress(.74f, color = CardAccent)
            }
        }
        XwTextButton(
            text = if (folded) "Expand" else "Fold",
            onClick = { folded = !folded },
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 20.dp),
            size = XwTextButtonSize.Medium
        )
    }
}

@Composable
private fun RainIcon() {
    Canvas(Modifier.size(27.dp)) {
        val upper = Color(0xFFD6EEE5)
        drawCircle(upper, size.width * .22f, Offset(size.width * .48f, size.height * .37f))
        drawCircle(upper, size.width * .16f, Offset(size.width * .72f, size.height * .47f))
        drawCircle(upper, size.width * .17f, Offset(size.width * .30f, size.height * .48f))
        for (index in 0..2) {
            val x = size.width * (.37f + index * .17f)
            drawLine(
                CardAccent,
                Offset(x, size.height * .69f),
                Offset(x - size.width * .08f, size.height * .85f),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}
