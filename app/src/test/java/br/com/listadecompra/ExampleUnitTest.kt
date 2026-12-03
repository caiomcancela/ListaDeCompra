package br.com.listadecompra

import br.com.listadecompra.model.Produto
import org.junit.Test

import org.junit.Assert.*

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun subtotalConsideraQuantidadeDecimalEPrecoEmCentavos() {
        val produto = Produto(
            nome = "Queijo",
            quantidade = "1,5",
            unidade = "kg",
            categoria = "Frios e Laticínios",
            precoUnitarioCentavos = 1299
        )
        assertEquals(1949L, produto.subtotalCentavos)
        assertEquals(0L, produto.copy(precoUnitarioCentavos = 0).subtotalCentavos)
    }

    @Test
    fun somaOsSubtotaisDosProdutos() {
        val produtos = listOf(
            Produto(nome = "Arroz", quantidade = "2", unidade = "kg", categoria = "Mercearia", precoUnitarioCentavos = 550),
            Produto(nome = "Leite", quantidade = "3", unidade = "L", categoria = "Bebidas", precoUnitarioCentavos = 499)
        )
        assertEquals(2597L, produtos.sumOf { it.subtotalCentavos })
    }
}
