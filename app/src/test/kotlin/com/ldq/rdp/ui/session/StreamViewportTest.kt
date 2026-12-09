package com.ldq.rdp.ui.session

import com.ldq.rdp.input.PointerCaptureController
import org.junit.Assert.assertEquals
import org.junit.Test

class StreamViewportTest {
  @Test fun enlargedSurfaceKeepsDirectTouchAtTheSameDesktopPoint() {
    val pointer = PointerCaptureController(1921, 1081)
    for (percent in StreamViewport.presets) {
      val scale = percent / 100f
      val w = (1000 * scale).toInt()
      val h = (600 * scale).toInt()
      // Native View receives coordinates in its enlarged layout, rather than a scaled canvas.
      assertEquals(480 to 810, pointer.moveAbsolute(w * 0.25f, h * 0.75f, w, h))
      assertEquals(1920 to 1080, pointer.moveAbsolute(w.toFloat(), h.toFloat(), w, h))
    }
  }

  @Test fun fitResetsPanAndRetainsLetterboxing() {
    assertEquals(StreamViewport.Transform(1f, 0f, 0f),
      StreamViewport.resolve(100, 1000f, 800f, 1000f, 625f, 400f, -200f))
  }

  @Test fun panningReachesAllFourEdgesWithoutExposingEmptySpace() {
    assertEquals(StreamViewport.Transform(2f, 500f, -225f),
      StreamViewport.resolve(200, 1000f, 800f, 1000f, 625f, 900f, -900f))
    assertEquals(StreamViewport.Transform(2f, -500f, 225f),
      StreamViewport.resolve(200, 1000f, 800f, 1000f, 625f, -900f, 900f))
  }

  @Test fun rotationOrNewDisplayClampsExistingPan() {
    assertEquals(StreamViewport.Transform(1.5f, 0f, -250f),
      StreamViewport.resolve(150, 800f, 1000f, 500f, 1000f, 600f, -400f))
    assertEquals(3f, StreamViewport.resolve(500, 100f, 100f, 100f, 100f, 0f, 0f).scale)
  }
}
