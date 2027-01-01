package com.maxrave.simpmusic.expect.ui

/**
 * Cuts the main subject (usually a person) out of a photo and returns a transparent PNG, or a
 * failure whose message says why (no model yet, no network, unsupported platform).
 */
expect suspend fun cutOutSubject(bytes: ByteArray): Result<ByteArray>
