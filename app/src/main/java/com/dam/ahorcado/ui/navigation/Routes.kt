package com.dam.ahorcado.ui.navigation

object Routes {
    const val HOME = "inicio"
    const val GAME = "juego/{jugador}/{categoria}/{dificultad}"
    const val RESULT = "resultado/{jugador}/{puntuacion}"
    const val SETTINGS = "ajustes"

    fun game(jugador: String, categoria: String, dificultad: String): String {
        return "juego/$jugador/$categoria/$dificultad"
    }

    fun result(jugador: String, puntuacion: Int): String {
        return "resultado/$jugador/$puntuacion"
    }
}