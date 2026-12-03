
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
                    EcranProfil()
                }
            }
        }
    }
}

@Composable
fun EcranBienvenue() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Mon salon de livres",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { }
        ) {
            Text("Découvrir les livres")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            )
        ) {
            Text("Ma bibliothèque")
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
            EcranBienvenue()
        }
    }
}
