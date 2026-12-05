package com.example.pagoflex.model

import java.time.YearMonth

data class LecturaTarjeta(
    val numero: String? = null,
    val vencimiento: YearMonth? = null,
    val titular: String? = null
) {
    val tieneDatos: Boolean get() = numero != null || vencimiento != null || titular != null
}

private val patronNumeroTarjeta = Regex("\\d[\\d ]{10,24}\\d")
private val patronVencimientoTarjeta = Regex("(?<!\\d)(0[1-9]|1[0-2])\\s?[/\\-.]\\s?(?:20)?(\\d{2})(?!\\d)")
private val patronTitular = Regex("[A-ZÁÉÍÓÚÑ]+(?: [A-ZÁÉÍÓÚÑ.]+){1,4}")
private val palabrasDeLaTarjeta = setOf(
    "VISA", "MASTERCARD", "AMERICAN", "EXPRESS", "MAESTRO", "ELECTRON", "DEBIT", "DEBITO", "DÉBITO",
    "CREDIT", "CREDITO", "CRÉDITO", "VALID", "THRU", "FROM", "VALIDA", "VÁLIDA", "HASTA", "DESDE",
    "VENCE", "EXPIRA", "BANCO", "BANK", "CARD", "TARJETA", "GOLD", "PLATINUM", "BLACK", "CLASSIC",
    "SIGNATURE", "MEMBER", "SINCE", "CHIP", "CUENTA", "RUT", "PREPAGO", "PREPAID", "BUSINESS"
)

fun numeroEnTarjeta(texto: String): String? =
    patronNumeroTarjeta.findAll(texto)
        .map { coincidencia -> coincidencia.value.filter { it.isDigit() } }
        .firstOrNull { it.length in 13..19 && luhnValido(it) }

fun vencimientoEnTarjeta(texto: String): YearMonth? =
    patronVencimientoTarjeta.findAll(texto)
        .map { YearMonth.of(2000 + it.groupValues[2].toInt(), it.groupValues[1].toInt()) }
        .maxOrNull()

fun titularEnTarjeta(texto: String): String? =
    texto.lines()
        .map { it.trim().replace(Regex("\\s+"), " ") }
        .filter { linea ->
            linea.length in 5..30 &&
                patronTitular.matches(linea) &&
                linea.split(" ").none { it.trimEnd('.') in palabrasDeLaTarjeta }
        }
        .lastOrNull()

fun leerTarjeta(texto: String): LecturaTarjeta = LecturaTarjeta(
    numero = numeroEnTarjeta(texto),
    vencimiento = vencimientoEnTarjeta(texto),
    titular = titularEnTarjeta(texto)
)

fun mensajeLecturaTarjeta(lectura: LecturaTarjeta?): String {
    if (lectura == null) return "No pudimos leer la foto. Completa los datos a mano."
    if (!lectura.tieneDatos) return "No encontramos los datos de la tarjeta. Prueba con más luz o escríbelos a mano."
    val partes = listOfNotNull(
        lectura.numero?.let { "el número terminado en ${it.takeLast(4)}" },
        lectura.vencimiento?.let { "el vencimiento ${formatoVencimiento(it)}" },
        lectura.titular?.let { "el titular" }
    )
    val leido = if (partes.size == 1) partes.first() else partes.dropLast(1).joinToString(", ") + " y " + partes.last()
    return "Leímos $leido. Revisa los datos y escribe el código de seguridad."
}
