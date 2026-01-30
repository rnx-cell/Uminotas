package com.example.uminotas

//este es el archivo que si funciona, de "voicenotescreen.kt" que permite copiar texto al mantener presionado

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.uminotas.ui.theme.Purple80
import android.widget.Toast
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import android.graphics.pdf.PdfDocument
import java.io.File
import java.io.FileOutputStream
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue


@Composable
fun VoiceNoteScreen(noteTitle: String, navController: NavController) {
    var text by remember { mutableStateOf("") }
    val context = LocalContext.current
    val database = remember { AppDatabase.getInstance(context) }
    val notaDao = remember { database.notaDao() }

    // 1) Coleccionar el Flow de notas (reactivo)
    val notes by notaDao.getAllNotas().collectAsState(initial = emptyList())

    // 2) Cargar el contenido de la nota actual (suspend) cuando cambie el title
    LaunchedEffect(noteTitle) {
        notaDao.obtenerNotaPorTitulo(noteTitle)?.let { text = it.contenido }
    }

    // 3) Registrar el giroscopio: se reinicia si cambian notes o noteTitle
    DisposableEffect(notes, noteTitle) {
        val gyro = ManejoGiroscopio(
            context,
            derecha = {
                val currentIndex = notes.indexOfFirst { it.titulo == noteTitle }
                if (currentIndex != -1 && currentIndex < notes.size - 1) {
                    navController.navigate("voice/${notes[currentIndex + 1].titulo}")
                }
            },
            izquierda = {
                val currentIndex = notes.indexOfFirst { it.titulo == noteTitle }
                if (currentIndex > 0) {
                    navController.navigate("voice/${notes[currentIndex - 1].titulo}")
                } else {
                    navController.navigate("home")
                }
            }
        )
        gyro.registrar()
        onDispose { gyro.unregistrar() }
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText =
                result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.get(0)
            text = spokenText ?: ""
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startVoiceRecognition(context, speechLauncher)
        } else {
            text = "Permiso de micrófono denegado"
        }
    }

    fun requestPermissionAndStart() {
        val permissionCheck =
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
        if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
            startVoiceRecognition(context, speechLauncher)
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // UI
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF3E0))
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(noteTitle, fontSize = 28.sp, color = Color.DarkGray)

            Spacer(modifier = Modifier.height(24.dp))
            SelectionContainer {
                BasicTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .background(Color.White, shape = MaterialTheme.shapes.medium)
                        .padding(16.dp),
                    textStyle = LocalTextStyle.current.copy(fontSize = 16.sp),
                    singleLine = false
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = { requestPermissionAndStart() },
                colors = ButtonDefaults.buttonColors(containerColor = Purple80)
            ) {
                Text("🎙 Iniciar grabación")
            }
        }

        Button(
            onClick = {
                val archivo = exportarNotaAPDF(context, noteTitle, text)
                if (archivo != null) {
                    Toast.makeText(context, "PDF guardado: ${archivo.absolutePath}", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "Error al exportar PDF", Toast.LENGTH_SHORT).show()
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Purple80),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 80.dp)
        ) {
            Text("PDF")
        }


        val scope = rememberCoroutineScope()

        Button(
            onClick = {
                if (text.isNotBlank()) {
                    scope.launch {
                        val existente = notaDao.obtenerNotaPorTitulo(noteTitle)

                        if (existente != null) {
                            // Actualizar nota existente
                            val actualizada = existente.copy(
                                contenido = text,
                                timestamp = System.currentTimeMillis()
                            )
                            notaDao.actualizar(actualizada)
                        } else {
                            // Insertar nueva nota
                            val nueva = Nota(
                                titulo = noteTitle,
                                contenido = text,
                                timestamp = System.currentTimeMillis()
                            )
                            notaDao.insertar(nueva)
                        }

                        Toast
                            .makeText(context, "Nota guardada", Toast.LENGTH_SHORT)
                            .show()
                    }
                } else {
                    Toast
                        .makeText(context, "La nota está vacía", Toast.LENGTH_SHORT)
                        .show()
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Purple80),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Text("💾 Guardar")
        }

        Button(
            onClick = { navController.navigate("home") },
            colors = ButtonDefaults.buttonColors(containerColor = Purple80),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        ) {
            Text("Regresar")
        }
    }
}

private fun DisposableEffectScope.requestPermissionAndStart() {
    TODO("Not yet implemented")
}

fun startVoiceRecognition(
    context: Context,
    launcher: ActivityResultLauncher<Intent>
) {
    if (!SpeechRecognizer.isRecognitionAvailable(context)) {
        return
    }

    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-MX")
        putExtra(RecognizerIntent.EXTRA_PROMPT, "Habla ahora...")
    }

    launcher.launch(intent)
}

fun exportarNotaAPDF(context: Context, titulo: String, contenido: String): File? {
    val documento = PdfDocument()
    val paginaInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4
    val pagina = documento.startPage(paginaInfo)
    val canvas = pagina.canvas
    val paint = android.graphics.Paint()

    val margenX = 40
    var y = 60

    paint.textSize = 16f
    paint.isFakeBoldText = true
    canvas.drawText(titulo, margenX.toFloat(), y.toFloat(), paint)

    paint.textSize = 14f
    paint.isFakeBoldText = false
    y += 40

    val lineas = contenido.split("\n")
    for (linea in lineas) {
        canvas.drawText(linea, margenX.toFloat(), y.toFloat(), paint)
        y += 24
        if (y > 800) break // para evitar desbordamiento
    }

    documento.finishPage(pagina)

    val nombreArchivo = "$titulo.pdf"
    val archivo = File(context.getExternalFilesDir(null), nombreArchivo)

    try {
        documento.writeTo(FileOutputStream(archivo))
    } catch (e: Exception) {
        e.printStackTrace()
        return null
    } finally {
        documento.close()
    }

    return archivo
}