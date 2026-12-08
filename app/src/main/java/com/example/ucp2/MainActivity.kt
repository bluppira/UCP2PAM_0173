package com.example.ucp2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.ucp2.ui.theme.UCP2Theme
import com.example.ucp2.uicontroller.TernakKUApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Android 17 (SDK 37) butuh izin untuk mengakses server di jaringan lokal
        if (android.os.Build.VERSION.SDK_INT >= 37) {
            requestPermissions(arrayOf("android.permission.ACCESS_LOCAL_NETWORK"), 1)
        }
        enableEdgeToEdge()
        setContent {
            UCP2Theme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    TernakKUApp()
                }
            }
        }
    }
}