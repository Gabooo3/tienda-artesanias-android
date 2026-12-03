package cl.tiendaartesanias.app.feature.auth

object Validaciones {

    private val regexEmail = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    fun emailValido(email: String): Boolean = regexEmail.matches(email.trim())

    fun errorLogin(email: String, password: String): String? = when {
        !emailValido(email) -> "Ingresa un email válido"
        password.isBlank() -> "Ingresa tu contraseña"
        else -> null
    }

    fun errorRegistro(nombre: String, email: String, password: String): String? = when {
        nombre.isBlank() -> "Ingresa tu nombre"
        !emailValido(email) -> "Ingresa un email válido"
        password.length < 8 -> "La contraseña debe tener al menos 8 caracteres"
        else -> null
    }
}
