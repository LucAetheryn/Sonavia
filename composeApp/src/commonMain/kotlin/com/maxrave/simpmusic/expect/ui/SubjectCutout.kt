package com.maxrave.simpmusic.expect.ui

/**
 * Cuts the main subject (usually a person) out of a photo and returns it as a transparent PNG the
 * same size as the photo, or null when the platform cannot do it or the model is unavailable.
 */
expect suspend fun cutOutSubject(bytes: ByteArray): ByteArray?
