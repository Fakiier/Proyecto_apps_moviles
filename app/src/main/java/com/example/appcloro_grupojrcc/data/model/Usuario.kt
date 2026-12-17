package com.example.appcloro_grupojrcc.data.model

// Clase base: guarda los datos comunes de todos los usuarios.
// Es abstracta porque siempre se crea uno de los 4 roles de abajo.
abstract class Usuario(
    val correo: String,
    var clave: String,
    var nombre: String,
    val rol: Rol,
    val granjas: List<String>
) {
    // Cada rol la sobrescribe con lo que puede hacer en la app (polimorfismo)
    abstract fun descripcionPermisos(): String
}

class Operario(correo: String, clave: String, nombre: String, granjas: List<String>) :
    Usuario(correo, clave, nombre, Rol.OPERARIO, granjas) {
    override fun descripcionPermisos() = "Registra mediciones y acciones correctivas"
}

class Supervisor(correo: String, clave: String, nombre: String, granjas: List<String>) :
    Usuario(correo, clave, nombre, Rol.SUPERVISOR, granjas) {
    override fun descripcionPermisos() = "Registra mediciones y acciones, y cierra alertas"
}

class Jefatura(correo: String, clave: String, nombre: String, granjas: List<String>) :
    Usuario(correo, clave, nombre, Rol.JEFATURA, granjas) {
    override fun descripcionPermisos() = "Ve el panel con el resumen de todas las granjas"
}

class Administrador(correo: String, clave: String, nombre: String, granjas: List<String>) :
    Usuario(correo, clave, nombre, Rol.ADMINISTRADOR, granjas) {
    override fun descripcionPermisos() = "Crea, edita y elimina puntos de medición"
}
