package mx.edu.labs.ui;

import mx.edu.labs.model.Rol;

/** Sesión simulada (el prototipo no autentica: el SRS deja la autenticación real como requisito por validar). */
public record Sesion(Rol rol, String nombre) { }
