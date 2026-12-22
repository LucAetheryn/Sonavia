package com.maxrave.simpmusic.ui.navigation.destination.home

import kotlinx.serialization.Serializable

/** Satu bagian Setelan (akun, pemutaran, lirik, tampilan, umum, data, sumber, info). */
@Serializable
data class SettingsSectionDestination(
    val section: String,
)
