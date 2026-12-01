package br.com.listadecompra.model

data class Produto(
    val id : Int = 0,
    val nome : String,
    val quantidade: String,
    val unidade: String,
    val categoria: String,
    val comprado: Boolean = false
)
