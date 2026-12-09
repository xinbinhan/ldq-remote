package com.ldq.rdp.rdp

import com.ldq.rdp.model.ConnectionProfile

/** Normal Mac control captures physical screens; viewer magnification never changes host DPI. */
internal object StreamDisplayPolicy {
  data class HostSettings(val useVirtualDisplay: Boolean, val scalePercent: Int)

  fun hostSettings(profile: ConnectionProfile, extend: Boolean): HostSettings = when {
    extend -> HostSettings(true, profile.streamScalePercent)
    profile.isMacOsHost -> HostSettings(profile.privacyScreen, 0) // privacy's legacy wire flag
    else -> HostSettings(profile.useVirtualDisplay, profile.streamScalePercent)
  }
}
