package com.gramawaste.tracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.gramawaste.tracker.navigation.GramaNavGraph
import com.gramawaste.tracker.ui.theme.GramaWasteTrackeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GramaWasteTrackeTheme {
                GramaNavGraph()
            }
        }
    }
}
