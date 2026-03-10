package com.example.contactos.utils

object Validators {

    fun validateName(name: String): String? {
        return when {
            name.isBlank() -> "El nombre es obligatorio"
            name.trim().length < 3 -> "El nombre debe tener al menos 3 caracteres"
            name.trim().length > 25 -> "El nombre no debe exceder 25 caracteres"
            else -> null
        }
    }

    fun validatePhone(phone: String): String? {
        return when {
            phone.isBlank() -> "El teléfono es obligatorio"
            !phone.all { it.isDigit() } -> "El teléfono solo debe contener dígitos"
            phone.length !in 7..15 -> "El teléfono debe tener entre 7 y 15 dígitos"
            else -> null
        }
    }

    fun validateEmail(email: String): String? {
        if (email.isBlank()) return null

        if (email.length > 50) return "El correo no debe exceder 50 caracteres"

        val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        return if (!emailRegex.matches(email)) {
            "Correo no válido"
        } else {
            null
        }
    }
}