package com.focusmind.artgallery

import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.focusmind.artgallery.databinding.CardPaintingBinding
import com.squareup.picasso.Picasso
import org.json.JSONObject

//class PaintingAdapter(val paintings: ArrayList<Painting>) :
//    RecyclerView.Adapter<PaintingAdapter.PaintingViewHolder>() {
//
//    class PaintingViewHolder(val binding: CardPaintingBinding) :
//        RecyclerView.ViewHolder(binding.root)
//
//    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PaintingViewHolder {
//        val binding = CardPaintingBinding.inflate(
//            LayoutInflater.from(parent.context), parent, false
//        )
//        return PaintingViewHolder(binding)
//    }
//
//    override fun onBindViewHolder(holder: PaintingViewHolder, position: Int) {
//        val context = holder.itemView.context
//        val painting = paintings[position]
//
//        // Gambar: Template = drawable di app, External Image = URL (Picasso)
//        if (painting.jenis_gambar == "Template") {
//            val imgId = context.resources.getIdentifier(
//                painting.gambar, "drawable", context.packageName
//            )
//            if (imgId != 0) {
//                holder.binding.imgPainting.setImageResource(imgId)
//            } else {
//                holder.binding.imgPainting.setImageResource(R.drawable.gallery)
//            }
//        } else {
//            val builder = Picasso.Builder(context)
//            builder.listener { _, _, exception -> exception.printStackTrace() }
//            builder.build().load(painting.gambar).into(holder.binding.imgPainting)
//        }
//
//        with(holder.binding) {
//            txtJudul.text = painting.judul
//            txtUsername.text = "oleh ${painting.username}"
//            txtKategori.text = painting.kategori
//            btnLike.text = likeText(painting)
//
//            // Klik card -> buka DetailActivity
//            cardPainting.setOnClickListener {
//                val intent = Intent(context, DetailActivity::class.java)
//                intent.putExtra("id_lukisan", painting.id_lukisan)
//                context.startActivity(intent)
//            }
//
//            // Like / unlike -> kirim ke add_like.php
//            btnLike.setOnClickListener {
//                val q = Volley.newRequestQueue(context)
//                val url = GalleryData.BASE_URL + "add_like.php"
//                val stringRequest = object : StringRequest(
//                    Request.Method.POST, url,
//                    Response.Listener<String> {
//                        Log.d("cekparams", it)
//                        val obj = JSONObject(it)
//                        if (obj.getBoolean("success")) {
//                            painting.jumlah_like = obj.getInt("jumlah_like")
//                            painting.sudah_like =
//                                if (obj.getString("action") == "liked") 1 else 0
//                            btnLike.text = likeText(painting)
//                        }
//                    },
//                    Response.ErrorListener {
//                        Log.e("cekparams", it.message.toString())
//                    }
//                ) {
//                    override fun getParams(): MutableMap<String, String> {
//                        val params = HashMap<String, String>()
//                        params["id_user"] = GalleryData.idUser.toString()
//                        params["id_lukisan"] = painting.id_lukisan.toString()
//                        return params
//                    }
//                }
//                q.add(stringRequest)
//            }
//        }
//    }
//
//    override fun getItemCount(): Int {
//        return paintings.size
//    }
//
//    private fun likeText(painting: Painting): String {
//        return if (painting.sudah_like == 1) "♥ ${painting.jumlah_like}"
//        else "♡ ${painting.jumlah_like}"
//    }
//}