package com.example.uminotas

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.uminotas.ui.theme.UMINOTASTheme

@Composable
fun HomeScreen(navController: NavController, viewModel: NotaViewModel = viewModel()) {
    val context = LocalContext.current
    val notas by viewModel.todasLasNotas.collectAsState(initial = emptyList())
    DisposableEffect(notas) { // 🔹 ahora se vuelve a ejecutar si notas cambia
        val gyro = ManejoGiroscopio(
            context,
            derecha = {
                if (notas.isNotEmpty()) {
                    navController.navigate("voice/${notas.first().titulo}")
                }
            },
            izquierda = { navController.navigate("pdf") }
        )
        gyro.registrar()

        onDispose { gyro.unregistrar() }
    }


    var noteCounter by remember { mutableStateOf(5) } // Empieza desde 5


    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F5FA))
    ) {val scrollState = rememberScrollState()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(top = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Text("NOTES", fontSize = 36.sp, color = Color(0xFF734F96))
            Spacer(modifier = Modifier.height(8.dp))

            notas.chunked(2).forEach { rowNotas ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    rowNotas.forEach { nota ->
                        NoteCard(nota.titulo, navController, nota, viewModel)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { navController.navigate("pdf") },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB497D6)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .padding(horizontal = 16.dp)
            ) {
                Text("TUS PDF", color = Color.White)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val nuevaNota = Nota(titulo = "NOTA ${notas.size + 1}", contenido = "", timestamp = System.currentTimeMillis())
                    viewModel.insertarNota(nuevaNota)
                    noteCounter++
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)), // Verde
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Text("Crear nueva nota", color = Color.White)
            }

        }
    }
}


@Composable
fun NoteCard(title: String, navController: NavController, nota: Nota, viewModel: NotaViewModel){
    Card(
        modifier = Modifier
            .size(140.dp)
            .clickable {
                navController.navigate("voice/${title}")
            },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(text = title, color = Color(0xFF734F96), fontSize = 18.sp)
            IconButton(
                onClick = { viewModel.eliminarNota(nota) },
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar nota",
                    tint = Color.Red
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewHomeScreen() {
    UMINOTASTheme {
        HomeScreen(navController = rememberNavController())
    }
}
