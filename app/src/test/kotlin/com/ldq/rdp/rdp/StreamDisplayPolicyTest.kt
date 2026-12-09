package com.ldq.rdp.rdp

import com.ldq.rdp.model.ConnectionProfile
import com.ldq.rdp.model.SessionProtocol
import org.junit.Assert.*
import org.junit.Test

class StreamDisplayPolicyTest {
  private val mac = ConnectionProfile(name = "Mac", host = "localhost", hostOs = "darwin",
    sessionProtocol = SessionProtocol.DIRECT_STREAM, privacyScreen = false)

  @Test fun macScaleOnlyChangesViewerPreferenceAndNeverHostDpiOrVirtualMode() {
    val base = mac.withUnifiedScale(175)
    val enlarged = base.withDisplayScale(150)
    assertEquals(150, enlarged.resolvedDisplayScale())
    assertEquals(base.streamScalePercent, enlarged.streamScalePercent)
    assertEquals(base.scalePercent, enlarged.scalePercent)
    assertEquals(base.width, enlarged.width)
    assertEquals(base.height, enlarged.height)
    assertEquals(StreamDisplayPolicy.HostSettings(false, 0), StreamDisplayPolicy.hostSettings(enlarged, false))
    assertEquals(150, enlarged.copy(width = 2560, height = 1440).resolvedDisplayScale())
    assertEquals(0, enlarged.withDisplayScale(0).resolvedDisplayScale())
  }

  @Test fun privacyKeepsRequiredWireBitButNeverUsesViewerScaleAsHostScale() {
    val enlarged = mac.copy(privacyScreen = true).withDisplayScale(200)
    assertEquals(StreamDisplayPolicy.HostSettings(true, 0), StreamDisplayPolicy.hostSettings(enlarged, false))
    assertEquals(200, enlarged.resolvedDisplayScale())
  }

  @Test fun windowsDpiAndWirelessExtendedDesktopKeepExistingBehavior() {
    val windows = mac.copy(hostOs = "windows", sessionProtocol = SessionProtocol.RDP).withDisplayScale(150)
    assertEquals(150, windows.resolvedRdpScalePercent())
    assertEquals(StreamDisplayPolicy.HostSettings(true, 150), StreamDisplayPolicy.hostSettings(windows, false))
    val extended = mac.withUnifiedScale(175).withDisplayScale(200)
    assertEquals(StreamDisplayPolicy.HostSettings(true, 175), StreamDisplayPolicy.hostSettings(extended, true))
  }

  @Test fun sameStoredProfileGetsCorrectPolicyAfterLateMacDiscovery() {
    val unknown = mac.copy(hostOs = "").withUnifiedScale(150)
    assertEquals(StreamDisplayPolicy.HostSettings(true, 150), StreamDisplayPolicy.hostSettings(unknown, false))
    assertEquals(StreamDisplayPolicy.HostSettings(false, 0),
      StreamDisplayPolicy.hostSettings(unknown.copy(hostOs = "darwin"), false))
  }
}
