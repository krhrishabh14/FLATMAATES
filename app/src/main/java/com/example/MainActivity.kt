package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.flatmates.ui.MainAppContainer
import com.example.flatmates.ui.viewmodel.FlatViewModel
import com.example.ui.theme.FlatmaatesTheme

class MainActivity : ComponentActivity() {

    private val flatViewModel: FlatViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FlatmaatesTheme {
                MainAppContainer(viewModel = flatViewModel)
            }
        }
    }
}
