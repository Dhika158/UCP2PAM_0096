package com.example.ucp2pam

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.ucp2pam.ui.navigation.AppNavGraph
import com.example.ucp2pam.ui.theme.Ucp2pamTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as TernakApp
        setContent {
            Ucp2pamTheme {
                AppNavGraph(app)
            }
        }
    }
}