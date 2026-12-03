package com.focusmind.artgallery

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
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.focusmind.artgallery.databinding.FragmentHomeBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.json.JSONObject
import android.content.Intent

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private var paintings: ArrayList<Painting> = arrayListOf()
    private lateinit var paintingAdapter: PaintingAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?){
        super.onViewCreated(view, savedInstanceState)
        paintingAdapter = PaintingAdapter(paintings)
        binding.recPainting.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.recPainting.setHasFixedSize(true)
        binding.recPainting.adapter = paintingAdapter

        binding.floatingActionButton.setOnClickListener {
            val intent = Intent(requireContext(), AddArtworkActivity::class.java)
            startActivity(intent)
        }

        val sortOptions = arrayOf(
            "Popularity",
            "Update Date",
            "Author Name (A-Z)",
            "Painting Name (A-Z)"
        )
        val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, sortOptions)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinSortPainting.adapter = spinnerAdapter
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

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {
                }
            }
    }

    override fun onResume() {
        super.onResume()
        getPainting()
    }

    private fun getPainting() {

        val q = Volley.newRequestQueue(requireContext())

        val url = "http://10.0.2.2/artgallery/get_paintings.php"

        val stringRequest = StringRequest(
            Request.Method.POST,
            url,

            Response.Listener<String> { response ->

                Log.d("apiresult", response)

                try {
                    val obj = JSONObject(response)

                    if (obj.getString("result") == "SUCCESS") {
                        val data = obj.getJSONArray("data")
                        val sType = object : TypeToken<List<Painting>>() {}.type
                        paintings.clear()
                        paintings.addAll(
                            Gson().fromJson(data.toString(), sType)
                        )
                        sortPainting(
                            binding.spinSortPainting.selectedItemPosition
                        )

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
            Response.ErrorListener {
                Log.e(
                    "apiresult",
                    it.message.toString()
                )
            }
        )
        q.add(stringRequest)
    }

    private fun sortPainting(position: Int) {

        when (position) {

            0 -> {
                paintings.sortByDescending {
                    it.jumlah_like
                }
            }

            1 -> {
                paintings.sortByDescending {
                    it.created_at
                }
            }

            2 -> {
                paintings.sortBy {
                    it.username.lowercase()
                }
            }

            3 -> {
                paintings.sortBy {
                    it.judul.lowercase()
                }
            }
        }
        paintingAdapter.notifyDataSetChanged()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

