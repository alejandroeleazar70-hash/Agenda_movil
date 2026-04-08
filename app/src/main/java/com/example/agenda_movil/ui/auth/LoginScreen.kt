package com.example.agenda_movil.ui.auth

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.agenda_movil.ui.theme.*

@Composable
fun LoginScreen(
    onLoginExitoso: () -> Unit,
    authViewModel: AuthViewModel = viewModel()
) {
    val contexto = LocalContext.current
    val actividad = contexto as Activity
    val usuario by authViewModel.usuario.collectAsState()
    val error by authViewModel.error.collectAsState()
    val cargando by authViewModel.cargando.collectAsState()

    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var codigoSms by remember { mutableStateOf("") }
    var esRegistro by remember { mutableStateOf(false) }
    var usarTelefono by remember { mutableStateOf(false) }
    var esperandoCodigo by remember { mutableStateOf(false) }

    LaunchedEffect(usuario) {
        if (usuario != null) onLoginExitoso()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Negro),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = GrisMedio)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = when {
                        esperandoCodigo -> "Verificar código"
                        esRegistro -> "Crear cuenta"
                        else -> "Iniciar sesión"
                    },
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = RojoSangre
                )

                Text(
                    text = "Agenda Móvil",
                    fontSize = 14.sp,
                    color = TextoSecundario
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (!esperandoCodigo) {
                    if (esRegistro) {
                        OutlinedTextField(
                            value = nombre,
                            onValueChange = { nombre = it },
                            label = { Text("Nombre de usuario", color = TextoSecundario) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RojoSangre,
                                unfocusedBorderColor = AzulBlumbago,
                                focusedTextColor = TextoClaro,
                                unfocusedTextColor = TextoClaro
                            )
                        )
                    }

                    if (!usarTelefono) {
                        OutlinedTextField(
                            value = correo,
                            onValueChange = { correo = it },
                            label = { Text("Correo electrónico", color = TextoSecundario) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RojoSangre,
                                unfocusedBorderColor = AzulBlumbago,
                                focusedTextColor = TextoClaro,
                                unfocusedTextColor = TextoClaro
                            )
                        )
                        OutlinedTextField(
                            value = contrasena,
                            onValueChange = { contrasena = it },
                            label = { Text("Contraseña", color = TextoSecundario) },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RojoSangre,
                                unfocusedBorderColor = AzulBlumbago,
                                focusedTextColor = TextoClaro,
                                unfocusedTextColor = TextoClaro
                            )
                        )
                    } else {
                        OutlinedTextField(
                            value = telefono,
                            onValueChange = { telefono = it },
                            label = { Text("Teléfono (+52...)", color = TextoSecundario) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RojoSangre,
                                unfocusedBorderColor = AzulBlumbago,
                                focusedTextColor = TextoClaro,
                                unfocusedTextColor = TextoClaro
                            )
                        )
                    }
                } else {
                    Text(
                        text = "Ingresa el código enviado a $telefono",
                        color = TextoSecundario,
                        fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = codigoSms,
                        onValueChange = { codigoSms = it },
                        label = { Text("Código SMS", color = TextoSecundario) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RojoSangre,
                            unfocusedBorderColor = AzulBlumbago,
                            focusedTextColor = TextoClaro,
                            unfocusedTextColor = TextoClaro
                        )
                    )
                }

                error?.let {
                    Text(text = it, color = RojoError, fontSize = 12.sp)
                }

                Button(
                    onClick = {
                        when {
                            esperandoCodigo -> {
                                authViewModel.verificarCodigo(codigoSms)
                            }
                            usarTelefono -> {
                                authViewModel.enviarCodigoSms(telefono, nombre, actividad)
                                esperandoCodigo = true
                            }
                            esRegistro -> authViewModel.registrar(nombre, correo, contrasena)
                            else -> authViewModel.iniciarSesion(correo, contrasena)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !cargando,
                    colors = ButtonDefaults.buttonColors(containerColor = RojoSangre)
                ) {
                    if (cargando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = TextoClaro
                        )
                    } else {
                        Text(
                            text = when {
                                esperandoCodigo -> "Verificar código"
                                usarTelefono -> "Enviar código"
                                esRegistro -> "Registrarse"
                                else -> "Entrar"
                            },
                            color = TextoClaro
                        )
                    }
                }

                if (!esperandoCodigo) {
                    TextButton(onClick = { usarTelefono = !usarTelefono }) {
                        Text(
                            text = if (usarTelefono) "Usar correo electrónico"
                            else "Usar número de teléfono",
                            color = AzulBlumbago
                        )
                    }

                    if (!usarTelefono) {
                        TextButton(onClick = { esRegistro = !esRegistro }) {
                            Text(
                                text = if (esRegistro) " Si ya tienes cuenta inicia sesión"
                                else "¿Seguro que tienes cuenta? Regístrate",
                                color = AzulBlumbago
                            )
                        }
                    }
                } else {
                    TextButton(onClick = { esperandoCodigo = false }) {
                        Text("Cambiar número", color = AzulBlumbago)
                    }
                }
            }
        }
    }
}