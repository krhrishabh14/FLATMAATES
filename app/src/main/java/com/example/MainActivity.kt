package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.flatmates.ui.MainAppContainer
import com.example.flatmates.ui.viewmodel.FlatViewModel
import com.example.ui.theme.FlatMatesTheme

class MainActivity : ComponentActivity() {

    private val flatViewModel: FlatViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isDarkState by flatViewModel.isDarkTheme.collectAsState()
            val systemDark = isSystemInDarkTheme()
            val useDark = isDarkState ?: systemDark

            FlatMatesTheme(darkTheme = useDark) {
                MainAppContainer(viewModel = flatViewModel)
            }
        }
    }
}
