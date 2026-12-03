
package com.focusmind.artgallery

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.focusmind.artgallery.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val idUser = intent.getIntExtra("id_user", 0)
        val username = intent.getStringExtra("username") ?: "User"

        GalleryData.idUser = idUser
        GalleryData.username = username
        GalleryData.fotoProfil =
            intent.getStringExtra("foto_profil") ?: ""

        val fragments: ArrayList<Fragment> = arrayListOf()

        fragments.add(HomeFragment())
        fragments.add(ExploreFragment())
        fragments.add(ProfileFragment.newInstance(idUser, username))

        binding.viewPager.adapter = ViewAdapter(this, fragments)

        binding.bottomNav.setOnItemSelectedListener { item ->

            when (item.itemId) {
                R.id.itemHome -> binding.viewPager.currentItem = 0
                R.id.itemExplore -> binding.viewPager.currentItem = 1
                R.id.itemProfile -> binding.viewPager.currentItem = 2
                else -> return@setOnItemSelectedListener false
            }

            true
        }

        binding.viewPager.registerOnPageChangeCallback(
            object : androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    binding.bottomNav.menu.getItem(position).isChecked = true
                }
            }
        )
    }
}

