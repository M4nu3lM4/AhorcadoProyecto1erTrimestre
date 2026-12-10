package com.dam.ahorcado.data.model

enum class Difficulty(val intentos: Int) {
    //Aqui dentro del enumerado como parametro declaramos un numero de intentos
    FACIL(8),
    NORMAL(6),
    DIFICIL(4)
}
