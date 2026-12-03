
package com.focusmind.artgallery

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.focusmind.artgallery.databinding.ActivityLoginBinding
import org.json.JSONObject

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener {

            val username = binding.txtName.text.toString().trim()
            val password = binding.txtPassword.text.toString()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(
                    this,
                    "Username dan password wajib diisi",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                login(username, password)
            }
        }
    }

    private fun login(username: String, password: String) {

        val queue = Volley.newRequestQueue(this)

        val url = "http://10.0.2.2/Project_Native_php/Project_Native/login.php"

        val request = object : StringRequest(
            Request.Method.POST,
            url,

            Response.Listener { response ->

                Log.d("apiresult", "Response: $response")

                try {
                    val obj = JSONObject(response)

                    if (obj.getBoolean("success")) {

                        val data = obj.getJSONObject("data")

                        val intent = Intent(
                            this@LoginActivity,
                            HomeActivity::class.java
                        )

                        intent.putExtra("id_user", data.getInt("id_user"))
                        intent.putExtra("username", data.getString("username"))
                        intent.putExtra(
                            "foto_profil",
                            data.optString("foto_profil", "")
                        )

                        startActivity(intent)
                        finish()

                    } else {
                        Toast.makeText(
                            this@LoginActivity,
                            obj.getString("message"),
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } catch (e: Exception) {

                    Log.e("apiresult", "JSON ERROR: ${e.message}")
                    Log.e("apiresult", "Isi respons: $response")

                    Toast.makeText(
                        this@LoginActivity,
                        "Respons server bermasalah. Cek Logcat.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            },

            Response.ErrorListener { error ->

                Log.e("apiresult", "Volley error: $error")

                Toast.makeText(
                    this@LoginActivity,
                    "Koneksi gagal: $error",
                    Toast.LENGTH_LONG
                ).show()
            }

        ) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "username" to username,
                    "password" to password
                )
            }
        }

        request.retryPolicy = com.android.volley.DefaultRetryPolicy(
            10000,
            0,
            1f
        )

        queue.add(request)
    }
}

