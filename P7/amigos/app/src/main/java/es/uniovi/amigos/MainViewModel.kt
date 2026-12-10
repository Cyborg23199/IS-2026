package es.uniovi.amigos

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val locationFlow = application.createLocationFlow()

    private val _amigosList = MutableLiveData<List<Amigo>>()
    val amigosList: LiveData<List<Amigo>> = _amigosList

    private var userName: String? = null
    var userId: Int? = null

    init {
        Log.d("MainViewModel", "MainViewModel created")
    }

    fun setUserName(name: String) {
        userName = name
        Log.d("MainViewModel", "Nombre de usuario establecido: $userName")

        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.getAmigoByName(name)
                if (!response.isSuccessful) {
                    Log.e("MainViewModel", "Error al buscar amigo '$name': ${response.code()}")
                    return@launch
                }
                val amigo = response.body()
                if (amigo == null) {
                    Log.e("MainViewModel", "Amigo '$name' no encontrado")
                    return@launch
                }
                userId = amigo.id

                val token = FirebaseMessaging.getInstance().token.await()
                Log.d("MainViewModel", "Usuario: $userName, Id: $userId, Token: $token")

                userId?.let { idNoNulo ->
                    val tokenResponse = RetrofitClient.api.updateAmigoDeviceToken(
                        idNoNulo,
                        DeviceTokenPayload(token)
                    )
                    if (tokenResponse.isSuccessful) {
                        Log.d("MainViewModel", "Token actualizado en backend")
                    } else {
                        Log.e("MainViewModel", "Error PUT token: ${tokenResponse.code()}")
                    }
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Excepción en setUserName / FCM token", e)
            }
        }
    }

    fun startLocationUpdates() {
        viewModelScope.launch {
            locationFlow.collect { result ->
                if (result is LocationResult.NewLocation) {
                    val location = result.location
                    Log.d("GPS", "Nueva ubicación: ${location.latitude}, ${location.longitude}")

                    userId?.let { idNoNulo ->
                        try {
                            val payload = LocationPayload(location.latitude, location.longitude)
                            val response = RetrofitClient.api.updateAmigoPosition(idNoNulo, payload)
                            if (response.isSuccessful) {
                                Log.d("GPS", "Posición actualizada en backend para id=$idNoNulo")
                            } else {
                                Log.e("GPS", "Error PUT posición: ${response.code()}")
                            }
                        } catch (e: Exception) {
                            Log.e("GPS", "Excepción al actualizar posición", e)
                        }
                    }
                } else if (result is LocationResult.ProviderDisabled) {
                    Log.w("GPS", "El proveedor de GPS está desactivado.")
                } else if (result is LocationResult.PermissionDenied) {
                    Log.e("GPS", "Permiso de ubicación denegado.")
                }
            }
        }
    }

    fun getAmigosList() {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.getAmigos()
                if (!response.isSuccessful) {
                    Log.e("MainViewModel", "Error HTTP: ${response.code()}")
                    return@launch
                }
                val body = response.body()
                if (body == null) {
                    Log.e("MainViewModel", "Lista de amigos es nula")
                    return@launch
                }
                _amigosList.value = body
                Log.d("MainViewModel", "Amigos: ${_amigosList.value}")
            } catch (e: Exception) {
                Log.e("MainViewModel", "Excepción al obtener amigos", e)
            }
        }
    }
}