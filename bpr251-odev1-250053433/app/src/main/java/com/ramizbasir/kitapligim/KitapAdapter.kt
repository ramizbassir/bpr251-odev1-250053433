package com.ramizbasir.kitapligim

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.ramizbasir.kitapligim.databinding.SatirKitapBinding

class KitapAdapter(
    private val kitapTiklandi: (Kitap) -> Unit
) : RecyclerView.Adapter<KitapAdapter.KitapViewHolder>() {

    private val gosterilenler = mutableListOf<Kitap>()

    class KitapViewHolder(val binding: SatirKitapBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KitapViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return KitapViewHolder(SatirKitapBinding.inflate(inflater, parent, false))
    }

    override fun getItemCount(): Int = gosterilenler.size

    override fun onBindViewHolder(holder: KitapViewHolder, position: Int) {
        val kitap = gosterilenler[position]
        val context = holder.itemView.context

        holder.binding.tvAd.text = kitap.ad
        holder.binding.tvYazar.text = kitap.yazar
        holder.binding.tvTur.setText(Turler.adKaynagi(kitap.tur))
        holder.binding.tvDurum.text = durumYazisi(context, kitap)
        holder.binding.tvDurum.setTextColor(ContextCompat.getColor(context, durumRengi(kitap)))

        // Satırlar geri dönüştürüldüğü için renk her iki durumda da yazılır.
        val zeminRengi = if (kitap.okunduMu()) {
            R.color.satir_zemin_bitti
        } else {
            R.color.satir_zemin
        }
        holder.binding.cardKitap.setCardBackgroundColor(ContextCompat.getColor(context, zeminRengi))

        holder.itemView.setOnClickListener { kitapTiklandi(kitap) }
    }

    private fun durumYazisi(context: Context, kitap: Kitap): String {
        if (kitap.okunanSayfa == 0) return context.getString(R.string.baslanmadi)
        if (!kitap.okunduMu()) {
            return context.getString(
                R.string.sayfa_durumu,
                kitap.okunanSayfa,
                kitap.sayfaSayisi,
                kitap.okumaYuzdesi()
            )
        }
        val puan = kitap.puan ?: return context.getString(R.string.okundu)
        val yildizlar = context.getString(R.string.yildiz).repeat(puan)
        return context.getString(R.string.okundu_puanli, yildizlar)
    }

    private fun durumRengi(kitap: Kitap): Int = when {
        kitap.okunduMu() -> R.color.durum_bitti
        kitap.okunanSayfa > 0 -> R.color.durum_yarim
        else -> R.color.durum_baslanmadi
    }

    fun kitaplariGetir(): List<Kitap> = gosterilenler

    /** Yalnızca ilk açılışta ve filtre değiştiğinde çağrılır. */
    fun listeyiDegistir(yeniListe: List<Kitap>) {
        gosterilenler.clear()
        gosterilenler.addAll(yeniListe)
        notifyDataSetChanged()
    }

    fun kitapEklendi(kitap: Kitap) {
        // Ekran bu arada yeniden kurulduysa kitap listeye zaten girmiştir.
        if (gosterilenler.any { it.id == kitap.id }) return
        gosterilenler.add(kitap)
        notifyItemInserted(gosterilenler.lastIndex)
    }

    fun kitapGuncellendi(kitap: Kitap) {
        val sira = siraBul(kitap.id)
        if (sira == -1) return
        gosterilenler[sira] = kitap
        notifyItemChanged(sira)
    }

    fun kitapSilindi(id: Int) {
        val sira = siraBul(id)
        if (sira == -1) return
        gosterilenler.removeAt(sira)
        notifyItemRemoved(sira)
    }

    private fun siraBul(id: Int): Int = gosterilenler.indexOfFirst { it.id == id }
}
