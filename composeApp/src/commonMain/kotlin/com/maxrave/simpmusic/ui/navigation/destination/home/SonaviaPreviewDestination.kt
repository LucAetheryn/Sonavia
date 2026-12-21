package com.maxrave.simpmusic.ui.navigation.destination.home

import kotlinx.serialization.Serializable

/** Pratinjau dengan data contoh untuk tangkapan layar CI: `sonavia://preview/<kind>`. */
@Serializable
data class SonaviaPreviewDestination(
    val kind: String,
)
