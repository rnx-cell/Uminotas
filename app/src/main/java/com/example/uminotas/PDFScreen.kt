package com.example.uminotas

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import java.io.File

@Composable
fun PDFScreen(navController: NavController) {
    val context = LocalContext.current
    val pdfFilesState = remember { mutableStateOf<List<File>>(emptyList()) }

    LaunchedEffect(Unit) {
        val pdfs = context.getExternalFilesDir(null)
            ?.listFiles()
            ?.filter { it.extension == "pdf" }
            ?: emptyList()
        pdfFilesState.value = pdfs
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F5FA))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Aquí estarán tus PDFs",
            fontSize = 24.sp,
            color = Color(0xFF734F96)
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (pdfFilesState.value.isEmpty()) {
            Text("No hay archivos PDF guardados.")
        } else {
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                items(pdfFilesState.value) { file ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable {
                                val uri: Uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    file
                                )
                                val openIntent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(uri, "application/pdf")
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }

                                try {
                                    context.startActivity(openIntent)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                    Toast.makeText(context, "No se encontró visor de PDF", Toast.LENGTH_SHORT).show()
                                }
                            }
                        ,
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Text(
                            text = file.name,
                            modifier = Modifier.padding(16.dp),
                            color = Color(0xFF734F96)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                navController.navigate("home") {
                    popUpTo("pdf") { inclusive = true }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF734F96))
        ) {
            Text("Volver a mis notas", color = Color.White)
        }
    }
}