package com.github.zev88.juneygift.engine.adapter.compose

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import kotlin.math.max
import kotlin.math.min

@Composable
internal fun VirtualScreen(modifier: Modifier, paint: DrawScope.(scale: Int) -> Unit) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val scale = max(1, min(constraints.maxWidth / VirtualScreenSize.WIDTH, constraints.maxHeight / VirtualScreenSize.HEIGHT))
        val pixel = with(LocalDensity.current) { scale.toDp() }
        Canvas(Modifier.size(pixel * VirtualScreenSize.WIDTH, pixel * VirtualScreenSize.HEIGHT)) { paint(scale) }
    }
}

object VirtualScreenSize {
    const val WIDTH = 160
    const val HEIGHT = 144
}
