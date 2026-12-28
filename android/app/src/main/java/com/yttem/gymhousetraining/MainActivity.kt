package com.yttem.gymhousetraining

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GymHouseTrainingApp() }
    }
}

@Composable
private fun GymHouseTrainingApp() {
    MaterialTheme(colorScheme = lightColorScheme()) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.Start, verticalArrangement = Arrangement.Center) {
                Text("GYM HOUSE", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("Training", fontSize = 36.sp, fontWeight = FontWeight.Bold)
                Text("Tu entrenamiento, tu equipo, tu progreso.", Modifier.padding(top = 12.dp), style = MaterialTheme.typography.bodyLarge)
                Text("Estamos preparando tu espacio de entrenamiento.", Modifier.padding(top = 32.dp), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
