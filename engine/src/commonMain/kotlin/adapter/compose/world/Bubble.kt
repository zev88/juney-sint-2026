package com.github.zev88.juneygift.engine.adapter.compose.world

import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

class Bubble(val imagePath: String, val colorKey: ColorKey) {
    fun drawAbove(canvas: DrawScope, image: ImageBitmap, bottomCenter: IntOffset, camera: Camera) {
        val size = camera.sizeOnScreen(IntSize(image.width, image.height))
        canvas.drawImage(
            image = image,
            dstOffset = IntOffset(bottomCenter.x - size.width / 2, bottomCenter.y - size.height),
            dstSize = size,
            filterQuality = FilterQuality.None,
        )
    }
}
