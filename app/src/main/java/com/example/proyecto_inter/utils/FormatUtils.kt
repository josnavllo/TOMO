package com.example.proyecto_inter.utils

fun Float.formatRating(): String {
    return if (this % 1f == 0f) this.toInt().toString() else "%.1f".format(this)
}

fun Double.formatRating(): String {
    return if (this % 1.0 == 0.0) this.toInt().toString() else "%.1f".format(this)
}

/**
 * Convierte un timestamp (milisegundos) en una cadena de tiempo relativo legible:
 * - Hoy: "hace X min" / "hace X h" / "Hoy a las HH:mm"
 * - Ayer: "Ayer a las HH:mm"
 * - Esta semana: "El lunes", "El martes"...
 * - Más de 7 días: "dd/MM/yyyy"
 */
fun formatTimeAgo(timestamp: Long): String {
    if (timestamp <= 0L) return "Recientemente"
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    val minutes = diff / 60_000
    val hours   = diff / 3_600_000

    return when {
        diff < 60_000L -> "Ahora mismo"
        diff < 3_600_000L -> "hace ${minutes} min"
        diff < 7_200_000L -> "hace 1 hora"
        diff < 86_400_000L -> "hace ${hours} h"
        else -> {
            val cal = java.util.Calendar.getInstance()
            val todayYear = cal.get(java.util.Calendar.YEAR)
            cal.timeInMillis = timestamp
            val itemYear = cal.get(java.util.Calendar.YEAR)
            val hhmm = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date(timestamp))
            // Ayer: con hora
            val nowCal = java.util.Calendar.getInstance()
            val todayDate = nowCal.get(java.util.Calendar.DAY_OF_YEAR)
            val itemDate  = cal.get(java.util.Calendar.DAY_OF_YEAR)
            when {
                todayYear == itemYear && todayDate - itemDate == 1 -> "Ayer a las $hhmm"
                // Mismo año: "12 may"
                todayYear == itemYear -> java.text.SimpleDateFormat("d MMM", java.util.Locale("es", "ES")).format(java.util.Date(timestamp))
                // Año distinto: "12 may 2022"
                else -> java.text.SimpleDateFormat("d MMM yyyy", java.util.Locale("es", "ES")).format(java.util.Date(timestamp))
            }
        }
    }
}
