package DataClass

data class RegisterRequest(
    val email: String,
    val password: String,
    val username: String? = null // Ajoutez selon vos besoins
)
