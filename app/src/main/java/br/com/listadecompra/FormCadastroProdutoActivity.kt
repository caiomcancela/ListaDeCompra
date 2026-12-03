package br.com.listadecompra

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import br.com.listadecompra.data.ProdutoDAO
import br.com.listadecompra.data.ProdutoDAOSQLite
import br.com.listadecompra.model.Produto
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class FormCadastroProdutoActivity : AppCompatActivity() {
    private lateinit var dao: ProdutoDAO
    private lateinit var layoutNomeProduto: TextInputLayout
    private lateinit var edtNomeProduto: TextInputEditText
    private lateinit var layoutQuantidade: TextInputLayout
    private lateinit var edtQuantidade: TextInputEditText
    private lateinit var layoutUnidade: TextInputLayout
    private lateinit var edtUnidade: MaterialAutoCompleteTextView
    private lateinit var layoutCategoria: TextInputLayout
    private lateinit var edtCategoria: MaterialAutoCompleteTextView
    private var idProduto = 0
    private var comprado = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_form_cadastro_produto)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right,
                systemBars.bottom)
            insets
        }

        dao = ProdutoDAOSQLite(this)
        layoutNomeProduto = findViewById(R.id.layoutNomeProduto)
        edtNomeProduto = findViewById(R.id.edtNomeProduto)
        layoutQuantidade = findViewById(R.id.layoutQuantidade)
        edtQuantidade = findViewById(R.id.edtQuantidade)
        layoutUnidade = findViewById(R.id.layoutUnidade)
        edtUnidade = findViewById(R.id.edtUnidade)
        layoutCategoria = findViewById(R.id.layoutCategoria)
        edtCategoria = findViewById(R.id.edtCategoria)

        idProduto = intent.getIntExtra(EXTRA_ID, 0)

        if (idProduto != 0) {
            findViewById<TextView>(R.id.txtTituloCadastro).setText(R.string.titulo_editar_produto)
            preencherCampos()
        }

        findViewById<Button>(R.id.btnSalvar).setOnClickListener { salvar() }
        findViewById<Button>(R.id.btnCancelar).setOnClickListener { finish() }
    }

    private fun preencherCampos() {
        val produto = dao.buscarporID(idProduto.toLong()) ?: return
        edtNomeProduto.setText(produto.nome)
        edtQuantidade.setText(produto.quantidade)
        edtUnidade.setText(produto.unidade, false)
        edtCategoria.setText(produto.categoria, false)
        comprado = produto.comprado
    }

    private fun salvar() {
        val nome = edtNomeProduto.text.toString().trim()
        val quantidade = edtQuantidade.text.toString().trim()
        val unidade = edtUnidade.text.toString().trim()
        val categoria = edtCategoria.text.toString().trim()

        layoutNomeProduto.error = if (nome.isEmpty()) getString(R.string.erro_nome)
        else null

        layoutQuantidade.error = if (quantidade.isEmpty()) getString(R.string.erro_quantidade)
        else null

        layoutUnidade.error = if (unidade.isEmpty()) getString(R.string.erro_unidade)
        else null

        layoutCategoria.error = if (categoria.isEmpty()) getString(R.string.erro_categoria)
        else null

        if (nome.isEmpty() || quantidade.isEmpty() ||
            unidade.isEmpty() || categoria.isEmpty()) return

        val produto = Produto(
            id = idProduto,
            nome = nome,
            quantidade = quantidade,
            unidade = unidade,
            categoria = categoria,
            comprado = comprado
        )

        if (idProduto == 0) {
            dao.inserir(produto)
        } else {
            dao.atualizar(produto)
        }

        Toast.makeText(this, R.string.sucesso_cadastro, Toast.LENGTH_SHORT).show()
        finish()
    }

    companion object {
        const val EXTRA_ID = "extra_id"
    }
}
