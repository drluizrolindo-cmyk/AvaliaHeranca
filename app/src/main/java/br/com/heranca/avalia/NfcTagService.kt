package br.com.heranca.avalia

import android.nfc.cardemulation.HostApduService
import android.os.Bundle

/** Faz o celular se comportar como um adesivo NFC (Type 4) contendo o link. */
class NfcTagService : HostApduService() {
    private val ok = byteArrayOf(0x90.toByte(), 0x00)
    private val erro = byteArrayOf(0x6A.toByte(), 0x82.toByte())
    private val cc = byteArrayOf(
        0x00, 0x0F, 0x20, 0x00, 0x3B, 0x00, 0x34, 0x04, 0x06,
        0xE1.toByte(), 0x04, 0x0F, 0xFF.toByte(), 0x00, 0xFF.toByte()
    )
    private var arquivo: ByteArray? = null

    private fun ndef(): ByteArray {
        var url = Link.ler(this)
        var prefixo: Byte = 0x00
        if (url.startsWith("https://")) { prefixo = 0x04; url = url.removePrefix("https://") }
        else if (url.startsWith("http://")) { prefixo = 0x03; url = url.removePrefix("http://") }
        val payload = byteArrayOf(prefixo) + url.toByteArray(Charsets.UTF_8)
        val registro = byteArrayOf(0xD1.toByte(), 0x01, payload.size.toByte(), 'U'.code.toByte()) + payload
        val n = registro.size
        return byteArrayOf((n shr 8).toByte(), n.toByte()) + registro
    }

    override fun processCommandApdu(apdu: ByteArray, extras: Bundle?): ByteArray {
        if (apdu.size < 4) return erro
        val ins = apdu[1].toInt() and 0xFF
        if (ins == 0xA4) { // SELECT
            val p1 = apdu[2].toInt() and 0xFF
            if (p1 == 0x04) return ok // seleção do aplicativo NDEF
            if (apdu.size >= 7) {
                val id = ((apdu[5].toInt() and 0xFF) shl 8) or (apdu[6].toInt() and 0xFF)
                arquivo = when (id) { 0xE103 -> cc; 0xE104 -> ndef(); else -> null }
                return if (arquivo != null) ok else erro
            }
            return erro
        }
        if (ins == 0xB0) { // READ BINARY
            val dados = arquivo ?: return erro
            val offset = ((apdu[2].toInt() and 0xFF) shl 8) or (apdu[3].toInt() and 0xFF)
            var le = if (apdu.size > 4) apdu[4].toInt() and 0xFF else 0
            if (le == 0) le = 256
            if (offset > dados.size) return erro
            val fim = minOf(dados.size, offset + le)
            return dados.copyOfRange(offset, fim) + ok
        }
        return erro
    }

    override fun onDeactivated(reason: Int) { arquivo = null }
}
