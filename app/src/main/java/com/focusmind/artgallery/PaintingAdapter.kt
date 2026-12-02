//package com.focusmind.artgallery
//
//import android.content.Intent
//import android.util.Log
//import android.view.LayoutInflater
//import android.view.ViewGroup
//import androidx.recyclerview.widget.RecyclerView
//import com.android.volley.Request
//import com.android.volley.Response
//import com.android.volley.toolbox.StringRequest
//import com.android.volley.toolbox.Volley
//import com.focusmind.artgallery.databinding.LukisanCardBinding
//import com.squareup.picasso.Picasso
//import org.json.JSONObject
//
//class PaintingAdapter(val paintings: ArrayList<Painting>) :
//    RecyclerView.Adapter<PaintingAdapter.PaintingViewHolder>() {
//
//    class PaintingViewHolder(val binding: LukisanCardBinding) :
//        RecyclerView.ViewHolder(binding.root)
//
//    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PaintingViewHolder {
//        val binding = LukisanCardBinding.inflate(
//            LayoutInflater.from(parent.context), parent, false
//        )
//        return PaintingViewHolder(binding)
//    }
//
//    override fun onBindViewHolder(holder: PaintingViewHolder, position: Int) {
//        // Gambar: Template = drawable (Week 6), External Image = URL pakai Picasso
//        if (paintings[position].jenis_gambar == "Template") {
//            val imgId = holder.itemView.context.resources.getIdentifier(
//                paintings[position].gambar, "drawable", holder.itemView.context.packageName
//            )
//            holder.binding.imgLukisan.setImageResource(imgId)
//        } else {
//            val builder = Picasso.Builder(holder.itemView.context)
//            builder.listener { picasso, uri, exception -> exception.printStackTrace() }
//            builder.build().load(paintings[position].gambar).into(holder.binding.imgLukisan)
//        }
//
//        holder.binding.txtJudul.text = paintings[position].judul
//        holder.binding.txtSubjudul.text =
//            "oleh " + paintings[position].username + " • " + paintings[position].kategori
//
//        if (paintings[position].sudah_like == 1) {
//            holder.binding.btnLike.text = "LIKED (" + paintings[position].jumlah_like + ")"
//        } else {
//            holder.binding.btnLike.text = "LIKE (" + paintings[position].jumlah_like + ")"
//        }
//
//        // Klik card -> DetailActivity (Week 6)
//        holder.binding.cardLukisan.setOnClickListener {
//            val intent = Intent(holder.itemView.context, DetailActivity::class.java)
//            intent.putExtra("id_lukisan", paintings[position].id_lukisan)
//            holder.itemView.context.startActivity(intent)
//        }
//
//        // Share -> Implicit Intent ACTION_SEND (Week 12)
//        holder.binding.btnShare.setOnClickListener {
//            val sendIntent = Intent()
//            sendIntent.action = Intent.ACTION_SEND
//            sendIntent.putExtra(
//                Intent.EXTRA_TEXT,
//                paintings[position].judul + " oleh " + paintings[position].username +
//                        "\n" + paintings[position].deskripsi
//            )
//            sendIntent.type = "text/plain"
//            val shareIntent = Intent.createChooser(sendIntent, "Bagikan Lukisan")
//            holder.itemView.context.startActivity(shareIntent)
//        }
//
//        // Like / unlike (Week 11)
//        holder.binding.btnLike.setOnClickListener {
//            val q = Volley.newRequestQueue(holder.itemView.context)
//            val url = GalleryData.BASE_URL + "add_like.php"
//            val stringRequest = object : StringRequest(
//                Request.Method.POST, url,
//                Response.Listener {
//                    Log.d("cekparams", it)
//                    val obj = JSONObject(it)
//                    if (obj.getString("result") == "SUCCESS") {
//                        paintings[holder.adapterPosition].jumlah_like = obj.getInt("jumlah_like")
//                        if (obj.getString("action") == "liked") {
//                            paintings[holder.adapterPosition].sudah_like = 1
//                            holder.binding.btnLike.text = "LIKED (" + obj.getInt("jumlah_like") + ")"
//                        } else {
//                            paintings[holder.adapterPosition].sudah_like = 0
//                            holder.binding.btnLike.text = "LIKE (" + obj.getInt("jumlah_like") + ")"
//                        }
//                    }
//                },
//                Response.ErrorListener {
//                    Log.d("cekparams", it.message.toString())
//                }
//            ) {
//                override fun getParams(): MutableMap<String, String> {
//                    val params = HashMap<String, String>()
//                    params["id_user"] = GalleryData.idUser.toString()
//                    params["id_lukisan"] = paintings[holder.adapterPosition].id_lukisan.toString()
//                    return params
//                }
//            }
//            q.add(stringRequest)
//        }
//    }
//
//    override fun getItemCount(): Int {
//        return paintings.size
//    }
//}