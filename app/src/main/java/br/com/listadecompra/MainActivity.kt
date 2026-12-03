package br.com.listadecompra

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.print.PrintManager
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import br.com.listadecompra.data.ProdutoDAO
import br.com.listadecompra.data.ProdutoDAOSQLite
import br.com.listadecompra.model.Produto
import br.com.listadecompra.model.formatarMoeda
import br.com.listadecompra.ui.ProdutoAdapter
import br.com.listadecompra.ui.ProdutoListener
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity(), ProdutoListener {
    private lateinit var dao: ProdutoDAO
    private lateinit var adapter: ProdutoAdapter
    private lateinit var txtVazio: TextView
    private lateinit var txtResumo: TextView
    private lateinit var txtTotalEstimado: TextView
    private lateinit var edtPesquisa: TextInputEditText
    private var produtos: List<Produto> = emptyList()
    private var produtosVisiveis: List<Produto> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right,
                systemBars.bottom)
            insets
        }

        dao = ProdutoDAOSQLite(this)
        txtVazio = findViewById(R.id.txtOculto)
        adapter = ProdutoAdapter(this)
        txtResumo = findViewById(R.id.txtResumo)
        txtTotalEstimado = findViewById(R.id.txtTotalEstimado)
        edtPesquisa = findViewById(R.id.edtPesquisa)
        edtPesquisa.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                aplicarPesquisa()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })

        val rvProdutos = findViewById<RecyclerView>(R.id.rvProduto)
        rvProdutos.layoutManager = LinearLayoutManager(this)
        rvProdutos.adapter = adapter

        findViewById<FloatingActionButton>(R.id.fabAdicionar).setOnClickListener {
            startActivity(Intent(this, FormCadastroProdutoActivity::class.java))
        }
        findViewById<FloatingActionButton>(R.id.fabWhatsApp).setOnClickListener {
            enviarWhatsApp()
        }
        findViewById<FloatingActionButton>(R.id.fabImprimir).setOnClickListener {
            imprimirRelatorio()
        }
    }

    override fun onResume() {
        super.onResume()
        carregarProdutos()
    }

    private fun carregarProdutos() {
        produtos = dao.listarTodos()
        aplicarPesquisa()
    }

    private fun aplicarPesquisa() {
        val termo = edtPesquisa.text?.toString()?.trim().orEmpty()
        produtosVisiveis = if (termo.isEmpty()) produtos else produtos.filter {
            it.nome.contains(termo, ignoreCase = true) ||
                it.categoria.contains(termo, ignoreCase = true)
        }
        adapter.atualizar(produtosVisiveis)
        val comprados = produtosVisiveis.count { it.comprado }
        txtResumo.text = getString(R.string.resumo_produtos, produtosVisiveis.size, comprados)
        val total = produtosVisiveis.sumOf { it.subtotalCentavos }
        txtTotalEstimado.text = getString(R.string.total_estimado, formatarMoeda(total))
        txtVazio.setText(if (produtos.isEmpty()) R.string.lista_vazia else R.string.lista_pesquisa_vazia)
        txtVazio.visibility = if (produtosVisiveis.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun imprimirRelatorio() {
        if (produtosVisiveis.isEmpty()) {
            Toast.makeText(this, R.string.lista_impressao_vazia, Toast.LENGTH_SHORT).show()
            return
        }
        val titulo = getString(R.string.titulo_relatorio)
        val gerente = getSystemService(Context.PRINT_SERVICE) as PrintManager
        gerente.print(
            titulo,
            RelatorioComprasPrintAdapter(this, produtosVisiveis.toList(), edtPesquisa.text?.toString()?.trim().orEmpty()),
            null
        )
    }

    override fun aoClicar(produto: Produto) {
        val intent = Intent(this, FormCadastroProdutoActivity::class.java)
        intent.putExtra(FormCadastroProdutoActivity.EXTRA_ID, produto.id)
        startActivity(intent)
    }

    override fun aoMarcarComprado(produto: Produto, comprado: Boolean) {
        dao.atualizar(produto.copy(comprado = comprado))
        carregarProdutos()
    }

    override fun aoExcluir(produto: Produto) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.titulo_excluir)
            .setMessage(getString(R.string.mensagem_excluir, produto.nome))
            .setNegativeButton(R.string.cancelar, null)
            .setPositiveButton(R.string.botao_excluir) { _, _ ->
                dao.excluir(produto.id.toLong())
                carregarProdutos()
                Toast.makeText(this, R.string.sucesso_exclusao, Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun enviarWhatsApp() {
        val produtos = produtosVisiveis

        if (produtos.isEmpty()) {
            Toast.makeText(this, R.string.lista_compartilhar_vazia, Toast.LENGTH_SHORT).show()
            return
        }

        val mensagem = buildString {
            append("*Minha Lista de Compras*\n\n")
            val pesquisa = edtPesquisa.text?.toString()?.trim().orEmpty()
            if (pesquisa.isNotEmpty()) {
                append("${getString(R.string.relatorio_filtro, pesquisa)}\n\n")
            }
            for (produto in produtos) {
                val status = if (produto.comprado) "✅" else "⬜"
                append("$status ${produto.nome} - ${produto.quantidade} ${produto.unidade}\n")
                append("   ${getString(R.string.preco_unitario_produto, formatarMoeda(produto.precoUnitarioCentavos))}\n")
            }
            append("\n${getString(R.string.relatorio_total, produtos.size)}")
            append("\n${getString(R.string.relatorio_total_comprados, produtos.count { it.comprado })}")
            append("\n*${getString(R.string.total_estimado, formatarMoeda(produtos.sumOf { it.subtotalCentavos }))}*")
        }

        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_TEXT, mensagem)
        intent.setPackage("com.whatsapp")

        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.whatsapp_nao_instalado, Toast.LENGTH_SHORT).show()
        }
    }
}
