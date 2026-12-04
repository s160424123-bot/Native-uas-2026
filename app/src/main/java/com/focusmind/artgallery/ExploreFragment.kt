package com.focusmind.artgallery

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.focusmind.artgallery.databinding.FragmentExploreBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.json.JSONObject

class ExploreFragment : Fragment() {

    private var paintings: ArrayList<Painting> = arrayListOf()

    private lateinit var binding: FragmentExploreBinding
    private lateinit var paintingAdapter: PaintingAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentExploreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        paintingAdapter = PaintingAdapter(paintings)

        with(binding) {
            rvExplore.layoutManager = GridLayoutManager(requireContext(), 2)
            rvExplore.setHasFixedSize(true)
            rvExplore.adapter = paintingAdapter

            btnSearch.setOnClickListener {
                val keyword = searchPainting.text.toString().trim()
                Log.d("searchresult", "Tombol search ditekan, keyword = '$keyword'")

                if (keyword.isNotEmpty()) {
                    searchPainting(keyword)
                } else {
                    getPainting()
                }
            }
        }

        getPainting()
    }

    private fun getPainting() {
        val q = Volley.newRequestQueue(requireContext())
        val url = GalleryData.BASE_URL + "get_lukisan.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> { response ->
                if (!isAdded) return@Listener
                Log.d("apiresult", response)

                try {
                    val obj = JSONObject(response)

                    if (obj.optBoolean("success")) {
                        showPaintings(obj)
                    } else {
                        paintings.clear()
                        paintingAdapter.notifyDataSetChanged()
                    }
                } catch (e: Exception) {
                    Log.e("apiresult", "Parsing error: ${e.message}")
                }
            },
            Response.ErrorListener {
                Log.e("apiresult", it.message.toString())
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["id_user"] = GalleryData.idUser.toString()
                return params
            }
        }

        q.add(stringRequest)
    }

    private fun searchPainting(keyword: String) {
        val q = Volley.newRequestQueue(requireContext())
        val url = GalleryData.BASE_URL + "search_lukisan.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> { response ->
                if (!isAdded) return@Listener
                Log.d("searchresult", response)

                try {
                    val obj = JSONObject(response)

                    if (obj.optBoolean("success")) {
                        showPaintings(obj)

                        if (paintings.isEmpty()) {
                            toast("Lukisan tidak ditemukan")
                        }
                    } else {
                        paintings.clear()
                        paintingAdapter.notifyDataSetChanged()

                        Log.e("searchresult", "Respons tidak sesuai: $response")
                        toast(obj.optString("message", "Lukisan tidak ditemukan"))
                    }
                } catch (e: Exception) {
                    Log.e("searchresult", "Parsing error: ${e.message}")
                    toast("Respons server tidak valid")
                }
            },
            Response.ErrorListener {
                Log.e("searchresult", it.message.toString())
                if (isAdded) toast("Gagal terhubung ke server")
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["keyword"] = keyword
                params["id_user"] = GalleryData.idUser.toString()
                return params
            }
        }

        q.add(stringRequest)
    }

    private fun showPaintings(obj: JSONObject) {
        val data = obj.getJSONArray("data")
        val sType = object : TypeToken<List<Painting>>() {}.type

        paintings.clear()
        paintings.addAll(Gson().fromJson(data.toString(), sType))
        paintingAdapter.notifyDataSetChanged()
    }

    private fun toast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }


    companion object {
        @JvmStatic
        fun newInstance() = ExploreFragment()
    }
}