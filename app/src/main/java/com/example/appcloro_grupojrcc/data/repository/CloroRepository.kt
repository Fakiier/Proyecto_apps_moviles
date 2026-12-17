package com.example.appcloro_grupojrcc.data.repository

import com.example.appcloro_grupojrcc.data.model.Administrador
import com.example.appcloro_grupojrcc.data.model.Jefatura
import com.example.appcloro_grupojrcc.data.model.Operario
import com.example.appcloro_grupojrcc.data.model.PuntoMedicion
import com.example.appcloro_grupojrcc.data.model.Supervisor
import com.example.appcloro_grupojrcc.data.model.Usuario

class CloroRepository{
    fun obtenerPuntos(): List<PuntoMedicion> = listOf(
        PuntoMedicion(1, "GN-01", "Granja Norte", "Galpón 1", "Bebedero", 3.80, "22-10-2026 09:00"),
        PuntoMedicion(2, "GN-02", "Granja Norte", "Galpón 2", "Bebedero", 2.60, "22-10-2026 09:00"),
        PuntoMedicion(3, "GN-03", "Granja Norte", "Tanque principal", "Tanque", 4.20, "22-10-2026 09:00"),
        PuntoMedicion(4, "GN-04", "Granja Norte", "Línea de distribución", "Línea", 3.10, "22-10-2026 09:00"),
        PuntoMedicion(5, "GS-01", "Granja Sur", "Galpón 1", "Bebedero", 1.70, "22-10-2026 09:05"),
        PuntoMedicion(6, "GS-02", "Granja Sur", "Galpón 2", "Bebedero", 4.50, "22-10-2026 09:05"),
        PuntoMedicion(7, "GS-03", "Granja Sur", "Tanque principal", "Tanque", 5.60, "22-10-2026 09:05"),
        PuntoMedicion(8, "GS-04", "Granja Sur", "Línea de distribución", "Línea", 3.90, "22-10-2026 09:05"),
        PuntoMedicion(9, "GC-01", "Granja Centro", "Galpón 1", "Bebedero", 6.40, "22-10-2026 09:10"),
        PuntoMedicion(10, "GC-02", "Granja Centro", "Galpón 2", "Bebedero", 3.30, "22-10-2026 09:10"),
        PuntoMedicion(11, "GC-03", "Granja Centro", "Tanque principal", "Tanque", 4.80, "22-10-2026 09:10"),
        PuntoMedicion(12, "GC-04", "Granja Centro", "Línea de distribución", "Línea", 2.90, "22-10-2026 09:10")
    )

    private val usuarios = mutableListOf<Usuario>(
        Operario("operario1@cloro.cl", "1234", "Carlos Rojas", listOf("Granja Norte")),
        Operario("operario2@cloro.cl", "1234", "Ana Pérez", listOf("Granja Sur", "Granja Centro")),
        Supervisor("supervisor1@cloro.cl", "1234", "Luis Soto", listOf("Granja Norte", "Granja Sur")),
        Supervisor("supervisor2@cloro.cl", "1234", "María Díaz", listOf("Granja Centro")),
        Jefatura("jefatura@cloro.cl", "1234", "Pedro Vega", listOf("Granja Norte", "Granja Sur", "Granja Centro")),
        Administrador("admin@cloro.cl", "1234", "Sofía Muñoz", listOf("Granja Norte", "Granja Sur", "Granja Centro"))
    )

    fun validarUsuario(correo: String, clave: String) =
        usuarios.find { it.correo == correo.trim() && it.clave == clave }

    fun existeCorreo(correo: String) = usuarios.any { it.correo == correo.trim() }

    // Agrega un usuario nuevo. Devuelve false si el correo ya estaba registrado.
    fun registrarUsuario(usuario: Usuario): Boolean {
        if (existeCorreo(usuario.correo)) return false
        usuarios.add(usuario)
        return true
    }

    // Cambia la contraseña del usuario con ese correo. Devuelve false si no existe.
    fun cambiarClave(correo: String, nueva: String): Boolean {
        val u = usuarios.find { it.correo == correo.trim() } ?: return false
        u.clave = nueva
        return true
    }

}