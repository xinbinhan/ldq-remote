package com.ldq.rdp.ui.session

/** Phone-only magnification. Never changes stream pixels, desktop DPI, or wire config. */
internal object StreamViewport {
  val presets = listOf(100, 125, 150, 175, 200, 250, 300)

  data class Transform(val scale: Float, val x: Float, val y: Float)

  fun resolve(
    percent: Int, viewportWidth: Float, viewportHeight: Float,
    contentWidth: Float, contentHeight: Float, requestedX: Float, requestedY: Float,
  ): Transform {
    val scale = percent.coerceIn(100, 300) / 100f
    val limitX = ((contentWidth * scale - viewportWidth) / 2f).coerceAtLeast(0f)
    val limitY = ((contentHeight * scale - viewportHeight) / 2f).coerceAtLeast(0f)
    return Transform(scale, requestedX.coerceIn(-limitX, limitX), requestedY.coerceIn(-limitY, limitY))
  }
}
