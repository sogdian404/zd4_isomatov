package com.bignerdranch.android.zd4_isomatov

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        var currentFragment = supportFragmentManager.findFragmentById(R.id.fragment_container)
        if (currentFragment == null)
        {
            val fragment = CrimeFragment(Crime(title = "", suspect = "",  solved = false))
            supportFragmentManager
                .beginTransaction()
                .add(R.id.fragment_container, fragment).commit()
        }
    }
}