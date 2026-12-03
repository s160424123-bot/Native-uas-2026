package com.focusmind.artgallery

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.focusmind.artgallery.databinding.ActivityDetailBinding
import com.squareup.picasso.Picasso
import org.json.JSONObject

class DetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val idLukisan = intent.getIntExtra("id_lukisan", 0)
        loadDetail(idLukisan)
    }

    private fun loadDetail(idLukisan: Int) {
        val q = Volley.newRequestQueue(this)
        val url = GalleryData.BASE_URL + "get_detail.php"
        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                Log.d("apiresult", "detail: $response")
                try {
                    val obj = JSONObject(response)
                    if (obj.optBoolean("success")) {
                        showDetail(obj.getJSONObject("data"))
                    } else {
                        Toast.makeText(
                            this,
                            obj.optString("message", "Lukisan tidak ditemukan"),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } catch (e: Exception) {
                    Log.e("apiresult", "Parsing error: ${e.message}")
                    Toast.makeText(this, "Gagal membaca data lukisan", Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener {
                Log.e("apiresult", "Volley error: ${it.message}")
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["id_lukisan"] = idLukisan.toString()
                params["id_user"] = GalleryData.idUser.toString()
                return params
            }
        }
        q.add(stringRequest)
    }

    private fun showDetail(data: JSONObject) {
        binding.txtJudul.text = data.optString("judul")
        binding.txtUsername.text = "Oleh: " + data.optString("username")
        binding.txtKategori.text = "Genre: " + data.optString("kategori")
        binding.txtTanggal.text = "Diposting: " + data.optString("created_at")
        binding.txtLike.text = "Like: " + data.optInt("jumlah_like")
        binding.txtDeskripsi.text = data.optString("deskripsi")

        val gambar = data.optString("gambar")
        if (data.optString("jenis_gambar") == "Template") {
            val imgId = resources.getIdentifier(gambar, "drawable", packageName)
            binding.imgLukisan.setImageResource(if (imgId != 0) imgId else R.drawable.gallery)
        } else {
            Picasso.get()
                .load(gambar)
                .placeholder(R.drawable.gallery)
                .error(R.drawable.gallery)
                .fit()
                .centerCrop()
                .into(binding.imgLukisan)
        }
    }
}