package com.focusmind.artgallery

import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.focusmind.artgallery.databinding.LukisanCardBinding
import com.squareup.picasso.Picasso
import org.json.JSONObject

class PaintingAdapter(
    private val paintings: ArrayList<Painting>
) : RecyclerView.Adapter<PaintingAdapter.PaintingViewHolder>() {

    class PaintingViewHolder(val binding: LukisanCardBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PaintingViewHolder {
        val binding = LukisanCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PaintingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PaintingViewHolder, position: Int) {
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
            txtNamaPelukis.text = "By ${painting.username}"
            btnLike.text = likeText(painting)

            cardViewLukisan.setOnClickListener {
                val intent = Intent(context, DetailActivity::class.java)
                intent.putExtra("id_lukisan", painting.id_lukisan)
                context.startActivity(intent)
            }

            btnLike.setOnClickListener {
                val queue = Volley.newRequestQueue(context)
                val url = GalleryData.BASE_URL + "add_like.php"
                val stringRequest = object : StringRequest(
                    Request.Method.POST, url,
                    Response.Listener<String> {
                        Log.d("cekparams", it)
                        val obj = JSONObject(it)
                        if (obj.getString("result") == "SUCCESS") {
                            painting.jumlah_like = obj.getInt("jumlah_like")
                            if (obj.getString("action") == "liked") {
                                painting.sudah_like = 1
                            } else {
                                painting.sudah_like = 0
                            }
                            btnLike.text = likeText(painting)
                        } else {
                            Toast.makeText(context, obj.getString("message"), Toast.LENGTH_SHORT).show()
                        }
                    },
                    Response.ErrorListener {
                        Log.e("cekparams", it.message.toString())
                    }
                ) {
                    override fun getParams(): MutableMap<String, String> {
                        val params = HashMap<String, String>()
                        params["id_user"] = GalleryData.idUser.toString()
                        params["id_lukisan"] = painting.id_lukisan.toString()
                        return params
                    }
                }
                queue.add(stringRequest)
            }
            btnShare.setOnClickListener {
                val sendIntent: Intent = Intent()
                sendIntent.action = Intent.ACTION_SEND
                sendIntent.putExtra(Intent.EXTRA_TEXT,"Painting \"${painting.judul}\" painted by ${painting.username}")
                sendIntent.type="text/plain"
                val shareIntent = Intent.createChooser(sendIntent, "Send Painting")
                context.startActivity(shareIntent)
            }
        }
    }

    override fun getItemCount(): Int {
        return paintings.size
    }

    private fun likeText(painting: Painting): String {
        return if (painting.sudah_like == 1) "★ ${painting.jumlah_like}"
        else "☆ ${painting.jumlah_like}"
    }
}