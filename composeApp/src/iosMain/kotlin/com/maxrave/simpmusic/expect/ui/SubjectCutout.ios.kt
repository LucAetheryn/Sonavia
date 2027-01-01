package com.maxrave.simpmusic.expect.ui

actual suspend fun cutOutSubject(bytes: ByteArray): Result<ByteArray> =
    Result.failure(UnsupportedOperationException("Potong foto hanya tersedia di Android"))
