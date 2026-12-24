package com.ramizbasir.kitapligim

import androidx.annotation.StringRes

data class Kitap(
    val id: Int,
    val ad: String,
    val yazar: String,
    val tur: String,
    val sayfaSayisi: Int,
    val okunanSayfa: Int,
    val puan: Int?
) {
    fun okunduMu(): Boolean = okunanSayfa == sayfaSayisi

    // Önce çarpılır, sonra bölünür; tersi yapılırsa tam sayı bölmesi 0 verir.
    fun okumaYuzdesi(): Int = okunanSayfa * 100 / sayfaSayisi
}

// Filtre ve ekleme formu aynı tür listesini buradan alır.
// Kitapta türün anahtarı saklanır, ekranda görünen adı strings.xml'den gelir.
object Turler {
    const val ROMAN = "roman"
    const val BILIM_KURGU = "bilim_kurgu"
    const val POLISIYE = "polisiye"
    const val TARIH = "tarih"

    val hepsi: List<String> = listOf(ROMAN, BILIM_KURGU, POLISIYE, TARIH)

    @StringRes
    fun adKaynagi(tur: String): Int = when (tur) {
        ROMAN -> R.string.tur_roman
        BILIM_KURGU -> R.string.tur_bilim_kurgu
        POLISIYE -> R.string.tur_polisiye
        TARIH -> R.string.tur_tarih
        else -> R.string.tur_diger
    }
}
