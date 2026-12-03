package com.akumaki.strum.shared.playback

import com.akumaki.strum.shared.model.SongItem

const val QUEUE_SOURCE_ADDED_MANUALLY = "strum:queue-source:added-manually"
const val QUEUE_SOURCE_AUTO_MIX = "strum:queue-source:auto-mix"
const val QUEUE_SOURCE_RECOMMENDED = "strum:queue-source:recommended"

fun String?.isRecommendedQueueSource(): Boolean = this == QUEUE_SOURCE_RECOMMENDED || this == "Recommended"

fun String?.isAutoMixQueueSource(): Boolean = this == QUEUE_SOURCE_AUTO_MIX

fun String?.isRecommendationGeneratedQueueSource(): Boolean = isRecommendedQueueSource() || isAutoMixQueueSource()

fun SongItem.asManuallyAddedQueueItem(): SongItem =
    copy(
        queueSourceTitle =
            queueSourceTitle
                ?.takeUnless(String::isRecommendationGeneratedQueueSource)
                ?: QUEUE_SOURCE_ADDED_MANUALLY,
    )
