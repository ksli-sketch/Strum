package com.akumaki.strum.android.ui.menu

import androidx.compose.runtime.Composable
import com.akumaki.strum.shared.db.MusicDatabase
import com.akumaki.strum.shared.model.YTItem
import com.akumaki.strum.shared.ui.menu.SpeedDialToggle
import org.koin.compose.koinInject
import com.akumaki.strum.shared.ui.menu.rememberSpeedDialToggle as rememberSharedSpeedDialToggle

@Composable
internal fun rememberSpeedDialToggle(item: YTItem): SpeedDialToggle = rememberSharedSpeedDialToggle(item, koinInject<MusicDatabase>())
