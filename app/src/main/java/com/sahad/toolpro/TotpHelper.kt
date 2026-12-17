package com.sahad.toolpro

import java.nio.ByteBuffer
import java.util.Locale
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

object TotpHelper {
    private const val BASE32_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"

    fun generateTotp(secretRaw: String): String {
        val clean = secretRaw.uppercase(Locale.US).replace(Regex("[^A-Z2-7]"), "")
        if (clean.isEmpty()) return ""
        val key = decodeBase32(clean)
        val timeStep = System.currentTimeMillis() / 1000L / 30L
        val data = ByteBuffer.allocate(8).putLong(timeStep).array()

        val mac = Mac.getInstance("HmacSHA1")
        mac.init(SecretKeySpec(key, "HmacSHA1"))
        val hash = mac.doFinal(data)

        val offset = hash[hash.size - 1].toInt() and 0x0F
        val binary = ((hash[offset].toInt() and 0x7F) shl 24) or
            ((hash[offset + 1].toInt() and 0xFF) shl 16) or
            ((hash[offset + 2].toInt() and 0xFF) shl 8) or
            (hash[offset + 3].toInt() and 0xFF)

        val otp = binary % 1_000_000
        return String.format(Locale.US, "%06d", otp)
    }

    private fun decodeBase32(base32: String): ByteArray {
        val out = ArrayList<Byte>()
        var buffer = 0
        var bitsLeft = 0
        for (c in base32) {
            val valIdx = BASE32_CHARS.indexOf(c)
            if (valIdx < 0) continue
            buffer = (buffer shl 5) or valIdx
            bitsLeft += 5
            if (bitsLeft >= 8) {
                bitsLeft -= 8
                out.add(((buffer shr bitsLeft) and 0xFF).toByte())
            }
        }
        return out.toByteArray()
    }
}
