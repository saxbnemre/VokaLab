package com.vokalab.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.vokalab.app.ui.navigation.VokaLabApp
import com.vokalab.app.ui.theme.VokaLabTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as VokaLabApplication).container
        setContent {
            VokaLabTheme {
                VokaLabApp(container = container)
            }
        }
    }
}
