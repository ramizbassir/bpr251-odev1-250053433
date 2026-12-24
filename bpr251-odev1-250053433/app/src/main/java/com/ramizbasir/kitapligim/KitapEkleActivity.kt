package com.ramizbasir.kitapligim

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.RadioButton
import androidx.appcompat.app.AppCompatActivity
import com.ramizbasir.kitapligim.databinding.ActivityKitapEkleBinding

class KitapEkleActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKitapEkleBinding
    private var seciliTur = Turler.hepsi.first()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKitapEkleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        turSecenekleriniKur()
        binding.btnKaydet.setOnClickListener { kaydet() }
    }

    private fun turSecenekleriniKur() {
        for (tur in Turler.hepsi) {
            val secenek = RadioButton(this)
            secenek.id = View.generateViewId()
            secenek.isSaveEnabled = false
            secenek.setText(Turler.adKaynagi(tur))
            secenek.setOnClickListener { seciliTur = tur }
            binding.rgTur.addView(secenek)
            if (tur == seciliTur) binding.rgTur.check(secenek.id)
        }
    }

    private fun kaydet() {
        // Üçü de ayrı ayrı denetlenir ki hatalı her kutu kendi mesajını göstersin.
        val ad = doluMetinAl(binding.etAd, R.string.hata_ad_bos)
        val yazar = doluMetinAl(binding.etYazar, R.string.hata_yazar_bos)
        val sayfaSayisi = sayfaSayisiAl()
        if (ad == null || yazar == null || sayfaSayisi == null) return

        val yeniKitap = KitapDeposu.kitapEkle(ad, yazar, seciliTur, sayfaSayisi)
        val cevap = Intent()
        cevap.putExtra(EXTRA_YENI_KITAP_ID, yeniKitap.id)
        setResult(RESULT_OK, cevap)
        finish()
    }

    private fun doluMetinAl(kutu: EditText, hataMesaji: Int): String? {
        val metin = kutu.text.toString().trim()
        if (metin.isEmpty()) {
            kutu.error = getString(hataMesaji)
            return null
        }
        kutu.error = null
        return metin
    }

    private fun sayfaSayisiAl(): Int? {
        val sayi = binding.etSayfaSayisi.text.toString().toIntOrNull()
        if (sayi == null || sayi !in EN_AZ_SAYFA..EN_COK_SAYFA) {
            binding.etSayfaSayisi.error =
                getString(R.string.hata_sayfa_sayisi, EN_AZ_SAYFA, EN_COK_SAYFA)
            return null
        }
        binding.etSayfaSayisi.error = null
        return sayi
    }

    companion object {
        const val EXTRA_YENI_KITAP_ID = "yeni_kitap_id"
        private const val EN_AZ_SAYFA = 1
        private const val EN_COK_SAYFA = 5000
    }
}
