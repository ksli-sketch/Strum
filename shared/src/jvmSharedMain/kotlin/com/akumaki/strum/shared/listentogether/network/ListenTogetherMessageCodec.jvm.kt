package com.akumaki.strum.shared.listentogether.network

import com.akumaki.strum.listentogether.codec.MessageCodec

internal actual fun createListenTogetherMessageCodec(): ListenTogetherMessageCodec = MessageCodec()
