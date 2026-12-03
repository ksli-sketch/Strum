package com.akumaki.strum.desktop.deviceconnect

import com.akumaki.strum.shared.deviceconnect.DeviceConnectDeviceType
import com.akumaki.strum.shared.deviceconnect.DeviceConnectManager

object DesktopDeviceConnect {
    val manager = DeviceConnectManager(localDeviceType = DeviceConnectDeviceType.DESKTOP)
}
