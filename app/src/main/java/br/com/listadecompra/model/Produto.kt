package br.com.listadecompra.model

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale

data class Produto(
    val id : Int = 0,
    val nome : String,
    val quantidade: String,
    val unidade: String,
    val categoria: String,
    val comprado: Boolean = false,
    val precoUnitarioCentavos: Long = 0
) {
    val subtotalCentavos: BigDecimal
        get() {
            val quantidadeNumerica = quantidade.replace(',', '.').toBigDecimalOrNull() ?: return BigDecimal.ZERO
            return quantidadeNumerica.multiply(BigDecimal.valueOf(precoUnitarioCentavos))
                .setScale(0, RoundingMode.HALF_UP)
        }
}

fun formatarMoeda(centavos: Long): String =
    formatarMoeda(BigDecimal.valueOf(centavos))

fun formatarMoeda(centavos: BigDecimal): String =
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"))
        .format(centavos.movePointLeft(2))
