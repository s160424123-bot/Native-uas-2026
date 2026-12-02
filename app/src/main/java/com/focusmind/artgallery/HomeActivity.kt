
package com.focusmind.artgallery

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.focusmind.artgallery.databinding.ActivityHomeBinding

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//
//        binding = ActivityHomeBinding.inflate(layoutInflater)
//        setContentView(binding.root)
//
//        val username = intent.getStringExtra("username") ?: "User"
//
//        if (savedInstanceState == null) {
//            supportFragmentManager.beginTransaction()
//                .replace(R.id.fragmentLayout, HomeFragment())
//                .commit()
//        }
//
//        binding.bottomNav.setOnItemSelectedListener { item ->
//
//            val fragment = when (item.itemId) {
//                R.id.itemHome -> HomeFragment()
//                R.id.itemExplore -> ExploreFragment()
//                R.id.itemProfile -> ProfileFragment.newInstance(username)
//                else -> null
//            }
//
//            if (fragment != null) {
//                supportFragmentManager.beginTransaction()
//                    .replace(R.id.fragmentLayout, fragment)
//                    .commit()
//                true
//            } else {
//                false
//            }
//        }
//    }
}
