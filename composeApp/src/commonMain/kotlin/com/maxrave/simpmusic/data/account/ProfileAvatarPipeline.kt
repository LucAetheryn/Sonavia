package com.maxrave.simpmusic.data.account

import kotlinx.serialization.json.put

private const val ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
fun avatarJpegQualities() = listOf(90, 80, 70, 60, 50, 40)
fun selectAvatarJpegQuality(maxBytes: Int = 40000, sizeAtQuality: (Int) -> Int): Int? {
    require(maxBytes > 0)
    return avatarJpegQualities().firstOrNull { sizeAtQuality(it) in 1..maxBytes }
}
fun coverJpegQualities() = listOf(90, 80, 70, 60, 50, 40)
fun selectCoverJpegQuality(maxBytes: Int = 200000, sizeAtQuality: (Int) -> Int): Int? {
    require(maxBytes > 0)
    return coverJpegQualities().firstOrNull { sizeAtQuality(it) in 1..maxBytes }
}
fun validateCoverJpeg(bytes: ByteArray, maxBytes: Int = 200000) = maxBytes > 0 && bytes.isNotEmpty() && bytes.size <= maxBytes
fun profileMediaUpdateMask(field: String): List<String> {
    require(field == "avatar" || field == "cover")
    return listOf(field, "updatedAt")
}
fun buildProfileCoverFields(coverBase64: String?, updatedAt: Long): kotlinx.serialization.json.JsonObject =
    kotlinx.serialization.json.buildJsonObject {
        if (coverBase64 != null) {
            require(coverBase64.length <= 300000) { "Foto terlalu besar. Pilih foto lain." }
            put("cover", kotlinx.serialization.json.buildJsonObject { put("stringValue", coverBase64) })
        }
        put("updatedAt", kotlinx.serialization.json.buildJsonObject { put("integerValue", updatedAt.toString()) })
    }
fun validateAvatarJpeg(bytes: ByteArray, maxBytes: Int = 40000) =
    maxBytes > 0 && bytes.isNotEmpty() && bytes.size <= maxBytes
fun encodeProfileMediaBase64(bytes: ByteArray): String {
    val out = StringBuilder()
    var i = 0
    while (i < bytes.size) {
        val a = bytes[i++].toInt() and 255
        val hasB = i < bytes.size
        val b = if (hasB) bytes[i++].toInt() and 255 else 0
        val hasC = i < bytes.size
        val c = if (hasC) bytes[i++].toInt() and 255 else 0
        out.append(ALPHABET[a shr 2])
        out.append(ALPHABET[((a and 3) shl 4) or (b shr 4)])
        out.append(if (hasB) ALPHABET[((b and 15) shl 2) or (c shr 6)] else '=')
        out.append(if (hasC) ALPHABET[c and 63] else '=')
    }
    return out.toString()
}
fun decodeProfileMediaBase64(value: String, maxBytes: Int = 40000): ByteArray? {
    if (value.isEmpty() || value.length % 4 != 0 || value.length > ((maxBytes + 2) / 3) * 4) return null
    val out = ArrayList<Byte>()
    var i = 0
    while (i < value.length) {
        val a = ALPHABET.indexOf(value[i])
        val b = ALPHABET.indexOf(value[i + 1])
        val padC = value[i + 2] == '='
        val padD = value[i + 3] == '='
        val c = if (padC) 0 else ALPHABET.indexOf(value[i + 2])
        val d = if (padD) 0 else ALPHABET.indexOf(value[i + 3])
        if (a < 0 || b < 0 || c < 0 || d < 0 || (padC && !padD) ||
            (i + 4 < value.length && (padC || padD))) return null
        out.add(((a shl 2) or (b shr 4)).toByte())
        if (!padC) out.add((((b and 15) shl 4) or (c shr 2)).toByte())
        if (!padD) out.add((((c and 3) shl 6) or d).toByte())
        i += 4
    }
    return out.toByteArray().takeIf { it.isNotEmpty() && it.size <= maxBytes }
}
fun buildProfileMediaFields(avatarBase64: String?, updatedAt: Long): kotlinx.serialization.json.JsonObject =
    kotlinx.serialization.json.buildJsonObject {
        if (avatarBase64 != null) {
            require(avatarBase64.length <= 70000) { "Foto terlalu besar. Pilih foto lain." }
            put("avatar", kotlinx.serialization.json.buildJsonObject { put("stringValue", avatarBase64) })
        }
        put("updatedAt", kotlinx.serialization.json.buildJsonObject { put("integerValue", updatedAt.toString()) })
    }
