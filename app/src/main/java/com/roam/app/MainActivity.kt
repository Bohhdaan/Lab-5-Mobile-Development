package com.roam.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.roam.app.data.RoamData
import com.roam.app.navigation.RoamApp
import com.roam.app.theme.RoamTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        RoamData.init(applicationContext)
        setContent {
            RoamTheme {
                RoamApp()
            }
        }
    }
}
