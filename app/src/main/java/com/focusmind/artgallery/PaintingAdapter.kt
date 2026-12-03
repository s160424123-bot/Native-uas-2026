
package com.focusmind.artgallery

import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.focusmind.artgallery.databinding.LukisanCardBinding
import com.squareup.picasso.Picasso
import org.json.JSONObject

class PaintingAdapter(
    private val paintings: ArrayList<Painting>
) : RecyclerView.Adapter<PaintingAdapter.PaintingViewHolder>() {

    class PaintingViewHolder(
        val binding: LukisanCardBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PaintingViewHolder {
        val binding = LukisanCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PaintingViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: PaintingViewHolder,
        position: Int
    ) {
        val context = holder.itemView.context
        val painting = paintings[position]

        with(holder.binding) {

            if (painting.jenis_gambar == "Template") {
                val imgId = context.resources.getIdentifier(
                    painting.gambar,
                    "drawable",
                    context.packageName
                )

                if (imgId != 0) {
                    imgLukisan.setImageResource(imgId)
                } else {
                    imgLukisan.setImageResource(R.drawable.gallery)
                }

            } else {
                Picasso.get()
                    .load(painting.gambar)
                    .placeholder(R.drawable.gallery)
                    .error(R.drawable.gallery)
                    .into(imgLukisan)
            }

            txtNamaLukisan.text = painting.judul
            txtNamaPelukis.text = "oleh ${painting.username}"

            btnLike.text = if (painting.sudah_like == 1) {
                "LIKED"
            } else {
                "LIKE"
            }

            cardViewLukisan.setOnClickListener {
                val intent = Intent(context, DetailActivity::class.java)
                intent.putExtra("id_lukisan", painting.id_lukisan)
                context.startActivity(intent)
            }

            btnLike.setOnClickListener {
                val queue = Volley.newRequestQueue(context)
                val url = GalleryData.BASE_URL + "add_like.php"

                val request = object : StringRequest(
                    Request.Method.POST,
                    url,
                    { response ->
                        Log.d("cekparams", response)

                        try {
                            val obj = JSONObject(response)

                            if (obj.getBoolean("success")) {
                                painting.jumlah_like =
                                    obj.getInt("jumlah_like")

                                painting.sudah_like =
                                    if (obj.getString("action") == "liked") 1 else 0

                                btnLike.text =
                                    if (painting.sudah_like == 1) "LIKED" else "LIKE"
                            }

                        } catch (e: Exception) {
                            Log.e("cekparams", "Parsing error: ${e.message}")
                        }
                    },
                    { error ->
                        Log.e("cekparams", "Volley error: ${error.message}")
                    }
                ) {
                    override fun getParams(): MutableMap<String, String> {
                        return hashMapOf(
                            "id_user" to GalleryData.idUser.toString(),
                            "id_lukisan" to painting.id_lukisan.toString()
                        )
                    }
                }

                queue.add(request)
            }

            btnShare.setOnClickListener {
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "Painting \"${painting.judul}\" painted by ${painting.username}"
                    )
                    type = "text/plain"
                }

                val shareIntent = Intent.createChooser(
                    sendIntent,
                    "Send Painting"
                )

                context.startActivity(shareIntent)
            }
        }
    }

    override fun getItemCount(): Int {
        return paintings.size
    }
}
