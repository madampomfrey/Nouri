package de.irishaderer.nouri

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import de.irishaderer.nouri.ui.NouriApp
import de.irishaderer.nouri.ui.theme.NouriTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NouriTheme {
                NouriApp()
            }
        }
    }
}
