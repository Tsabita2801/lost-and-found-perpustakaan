package com.example.lost_and_found_perpustakaan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.lost_and_found_perpustakaan.ui.LostFoundApp
import com.example.lost_and_found_perpustakaan.ui.theme.Lost_and_found_perpustakaanTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Lost_and_found_perpustakaanTheme {
                LostFoundApp()
            }
        }
    }
}
