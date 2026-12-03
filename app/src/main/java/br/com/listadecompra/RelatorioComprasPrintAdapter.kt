package br.com.listadecompra

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.text.TextPaint
import android.text.TextUtils
import br.com.listadecompra.model.Produto
import br.com.listadecompra.model.formatarMoeda
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RelatorioComprasPrintAdapter(
    private val context: Context,
    private val produtos: List<Produto>,
    private val pesquisa: String
) : PrintDocumentAdapter() {
    private var atributos: PrintAttributes? = null
    private val data = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("pt-BR")).format(Date())
    private val tinta = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        textSize = 11f
    }
    private val margem = 36f
    private val inicioLinhas = 158f
    private val alturaLinha = 40f

    override fun onLayout(
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes,
        cancellationSignal: CancellationSignal,
        callback: LayoutResultCallback,
        extras: android.os.Bundle?
    ) {
        if (cancellationSignal.isCanceled) {
            callback.onLayoutCancelled()
            return
        }
        atributos = newAttributes
        val paginas = quantidadePaginas(alturaPagina(newAttributes))
        callback.onLayoutFinished(
            PrintDocumentInfo.Builder("lista_de_compras.pdf")
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .setPageCount(paginas)
                .build(),
            oldAttributes != newAttributes
        )
    }

    override fun onWrite(
        pages: Array<out PageRange>,
        destination: ParcelFileDescriptor,
        cancellationSignal: CancellationSignal,
        callback: WriteResultCallback
    ) {
        val configuracao = atributos ?: run {
            callback.onWriteFailed(null)
            return
        }
        val largura = larguraPagina(configuracao)
        val altura = alturaPagina(configuracao)
        val capacidade = capacidadePagina(altura)
        val totalPaginas = quantidadePaginas(altura)
        val documento = PdfDocument()
        val paginasEscritas = mutableListOf<PageRange>()

        try {
            for (indice in 0 until totalPaginas) {
                if (cancellationSignal.isCanceled) {
                    callback.onWriteCancelled()
                    return
                }
                if (pages.none { indice >= it.start && indice <= it.end }) continue

                val pagina = documento.startPage(
                    PdfDocument.PageInfo.Builder(largura, altura, indice + 1).create()
                )
                desenharPagina(pagina.canvas, indice, totalPaginas, largura, altura, capacidade)
                documento.finishPage(pagina)
                paginasEscritas.add(PageRange(indice, indice))
            }
            if (cancellationSignal.isCanceled) {
                callback.onWriteCancelled()
                return
            }
            FileOutputStream(destination.fileDescriptor).use { documento.writeTo(it) }
            callback.onWriteFinished(paginasEscritas.toTypedArray())
        } catch (e: IOException) {
            callback.onWriteFailed(e.message)
        } finally {
            documento.close()
        }
    }

    private fun desenharPagina(
        canvas: Canvas,
        indice: Int,
        totalPaginas: Int,
        largura: Int,
        altura: Int,
        capacidade: Int
    ) {
        val larguraUtil = largura - 2 * margem
        val colunas = floatArrayOf(
            margem,
            margem + larguraUtil * 0.34f,
            margem + larguraUtil * 0.53f,
            margem + larguraUtil * 0.80f,
            largura - margem
        )

        tinta.typeface = Typeface.DEFAULT_BOLD
        tinta.textSize = 17f
        escrever(canvas, context.getString(R.string.titulo_relatorio), margem, 62f, larguraUtil)
        tinta.typeface = Typeface.DEFAULT
        tinta.textSize = 10f
        escrever(canvas, context.getString(R.string.relatorio_data, data), margem, 82f, larguraUtil)
        if (pesquisa.isNotEmpty()) {
            escrever(canvas, context.getString(R.string.relatorio_filtro, pesquisa), margem, 100f, larguraUtil)
        }
        tinta.typeface = Typeface.DEFAULT_BOLD
        escreverCelulas(
            canvas,
            listOf(
                context.getString(R.string.relatorio_nome),
                context.getString(R.string.relatorio_quantidade),
                context.getString(R.string.relatorio_categoria),
                context.getString(R.string.relatorio_situacao)
            ),
            colunas,
            128f
        )
        tinta.strokeWidth = 1f
        canvas.drawLine(margem, 136f, largura - margem, 136f, tinta)

        val inicioUltimaPagina = if (totalPaginas == 1) 0
            else minOf((totalPaginas - 1) * capacidade, produtos.lastIndex)
        val inicio = if (indice == totalPaginas - 1) inicioUltimaPagina else indice * capacidade
        val fim = if (indice == totalPaginas - 2) minOf(inicio + capacidade, inicioUltimaPagina)
            else minOf(inicio + capacidade, produtos.size)
        tinta.typeface = Typeface.DEFAULT
        for (posicao in inicio until fim) {
            val produto = produtos[posicao]
            escreverCelulas(
                canvas,
                listOf(
                    produto.nome,
                    "${produto.quantidade} ${produto.unidade}",
                    produto.categoria,
                    context.getString(if (produto.comprado) R.string.relatorio_comprado else R.string.relatorio_pendente)
                ),
                colunas,
                inicioLinhas + (posicao - inicio) * alturaLinha
            )
            tinta.textSize = 9f
            escrever(
                canvas,
                context.getString(
                    R.string.preco_unitario_produto,
                    formatarMoeda(produto.precoUnitarioCentavos)
                ),
                margem,
                inicioLinhas + (posicao - inicio) * alturaLinha + 15f,
                larguraUtil
            )
            tinta.textSize = 10f
        }

        if (indice == totalPaginas - 1) {
            val yResumo = inicioLinhas + (fim - inicio) * alturaLinha + 10f
            tinta.typeface = Typeface.DEFAULT_BOLD
            escrever(canvas, context.getString(R.string.relatorio_total, produtos.size), margem, yResumo, larguraUtil)
            escrever(
                canvas,
                context.getString(R.string.relatorio_total_comprados, produtos.count { it.comprado }),
                margem,
                yResumo + 19f,
                larguraUtil
            )
            escrever(
                canvas,
                context.getString(
                    R.string.total_estimado,
                    formatarMoeda(produtos.sumOf { it.subtotalCentavos })
                ),
                margem,
                yResumo + 38f,
                larguraUtil
            )
        }
        tinta.typeface = Typeface.DEFAULT
        tinta.textSize = 10f
        escrever(
            canvas,
            context.getString(R.string.relatorio_pagina, indice + 1, totalPaginas),
            margem,
            altura - 32f,
            larguraUtil
        )
    }

    private fun escreverCelulas(canvas: Canvas, textos: List<String>, colunas: FloatArray, y: Float) {
        for (i in textos.indices) {
            escrever(canvas, textos[i], colunas[i], y, colunas[i + 1] - colunas[i] - 8f)
        }
    }

    private fun escrever(canvas: Canvas, texto: String, x: Float, y: Float, largura: Float) {
        val visivel = TextUtils.ellipsize(texto, tinta, largura, TextUtils.TruncateAt.END)
        canvas.drawText(visivel.toString(), x, y, tinta)
    }

    private fun larguraPagina(configuracao: PrintAttributes): Int =
        ((configuracao.mediaSize?.widthMils ?: 8270) * 72 / 1000).coerceAtLeast(300)

    private fun alturaPagina(configuracao: PrintAttributes): Int =
        ((configuracao.mediaSize?.heightMils ?: 11690) * 72 / 1000).coerceAtLeast(300)

    private fun capacidadePagina(altura: Int): Int =
        ((altura - 120f - inicioLinhas) / alturaLinha).toInt().coerceAtLeast(4)

    // Reserva três linhas na última página para os totais.
    private fun quantidadePaginas(altura: Int): Int {
        val capacidade = capacidadePagina(altura)
        return ((produtos.size + 3 + capacidade - 1) / capacidade).coerceAtLeast(1)
    }
}
