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
            val pw = binding.txtPassword.text.toString()

            if (username.isEmpty() || pw.isEmpty()) {
                Toast.makeText(this, "Username dan password wajib diisi", Toast.LENGTH_SHORT).show()
            } else {
                login(username, pw)
            }
        }
    }

    private fun login(username: String, password: String) {
        val q = Volley.newRequestQueue(this)
        val url = "http://10.0.2.2/Project_Native/login.php"

        val stringReq = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener {
                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getBoolean("success")) {
                    val data = obj.getJSONObject("data")
                    val intent = Intent(this@LoginActivity, HomeActivity::class.java)
                    intent.putExtra("id_user", data.getInt("id_user"))
                    intent.putExtra("username", data.getString("username"))
                    intent.putExtra("foto_profil", data.optString("foto_profil", ""))
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this@LoginActivity, obj.getString("message"), Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener {
                Log.e("apiresult", "error: $it | status: ${it.networkResponse?.statusCode}")
                Toast.makeText(this@LoginActivity, "Error: $it", Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["username"] = username
                params["password"] = password
                return params
            }
        }
        stringReq.retryPolicy = com.android.volley.DefaultRetryPolicy(
            10000, // timeout 10 detik
            0,     // tanpa retry
            1f
        )
        q.add(stringReq)
    }
}