package com.ramizbasir.kitapligim

object KitapDeposu {

    private val kitaplar = mutableListOf(
        Kitap(1, "Kürk Mantolu Madonna", "Sabahattin Ali", Turler.ROMAN, 160, 160, 5),
        Kitap(2, "Tutunamayanlar", "Oğuz Atay", Turler.ROMAN, 724, 210, null),
        Kitap(3, "İnce Memed", "Yaşar Kemal", Turler.ROMAN, 436, 0, null),
        Kitap(4, "Dune", "Frank Herbert", Turler.BILIM_KURGU, 712, 480, null),
        Kitap(5, "Vakıf", "Isaac Asimov", Turler.BILIM_KURGU, 280, 280, 4),
        Kitap(6, "Otostopçunun Galaksi Rehberi", "Douglas Adams", Turler.BILIM_KURGU, 208, 0, null),
        Kitap(7, "Doğu Ekspresinde Cinayet", "Agatha Christie", Turler.POLISIYE, 256, 256, 4),
        Kitap(8, "Beyoğlu Rapsodisi", "Ahmet Ümit", Turler.POLISIYE, 420, 95, null),
        Kitap(9, "Nutuk", "Mustafa Kemal Atatürk", Turler.TARIH, 600, 350, null),
        Kitap(10, "Sapiens", "Yuval Noah Harari", Turler.TARIH, 412, 0, null)
    )

    private var sonrakiId = kitaplar.size + 1

    fun tumKitaplar(): List<Kitap> = kitaplar.toList()

    fun kitapBul(id: Int): Kitap? = kitaplar.find { it.id == id }

    fun kitapEkle(ad: String, yazar: String, tur: String, sayfaSayisi: Int): Kitap {
        val yeniKitap = Kitap(
            id = sonrakiId,
            ad = ad,
            yazar = yazar,
            tur = tur,
            sayfaSayisi = sayfaSayisi,
            okunanSayfa = 0,
            puan = null
        )
        kitaplar.add(yeniKitap)
        sonrakiId++
        return yeniKitap
    }

    /** Sayfa aralık dışındaysa ya da kitap yoksa false döner. */
    fun okunanSayfayiGuncelle(id: Int, yeniSayfa: Int): Boolean {
        val eski = kitapBul(id) ?: return false
        if (yeniSayfa !in 0..eski.sayfaSayisi) return false

        val guncel = eski.copy(okunanSayfa = yeniSayfa)
        // Kitap bitmemiş hâle döndüyse puanı da kalmaz.
        degistir(if (guncel.okunduMu()) guncel else guncel.copy(puan = null))
        return true
    }

    /** Yalnızca bitmiş kitaba 1-5 arası puan verilir. */
    fun puanVer(id: Int, puan: Int): Boolean {
        val eski = kitapBul(id) ?: return false
        if (!eski.okunduMu() || puan !in 1..5) return false
        degistir(eski.copy(puan = puan))
        return true
    }

    fun kitapSil(id: Int): Boolean = kitaplar.removeAll { it.id == id }

    private fun degistir(guncel: Kitap) {
        val sira = kitaplar.indexOfFirst { it.id == guncel.id }
        if (sira != -1) kitaplar[sira] = guncel
    }
}
