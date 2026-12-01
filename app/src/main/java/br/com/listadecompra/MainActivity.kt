package br.com.listadecompra

import android.content.ActivityNotFoundException
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import android.content.Intent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import br.com.listadecompra.data.ProdutoDAO
import br.com.listadecompra.data.ProdutoDAOSQLite
import br.com.listadecompra.model.Produto
import br.com.listadecompra.ui.ProdutoAdapter
import br.com.listadecompra.ui.ProdutoListener
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity(), ProdutoListener {
    private lateinit var dao: ProdutoDAO
    private lateinit var adapter: ProdutoAdapter
    private lateinit var txtVazio: TextView
    private lateinit var txtResumo: TextView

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

        val rvProdutos = findViewById<RecyclerView>(R.id.rvProduto)
        rvProdutos.layoutManager = LinearLayoutManager(this)
        rvProdutos.adapter = adapter

        findViewById<FloatingActionButton>(R.id.fabAdicionar).setOnClickListener {
            startActivity(Intent(this, FormCadastroProdutoActivity::class.java))
        }
        findViewById<FloatingActionButton>(R.id.fabWhatsApp).setOnClickListener {
            enviarWhatsApp()
        }
    }

    override fun onResume() {
        super.onResume()
        carregarProdutos()
    }

    private fun carregarProdutos() {
        val produtos = dao.listarTodos()
        adapter.atualizar(produtos)
        val comprados = produtos.count { it.comprado }
        txtResumo.text = getString(R.string.resumo_produtos, produtos.size, comprados)
        txtVazio.visibility = if (produtos.isEmpty()) View.VISIBLE else View.GONE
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
        val produtos = dao.listarTodos()

        if (produtos.isEmpty()) {
            Toast.makeText(this, R.string.lista_compartilhar_vazia, Toast.LENGTH_SHORT).show()
            return
        }

        var mensagem = "*Minha Lista de Compras*\n\n"

        for (produto in produtos) {
            val status = if (produto.comprado) "✅" else "⬜"

            mensagem += "$status ${produto.nome} - ${produto.quantidade} ${produto.unidade}\n"
        }

        val comprados = produtos.count { it.comprado }

        mensagem += "\nTotal de produtos: ${produtos.size}"
        mensagem += "\nProdutos comprados: $comprados"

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