package DataClass

import android.adservices.ondevicepersonalization.UserData

data class RegisterResponse(
    val success: Boolean,
    val message: String? = null,
    val error: String? = null, // ✅ AJOUTE CE CHAMP
    val token: String? = null,
    val user: UserData? = null
)
