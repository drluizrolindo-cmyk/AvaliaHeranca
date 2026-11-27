package br.com.heranca.avalia

import android.content.Context

object Link {
    const val PADRAO = "https://search.google.com/local/writereview?placeid=ChIJq-tEtdUzWpMRBS8Xcg8GUcY"
    fun ler(c: Context): String =
        c.getSharedPreferences("cfg", 0).getString("link", PADRAO) ?: PADRAO
    fun salvar(c: Context, url: String) =
        c.getSharedPreferences("cfg", 0).edit().putString("link", url).apply()
}
