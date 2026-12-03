
package com.focusmind.artgallery

import android.R
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.focusmind.artgallery.databinding.FragmentHomeBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.json.JSONObject

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private var paintings: ArrayList<Painting> = arrayListOf()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentHomeBinding.inflate(
            inflater,
            container,
            false
        )

        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        binding.recPainting.layoutManager =
            GridLayoutManager(requireContext(), 2)

        binding.recPainting.setHasFixedSize(true)

        getPainting()
        val sortOptions = arrayOf(
            "Popularity",
            "Update Date",
            "Author Name (A-Z)",
            "Painting Name (A-Z)"
        )

        val adapter = ArrayAdapter(
            requireContext(),
            R.layout.simple_spinner_item,
            sortOptions
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        binding.spinSortPainting.adapter = adapter
        binding.spinSortPainting.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    sortPainting(position)
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                }
            }
    }

    private fun sortPainting(position: Int) {

        when (position) {

            0 -> {
                // Popularity: most likes first
                paintings.sortByDescending {
                    it.jumlah_like
                }
            }

            1 -> {
                // Update Date: newest first
                paintings.sortByDescending {
                    it.created_at
                }
            }

            2 -> {
                // Author Name: A-Z
                paintings.sortBy {
                    it.username.lowercase()
                }
            }

            3 -> {
                // Painting Name: A-Z
                paintings.sortBy {
                    it.judul.lowercase()
                }
            }
        }

        PaintingAdapter.notifyDataSetChanged()
    }

    private fun getPainting() {

        val queue = Volley.newRequestQueue(requireContext())

        val url = GalleryData.BASE_URL + "get_lukisan.php"

        val request = StringRequest(
            Request.Method.POST,
            url,

            { response ->

                Log.d("apiresult", "Response lukisan: $response")

                try {
                    val obj = JSONObject(response)

                    if (obj.getString("result") == "SUCCESS") {

                        val data = obj.getJSONArray("data")

                        val type = object :
                            TypeToken<ArrayList<Painting>>() {}.type

                        paintings = Gson().fromJson(
                            data.toString(),
                            type
                        )

                        binding.recPainting.adapter =
                            PaintingAdapter(paintings)

                    } else {
                        Log.e("apiresult", "Gagal mengambil lukisan")
                    }

                } catch (e: Exception) {
                    Log.e(
                        "apiresult",
                        "Parsing error: ${e.message}"
                    )
                }
            },

            { error ->
                Log.e(
                    "apiresult",
                    "Volley error: ${error.message}"
                )
            }
        )

        queue.add(request)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

