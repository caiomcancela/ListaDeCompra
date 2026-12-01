package br.com.listadecompra.data

import br.com.listadecompra.model.Produto


interface ProdutoDAO {
    fun listarTodos() : List<Produto>
    fun buscarporID(id: Long) : Produto?
    fun inserir(produto: Produto): Long
    fun atualizar(produto :Produto): Int
    fun excluir(id : Long): Int
}