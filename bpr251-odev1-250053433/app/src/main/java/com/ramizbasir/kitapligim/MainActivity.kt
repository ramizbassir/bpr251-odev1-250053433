package com.ramizbasir.kitapligim

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.RadioButton
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.ramizbasir.kitapligim.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var kitapAdapter: KitapAdapter

    // null: "Tümü" seçili
    private var seciliTur: String? = null

    private val detaySonucu =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { sonuc ->
            if (sonuc.resultCode == RESULT_OK) {
                detaySonucunuIsle(sonuc.data)
            }
        }

    private val eklemeSonucu =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { sonuc ->
            if (sonuc.resultCode == RESULT_OK) {
                eklemeSonucunuIsle(sonuc.data)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        Log.d(ODEV_ETIKETI, getString(R.string.kimlik_satiri))

        listeyiKur()
        filtreyiKur()
        listeyiYenile()

        binding.btnKitapEkle.setOnClickListener {
            eklemeSonucu.launch(Intent(this, KitapEkleActivity::class.java))
        }
    }

    private fun listeyiKur() {
        kitapAdapter = KitapAdapter { kitap -> detayiAc(kitap.id) }
        binding.rvKitaplar.layoutManager = LinearLayoutManager(this)
        binding.rvKitaplar.adapter = kitapAdapter
    }

    private fun filtreyiKur() {
        filtreSecenegiEkle(getString(R.string.tumu), null)
        for (tur in Turler.hepsi) {
            filtreSecenegiEkle(getString(Turler.adKaynagi(tur)), tur)
        }
    }

    private fun filtreSecenegiEkle(yazi: String, tur: String?) {
        val secenek = RadioButton(this)
        secenek.id = View.generateViewId()
        secenek.isSaveEnabled = false
        secenek.text = yazi
        binding.rgTurFiltre.addView(secenek)
        if (tur == seciliTur) binding.rgTurFiltre.check(secenek.id)

        secenek.setOnClickListener {
            if (seciliTur != tur) {
                seciliTur = tur
                listeyiYenile()
            }
        }
    }

    private fun filtreyeUyuyorMu(kitap: Kitap): Boolean =
        seciliTur == null || kitap.tur == seciliTur

    private fun listeyiYenile() {
        val suzulenler = KitapDeposu.tumKitaplar().filter { kitap -> filtreyeUyuyorMu(kitap) }
        kitapAdapter.listeyiDegistir(suzulenler)
        ozetiGuncelle()
    }

    private fun ozetiGuncelle() {
        val kitaplar = kitapAdapter.kitaplariGetir()
        var toplamSayfa = 0
        for (kitap in kitaplar) {
            toplamSayfa += kitap.okunanSayfa
        }
        val okunduSayisi = kitaplar.count { it.okunduMu() }

        binding.tvOzet.text =
            getString(R.string.ozet_satiri, kitaplar.size, okunduSayisi, toplamSayfa)
        binding.tvBosListe.visibility = if (kitaplar.isEmpty()) View.VISIBLE else View.GONE
        binding.rvKitaplar.visibility = if (kitaplar.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun detayiAc(kitapId: Int) {
        val intent = Intent(this, KitapDetayActivity::class.java)
        intent.putExtra(KitapDetayActivity.EXTRA_KITAP_ID, kitapId)
        detaySonucu.launch(intent)
    }

    private fun detaySonucunuIsle(cevap: Intent?) {
        val kitapId = cevap?.getIntExtra(KitapDetayActivity.EXTRA_KITAP_ID, -1) ?: return
        val silindi = cevap.getBooleanExtra(KitapDetayActivity.EXTRA_SILINDI, false)

        if (silindi) {
            kitapAdapter.kitapSilindi(kitapId)
        } else {
            KitapDeposu.kitapBul(kitapId)?.let { kitapAdapter.kitapGuncellendi(it) }
        }
        ozetiGuncelle()
    }

    private fun eklemeSonucunuIsle(cevap: Intent?) {
        val kitapId = cevap?.getIntExtra(KitapEkleActivity.EXTRA_YENI_KITAP_ID, -1) ?: return
        val yeniKitap = KitapDeposu.kitapBul(kitapId) ?: return

        if (filtreyeUyuyorMu(yeniKitap)) {
            kitapAdapter.kitapEklendi(yeniKitap)
        }
        ozetiGuncelle()
    }

    companion object {
        private const val ODEV_ETIKETI = "ODEV"
    }
}
