package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.JsmdApp
import com.example.ui.JsmdViewModel
import com.example.ui.theme.JsmdTheme

class MainActivity : ComponentActivity() {
    private val viewModel: JsmdViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JsmdTheme {
                JsmdApp(viewModel = viewModel)
            }
        }
    }

    override fun onPause() {
        viewModel.soundEngine.onAppPause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        viewModel.soundEngine.onAppResume()
    }
}
