package com.sample.characterexplorer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sample.characterexplorer.ui.CharacterExplorerApp
import com.sample.characterexplorer.ui.theme.CharacterExplorerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CharacterExplorerTheme {
                CharacterExplorerApp()
            }
        }
    }
}
