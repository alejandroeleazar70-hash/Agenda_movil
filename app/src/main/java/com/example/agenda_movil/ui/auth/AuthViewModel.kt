package com.example.agenda_movil.ui.auth

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agenda_movil.data.model.Usuario
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _usuario = MutableStateFlow<FirebaseUser?>(auth.currentUser)
    val usuario: StateFlow<FirebaseUser?> = _usuario

    private val _usuarioPerfil = MutableStateFlow<Usuario?>(null)
    val usuarioPerfil: StateFlow<Usuario?> = _usuarioPerfil

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando

    private var verificacionId: String? = null
    private var nombreTemporal: String = ""

    init {
        auth.currentUser?.let { cargarPerfil(it.uid) }
    }

    private fun cargarPerfil(uid: String) {
        viewModelScope.launch {
            try {
                val doc = db.collection("usuarios").document(uid).get().await()
                if (doc.exists()) {
                    _usuarioPerfil.value = doc.toObject(Usuario::class.java)
                }
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun registrar(nombre: String, correo: String, contrasena: String) {
        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            try {
                auth.createUserWithEmailAndPassword(correo, contrasena).await()
                val uid = auth.currentUser?.uid ?: return@launch
                val perfil = Usuario(
                    uid = uid,
                    nombre = nombre,
                    correo = correo
                )
                db.collection("usuarios").document(uid).set(perfil).await()
                _usuarioPerfil.value = perfil
                _usuario.value = auth.currentUser
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _cargando.value = false
            }
        }
    }

    fun iniciarSesion(correo: String, contrasena: String) {
        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            try {
                auth.signInWithEmailAndPassword(correo, contrasena).await()
                val uid = auth.currentUser?.uid ?: return@launch
                val doc = db.collection("usuarios").document(uid).get().await()
                if (doc.exists()) {
                    _usuarioPerfil.value = doc.toObject(Usuario::class.java)
                } else {
                    val perfil = Usuario(uid = uid, nombre = "", correo = correo)
                    db.collection("usuarios").document(uid).set(perfil).await()
                    _usuarioPerfil.value = perfil
                }
                _usuario.value = auth.currentUser
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _cargando.value = false
            }
        }
    }

    fun enviarCodigoSms(telefono: String, nombre: String, actividad: Activity) {
        _cargando.value = true
        _error.value = null
        nombreTemporal = nombre

        val opciones = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(telefono)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(actividad)
            .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credencial: PhoneAuthCredential) {
                    iniciarSesionConCredencial(credencial, telefono)
                }
                override fun onVerificationFailed(e: FirebaseException) {
                    _error.value = e.message
                    _cargando.value = false
                }
                override fun onCodeSent(
                    id: String,
                    token: PhoneAuthProvider.ForceResendingToken
                ) {
                    verificacionId = id
                    _cargando.value = false
                }
            })
            .build()

        PhoneAuthProvider.verifyPhoneNumber(opciones)
    }

    fun verificarCodigo(codigo: String) {
        val id = verificacionId ?: return
        val credencial = PhoneAuthProvider.getCredential(id, codigo)
        iniciarSesionConCredencial(credencial, "")
    }

    private fun iniciarSesionConCredencial(
        credencial: PhoneAuthCredential,
        telefono: String
    ) {
        viewModelScope.launch {
            _cargando.value = true
            try {
                auth.signInWithCredential(credencial).await()
                val uid = auth.currentUser?.uid ?: return@launch
                val doc = db.collection("usuarios").document(uid).get().await()
                if (!doc.exists()) {
                    val perfil = Usuario(
                        uid = uid,
                        nombre = nombreTemporal,
                        telefono = telefono
                    )
                    db.collection("usuarios").document(uid).set(perfil).await()
                    _usuarioPerfil.value = perfil
                } else {
                    _usuarioPerfil.value = doc.toObject(Usuario::class.java)
                }
                _usuario.value = auth.currentUser
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _cargando.value = false
            }
        }
    }

    fun cerrarSesion() {
        auth.signOut()
        _usuario.value = null
        _usuarioPerfil.value = null
    }

    fun actualizarNombre(nuevoNombre: String) {
        viewModelScope.launch {
            try {
                val uid = auth.currentUser?.uid ?: return@launch
                db.collection("usuarios").document(uid)
                    .update("nombre", nuevoNombre).await()
                _usuarioPerfil.value = _usuarioPerfil.value?.copy(nombre = nuevoNombre)
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }
}