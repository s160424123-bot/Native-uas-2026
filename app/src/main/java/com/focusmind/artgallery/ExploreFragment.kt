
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
import com.focusmind.artgallery.databinding.FragmentExploreBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.json.JSONObject

class ExploreFragment : Fragment() {

    private var _binding: FragmentExploreBinding? = null
    private val binding get() = _binding!!

    private var paintings: ArrayList<Painting> = arrayListOf()
    private lateinit var paintingAdapter: PaintingAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentExploreBinding.inflate(
            inflater, container, false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        paintingAdapter = PaintingAdapter(paintings)

        binding.rvExplore.layoutManager =
            GridLayoutManager(requireContext(), 2)

        binding.rvExplore.setHasFixedSize(true)
        binding.rvExplore.adapter = paintingAdapter

        getPainting()

        binding.btnSearch.setOnClickListener {

            val keyword = binding.searchPainting.text.toString().trim()

            if (keyword.isNotEmpty()) {
                searchPainting(keyword)
            } else {
                getPainting()
            }
        }
    }

    private fun getPainting() {

        val q = Volley.newRequestQueue(requireContext())
        val url = GalleryData.BASE_URL + "get_lukisan.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,

            Response.Listener<String> { response ->

                Log.d("apiresult", response)

                if (_binding == null) return@Listener

                try {
                    val obj = JSONObject(response)

                    if (obj.optBoolean("success")) {

                        val data = obj.getJSONArray("data")
                        val sType = object : TypeToken<List<Painting>>() {}.type
                        paintings.clear()

                        paintings.addAll(
                            Gson().fromJson(data.toString(), sType)
                        )
                        paintingAdapter.notifyDataSetChanged()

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

                Log.d("searchresult", response)

                if (_binding == null) return@Listener

                try {
                    val obj = JSONObject(response)

                    if (obj.optBoolean("success")) {

                        val data = obj.getJSONArray("data")

                        val sType =
                            object : TypeToken<List<Painting>>() {}.type

                        paintings.clear()

                        paintings.addAll(
                            Gson().fromJson(data.toString(), sType)
                        )

                        paintingAdapter.notifyDataSetChanged()

                    } else {

                        paintings.clear()
                        paintingAdapter.notifyDataSetChanged()

                        Log.d("searchresult", "No paintings found")
                    }

                } catch (e: Exception) {
                    Log.e("searchresult", "Parsing error: ${e.message}")
                }
            },

            Response.ErrorListener {
                Log.e("searchresult", it.message.toString())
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(): ExploreFragment {
            return ExploreFragment()
        }
    }
}
