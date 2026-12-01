package br.com.listadecompra.ui

import br.com.listadecompra.model.Produto

interface ProdutoListener {

    fun aoClicar(produto: Produto)
    fun aoMarcarComprado(produto: Produto, lido: Boolean)
    fun aoExcluir(produto: Produto)
}