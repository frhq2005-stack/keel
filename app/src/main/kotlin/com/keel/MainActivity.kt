package com.keel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.keel.design.theme.KeelTheme
import com.keel.ui.nav.KeelNav

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as KeelApp).container
        setContent {
            KeelTheme {
                KeelNav(container = container)
            }
        }
    }
}
