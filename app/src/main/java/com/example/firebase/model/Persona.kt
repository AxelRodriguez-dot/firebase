package com.example.firebase.model

/**
 * Modelo que se guarda en Realtime Database bajo el nodo "Persona/{uid}".
 * Firebase necesita un constructor vacío (por eso todos los campos tienen valor por defecto)
 * y propiedades "var" para poder llenar el objeto al leerlo.
 */
data class Persona(
    var uid: String = "",
    var nombre: String = "",
    var apellido: String = "",
    var correo: String = "",
    var password: String = ""
)
