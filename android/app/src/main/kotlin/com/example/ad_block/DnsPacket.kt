
package com.example.ad_block

object DnsPacket {

    fun getDomain(data: ByteArray): String? {
        if (data.size < 17) return null

        val questionCount = readU16(data, 4)
        if (questionCount != 1) return null

        var pos = 12
        val parts = mutableListOf<String>()

        while (pos < data.size) {
            val length = data[pos].toInt() and 0xff
            pos++

            if (length == 0) break

            // Sıkıştırılmış veya geçersiz DNS adlarını reddet.
            if (length > 63 || (length and 0xC0) != 0) {
                return null
            }

            if (pos + length > data.size) return null

            val label = String(
                data,
                pos,
                length,
                Charsets.US_ASCII
            )

            if (label.any { it.code < 33 || it.code > 126 }) {
                return null
            }

            parts.add(label)
            pos += length
        }

        if (parts.isEmpty()) return null

        return parts.joinToString(".").lowercase()
    }

    fun blockedResponse(query: ByteArray): ByteArray {
        if (query.size < 17) return byteArrayOf()
        if (readU16(query, 4) != 1) return byteArrayOf()

        val response = query.copyOf()

        // QR = response, RD ve opcode korunur.
        response[2] = (
            (query[2].toInt() and 0x79) or 0x80
        ).toByte()

        // RA = 1, RCODE = 3 (NXDOMAIN).
        response[3] = 0x83.toByte()

        // Cevap, yetki ve ek kayıt sayıları sıfır.
        response[6] = 0
        response[7] = 0
        response[8] = 0
        response[9] = 0
        response[10] = 0
        response[11] = 0

        return response
    }

    private fun readU16(data: ByteArray, offset: Int): Int {
        return ((data[offset].toInt() and 0xff) shl 8) or
            (data[offset + 1].toInt() and 0xff)
    }
}
