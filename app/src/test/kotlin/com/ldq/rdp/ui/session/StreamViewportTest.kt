package com.ldq.rdp.ui.session

import org.junit.Assert.assertEquals
import org.junit.Test

class StreamViewportTest {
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
    assertEquals(StreamViewport.Transform(1.5f, 0f, -400f),
      StreamViewport.resolve(150, 800f, 1000f, 500f, 1000f, 600f, -400f))
    assertEquals(3f, StreamViewport.resolve(500, 100f, 100f, 100f, 100f, 0f, 0f).scale)
  }
}
