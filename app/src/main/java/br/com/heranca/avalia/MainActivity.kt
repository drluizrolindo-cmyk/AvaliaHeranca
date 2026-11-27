package br.com.heranca.avalia

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.nfc.NfcAdapter
import android.os.Bundle
import android.view.Gravity
import android.view.WindowManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

class MainActivity : Activity() {
    private lateinit var qr: ImageView
    private lateinit var aviso: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val verde = Color.parseColor("#2E6B5E")
        val tela = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48); setBackgroundColor(Color.WHITE)
        }
        fun texto(t: String, tam: Float, cor: Int, negrito: Boolean = false) = TextView(this).apply {
            text = t; textSize = tam; setTextColor(cor); gravity = Gravity.CENTER
            if (negrito) typeface = Typeface.DEFAULT_BOLD; setPadding(0, 16, 0, 16)
        }
        val titulo = texto("Herança\nOdontologia da Família", 26f, verde, true)
        titulo.setOnLongClickListener { editarLink(); true } // toque longo = trocar link
        tela.addView(titulo)
        tela.addView(texto("⭐⭐⭐⭐⭐", 34f, Color.parseColor("#F4B400")))
        tela.addView(texto("Encoste seu celular\naqui atrás 📱", 28f, Color.BLACK, true))
        tela.addView(texto("e deixe sua avaliação no Google", 18f, Color.DKGRAY))
        qr = ImageView(this)
        tela.addView(qr, LinearLayout.LayoutParams(560, 560).apply { gravity = Gravity.CENTER; topMargin = 24 })
        tela.addView(texto("Não abriu? Aponte a câmera para o código", 15f, Color.GRAY))
        aviso = texto("", 15f, Color.RED, true)
        tela.addView(aviso)
        setContentView(tela)
    }

    override fun onResume() {
        super.onResume()
        qr.setImageBitmap(gerarQr(Link.ler(this)))
        val nfc = NfcAdapter.getDefaultAdapter(this)
        aviso.text = when {
            nfc == null -> "Este celular não tem NFC."
            !nfc.isEnabled -> "Ligue o NFC nas configurações do celular."
            else -> ""
        }
    }

    private fun gerarQr(url: String): Bitmap {
        val m = QRCodeWriter().encode(url, BarcodeFormat.QR_CODE, 512, 512)
        val bmp = Bitmap.createBitmap(512, 512, Bitmap.Config.RGB_565)
        for (x in 0 until 512) for (y in 0 until 512) bmp.setPixel(x, y, if (m[x, y]) Color.BLACK else Color.WHITE)
        return bmp
    }

    private fun editarLink() {
        val campo = EditText(this).apply { setText(Link.ler(this@MainActivity)) }
        AlertDialog.Builder(this).setTitle("Link de avaliação").setView(campo)
            .setPositiveButton("Salvar") { _, _ ->
                Link.salvar(this, campo.text.toString().trim()); onResume()
                Toast.makeText(this, "Link salvo", Toast.LENGTH_SHORT).show()
            }
            .setNeutralButton("Padrão") { _, _ -> Link.salvar(this, Link.PADRAO); onResume() }
            .setNegativeButton("Cancelar", null).show()
    }
}
