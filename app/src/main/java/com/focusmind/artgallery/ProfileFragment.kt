package com.focusmind.artgallery

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.focusmind.artgallery.databinding.FragmentProfileBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.json.JSONObject

class ProfileFragment : Fragment() {

    private lateinit var binding: FragmentProfileBinding

    private var idUser: Int = 0
    private var username: String = "User"
    private var paintings: ArrayList<Painting> = arrayListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        idUser = arguments?.getInt(ARG_ID_USER) ?: 0
        username = arguments?.getString(ARG_USERNAME) ?: "User"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentProfileBinding.inflate(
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

        binding.txtNama.text = username
        binding.recyler.layoutManager = GridLayoutManager(
            requireContext(),
            2
        )

        binding.recyler.setHasFixedSize(true)
        binding.txtArtLikes.text = "Total Likes: 0"
        binding.recyler.adapter = PaintingAdapter(arrayListOf())

        getMyPaintings()
    }

    private fun getMyPaintings() {

        val queue = Volley.newRequestQueue(requireContext())

        val url = GalleryData.BASE_URL + "get_lukisan.php"

        val request = object : StringRequest(
            Request.Method.POST,
            url,

            { response ->

                try {
                    val obj = JSONObject(response)

                    if (obj.getString("result") == "SUCCESS") {

                        val data = obj.getJSONArray("data")

                        val type = object :
                            TypeToken<ArrayList<Painting>>() {}.type

                        val allPaintings: ArrayList<Painting> =
                            Gson().fromJson(data.toString(), type)

                        paintings = ArrayList(
                            allPaintings.filter {
                                it.id_user == idUser
                            }
                        )

                        val totalLikes = paintings.sumOf {
                            it.jumlah_like
                        }

                        binding.txtArtLikes.text =
                            "Total Likes: $totalLikes"

                        binding.recyler.adapter =
                            PaintingAdapter(paintings)

                    } else {

                        paintings.clear()

                        binding.txtArtLikes.text = "Total Likes: 0"

                        binding.recyler.adapter =
                            PaintingAdapter(arrayListOf())
                    }

                } catch (e: Exception) {

                    Log.e(
                        "ProfileFragment",
                        "Parsing error: ${e.message}"
                    )
                }
            },

            { error ->

                Log.e(
                    "ProfileFragment",
                    "Volley error: ${error.message}"
                )
            }

        ) {}

        queue.add(request)
    }

    companion object {

        private const val ARG_ID_USER = "id_user"
        private const val ARG_USERNAME = "username"

        fun newInstance(
            idUser: Int,
            username: String
        ): ProfileFragment {

            val fragment = ProfileFragment()

            fragment.arguments = Bundle().apply {
                putInt(ARG_ID_USER, idUser)
                putString(ARG_USERNAME, username)
            }

            return fragment
        }
    }
}

