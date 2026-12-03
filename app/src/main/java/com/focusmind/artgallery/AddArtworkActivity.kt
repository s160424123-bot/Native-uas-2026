package com.focusmind.artgallery

import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.focusmind.artgallery.databinding.ActivityAddArtworkBinding
import com.squareup.picasso.Picasso
import org.json.JSONObject

class AddArtworkActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddArtworkBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddArtworkBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.labelImageURL.visibility = View.GONE
        binding.txtURL.visibility = View.GONE

        binding.radioTemplate.setOnClickListener {
            with(binding) {
                labelChooseImage.visibility = View.VISIBLE
                spinnerImage.visibility = View.VISIBLE
                labelImageURL.visibility = View.GONE
                txtURL.visibility = View.GONE
            }
        }

        binding.radioExternal.setOnClickListener {
            with(binding) {
                labelChooseImage.visibility = View.GONE
                spinnerImage.visibility = View.GONE
                labelImageURL.visibility = View.VISIBLE
                txtURL.visibility = View.VISIBLE
            }
        }

        val items = arrayOf("gallery")
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            items)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerImage.adapter = adapter

        val imgId = this.resources.getIdentifier(items[0], "drawable", this.packageName)
        binding.imgPreview.setImageResource(imgId)

        binding.spinnerImage.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    val imgId = applicationContext.resources.getIdentifier(
                        items[position],
                        "drawable",
                        applicationContext.packageName
                    )
                    binding.imgPreview.setImageResource(imgId)
                }

                override fun onNothingSelected(parent: AdapterView<*>?) { }
            }

        binding.txtURL.doAfterTextChanged { text ->
            val url = text.toString().trim()
            if (url.startsWith("http://") || url.startsWith("https://")) {
                Picasso.get()
                    .load(url)
                    .placeholder(R.drawable.gallery)
                    .error(android.R.drawable.ic_menu_report_image)
                    .resize(1024, 1024)
                    .centerInside()
                    .onlyScaleDown()
                    .into(binding.imgPreview)
            }
        }

        binding.btnPost.setOnClickListener {
            val judul = binding.txtJudul.text.toString()
            val deskripsi = binding.txtDeskripsi.text.toString()

            // Gambar dari RadioButton
            var jenisGambar = ""
            var gambar = ""
            if (binding.radioTemplate.isChecked) {
                jenisGambar = "Template"
                gambar = items[binding.spinnerImage.selectedItemPosition]
            } else {
                jenisGambar = "External Image"
                gambar = binding.txtURL.text.toString()
            }

            var genre = ""
            if (binding.checkGenre1.isChecked) {
                genre = binding.checkGenre1.text.toString()
            }
            if (binding.checkGenre2.isChecked) {
                if (genre != "") genre += ", "
                genre += binding.checkGenre2.text.toString()
            }
            if (binding.checkGenre3.isChecked) {
                if (genre != "") genre += ", "
                genre += binding.checkGenre3.text.toString()
            }

            if (judul == "" || deskripsi == "" || gambar == "" || genre == "") {
                Toast.makeText(this, "Semua data wajib diisi, pilih minimal 1 genre", Toast.LENGTH_SHORT).show()
            } else {
                postLukisan(judul, deskripsi, jenisGambar, gambar, genre)
            }
        }
    }

    private fun postLukisan(judul: String, deskripsi: String, jenisGambar: String,
                            gambar: String, genre: String) {
        val q = Volley.newRequestQueue(this)
        val url = GalleryData.BASE_URL + "add_lukisan.php"
        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener {
                Log.d("cekparams", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "SUCCESS") {
                    Toast.makeText(this, "Lukisan berhasil di-post", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener {
                Log.d("cekparams", it.message.toString())
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["id_user"] = GalleryData.idUser.toString()
                params["judul"] = judul
                params["kategori"] = genre
                params["jenis_gambar"] = jenisGambar
                params["gambar"] = gambar
                params["deskripsi"] = deskripsi
                return params
            }
        }
        q.add(stringRequest)
    }
}