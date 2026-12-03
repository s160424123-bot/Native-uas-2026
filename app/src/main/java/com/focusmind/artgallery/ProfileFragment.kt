package com.focusmind.artgallery

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.focusmind.artgallery.databinding.FragmentProfileBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.json.JSONObject

private val ARG_ID_USER = "id_user"
private val ARG_USERNAME = "username"

class ProfileFragment : Fragment() {

    private var idUser: Int = 0
    private var username: String = "User"
    private var paintings: ArrayList<Painting> = arrayListOf()

    private lateinit var binding: FragmentProfileBinding
    private lateinit var paintingAdapter: PaintingAdapter


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            idUser = it.getInt(ARG_ID_USER)
            username = it.getString(ARG_USERNAME) ?: "User"
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        paintingAdapter = PaintingAdapter(paintings)

        with(binding) {
            txtNama.text = username
            txtArtLikes.text = "Total Likes: 0"
            recyler.layoutManager = GridLayoutManager(requireContext(), 2)
            recyler.setHasFixedSize(true)
            recyler.adapter = paintingAdapter
        }
    }

    override fun onResume() {
        super.onResume()
        getMyPaintings()
    }

    private fun getMyPaintings() {
        val queue = Volley.newRequestQueue(requireContext())
        val url = GalleryData.BASE_URL + "get_lukisan.php"

        val request = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> { response ->
                if (!isAdded) return@Listener
                Log.d("ProfileFragment", "response: $response")

                try {
                    val obj = JSONObject(response)

                    if (obj.optBoolean("success")) {
                        val data = obj.getJSONArray("data")
                        val type = object : TypeToken<ArrayList<Painting>>() {}.type
                        val allPaintings: ArrayList<Painting> =
                            Gson().fromJson(data.toString(), type)

                        // Hanya lukisan milik user yang login
                        paintings.clear()
                        paintings.addAll(allPaintings.filter { it.id_user == idUser })

                        binding.txtArtLikes.text =
                            "Total Likes: ${paintings.sumOf { it.jumlah_like }}"
                        paintingAdapter.notifyDataSetChanged()
                    } else {
                        Log.e("ProfileFragment", "Respons tidak sesuai: $response")
                        paintings.clear()
                        binding.txtArtLikes.text = "Total Likes: 0"
                        paintingAdapter.notifyDataSetChanged()
                    }
                } catch (e: Exception) {
                    Log.e("ProfileFragment", "Parsing error: ${e.message}")
                }
            },
            Response.ErrorListener {
                Log.e("ProfileFragment", "Volley error: ${it.message}")
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["id_user"] = idUser.toString()
                return params
            }
        }

        queue.add(request)
    }

    companion object {
        @JvmStatic
        fun newInstance(idUser: Int, username: String) =
            ProfileFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_ID_USER, idUser)
                    putString(ARG_USERNAME, username)
                }
            }
    }
}