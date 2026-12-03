package com.akumaki.strum.shared.backup

import com.akumaki.strum.shared.constants.ArtistNameAliasesJsonKey
import com.akumaki.strum.shared.settings.ArtistNameAliases
import com.akumaki.strum.shared.settings.PortableSetting
import com.akumaki.strum.shared.settings.PortableSettings
import com.akumaki.strum.shared.settings.SettingType
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

fun PortableSettings?.withLegacyArtistNameAliases(serialized: String): PortableSettings {
    val aliases = ArtistNameAliases.deserialize(serialized)
    val settings = this ?: PortableSettings(entries = emptyList())
    return settings.copy(
        entries =
            settings.entries.filterNot { it.key == ArtistNameAliasesJsonKey } +
                PortableSetting(ArtistNameAliasesJsonKey, SettingType.STRING, Json.encodeToString(aliases)),
    )
}
