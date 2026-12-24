package com.ramizbasir.kitapligim

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ramizbasir.kitapligim.databinding.ActivityKitapDetayBinding

class KitapDetayActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKitapDetayBinding
    private lateinit var puanButonlari: List<RadioButton>
    private var kitapId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(YASAM_ETIKETI, "onCreate")
        binding = ActivityKitapDetayBinding.inflate(layoutInflater)
        setContentView(binding.root)
        puanButonlari = listOf(
            binding.rbPuan1, binding.rbPuan2, binding.rbPuan3, binding.rbPuan4, binding.rbPuan5
        )

        kitapId = intent.getIntExtra(EXTRA_KITAP_ID, -1)
        val kitap = KitapDeposu.kitapBul(kitapId)
        if (kitap == null) {
            Toast.makeText(this, R.string.kitap_bulunamadi, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.etOkunanSayfa.setText(kitap.okunanSayfa.toString())
        kitabiGoster(kitap)
        butonlariKur()
    }

    private fun butonlariKur() {
        binding.btnGuncelle.setOnClickListener { sayfayiGuncelle() }
        binding.btnPaylas.setOnClickListener { kitabiPaylas() }
        binding.btnInternetteAra.setOnClickListener { internetteAra() }
        binding.btnSil.setOnClickListener { kitabiSil() }

        puanButonlari.forEachIndexed { sira, buton ->
            buton.setOnClickListener { puanVer(sira + 1) }
        }
    }

    private fun kitabiGoster(kitap: Kitap) {
        binding.tvAd.text = kitap.ad
        binding.tvYazar.text = getString(R.string.yazar_bilgisi, kitap.yazar)
        binding.tvTur.text = getString(R.string.tur_bilgisi, getString(Turler.adKaynagi(kitap.tur)))
        binding.tvSayfa.text = getString(
            R.string.sayfa_durumu, kitap.okunanSayfa, kitap.sayfaSayisi, kitap.okumaYuzdesi()
        )
        binding.tvDurumMesaji.setText(durumMesaji(kitap))
        puaniGoster(kitap)
    }

    private fun durumMesaji(kitap: Kitap): Int {
        val yuzde = kitap.okumaYuzdesi()
        return when {
            // 500 sayfalık kitapta 3 sayfa %0 çıkar; başlanmış sayılması için sayfaya bakılır.
            kitap.okunanSayfa == 0 -> R.string.mesaj_baslanmadi
            yuzde < 50 -> R.string.mesaj_guzel_gidiyor
            yuzde < 100 -> R.string.mesaj_yariyi_gecti
            else -> R.string.mesaj_bitti
        }
    }

    private fun puaniGoster(kitap: Kitap) {
        // RadioGroup'u kapatmak seçenekleri kapatmaz, her biri ayrı ayarlanır.
        for (buton in puanButonlari) {
            buton.isEnabled = kitap.okunduMu()
        }

        val puan = kitap.puan
        if (puan == null) {
            binding.rgPuan.clearCheck()
            binding.tvPuan.setText(R.string.puan_yok)
        } else {
            binding.rgPuan.check(puanButonlari[puan - 1].id)
            binding.tvPuan.text =
                getString(R.string.puan_bilgisi, getString(R.string.yildiz).repeat(puan))
        }
    }

    private fun sayfayiGuncelle() {
        val kitap = KitapDeposu.kitapBul(kitapId) ?: return
        val yeniSayfa = binding.etOkunanSayfa.text.toString().toIntOrNull()

        if (yeniSayfa == null || !KitapDeposu.okunanSayfayiGuncelle(kitapId, yeniSayfa)) {
            binding.etOkunanSayfa.error = getString(R.string.hata_okunan_sayfa, kitap.sayfaSayisi)
            return
        }
        binding.etOkunanSayfa.error = null
        degisikligiYansit()
    }

    private fun puanVer(puan: Int) {
        if (KitapDeposu.puanVer(kitapId, puan)) degisikligiYansit()
    }

    private fun degisikligiYansit() {
        KitapDeposu.kitapBul(kitapId)?.let { kitabiGoster(it) }
        sonucuHazirla(silindi = false)
    }

    private fun kitabiSil() {
        KitapDeposu.kitapSil(kitapId)
        sonucuHazirla(silindi = true)
        finish()
    }

    private fun sonucuHazirla(silindi: Boolean) {
        val cevap = Intent()
        cevap.putExtra(EXTRA_KITAP_ID, kitapId)
        cevap.putExtra(EXTRA_SILINDI, silindi)
        setResult(RESULT_OK, cevap)
    }

    private fun kitabiPaylas() {
        val kitap = KitapDeposu.kitapBul(kitapId) ?: return
        val paylasIntent = Intent(Intent.ACTION_SEND)
        paylasIntent.type = "text/plain"
        paylasIntent.putExtra(
            Intent.EXTRA_TEXT, getString(R.string.paylasim_metni, kitap.ad, kitap.yazar)
        )
        disUygulamaAc(Intent.createChooser(paylasIntent, getString(R.string.paylas)))
    }

    private fun internetteAra() {
        val kitap = KitapDeposu.kitapBul(kitapId) ?: return
        val adres = Uri.parse(ARAMA_ADRESI + Uri.encode(kitap.ad))
        disUygulamaAc(Intent(Intent.ACTION_VIEW, adres))
    }

    private fun disUygulamaAc(intent: Intent) {
        try {
            startActivity(intent)
        } catch (hata: ActivityNotFoundException) {
            Toast.makeText(this, R.string.uygulama_bulunamadi, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(YASAM_ETIKETI, "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(YASAM_ETIKETI, "onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(YASAM_ETIKETI, "onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(YASAM_ETIKETI, "onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(YASAM_ETIKETI, "onDestroy")
    }

    companion object {
        const val EXTRA_KITAP_ID = "kitap_id"
        const val EXTRA_SILINDI = "silindi"
        private const val YASAM_ETIKETI = "YasamDongusu"
        private const val ARAMA_ADRESI = "https://www.google.com/search?q="
    }
}
