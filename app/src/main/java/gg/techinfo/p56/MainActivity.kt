
package gg.techinfo.p56

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import gg.techinfo.p56.ui.EcranAccueil
import gg.techinfo.p56.ui.EcranBiblioUtilisateur
import gg.techinfo.p56.ui.EcranProfil
import gg.techinfo.p56.ui.theme.ProjetVideTheme
import gg.techinfo.p56.navigation.Navigation

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ProjetVideTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Navigation()
                }
            }
        }
    }
}

 @Preview(showBackground = true)
@Composable
fun EcranBienvenuePreview() {
    ProjetVideTheme {
        Surface(
            color = MaterialTheme.colorScheme.background
        ) {
            Navigation()
        }
    }
}
