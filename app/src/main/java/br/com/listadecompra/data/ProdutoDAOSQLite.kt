package br.com.listadecompra.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import br.com.listadecompra.model.Produto

class ProdutoDAOSQLite(context: Context) : ProdutoDAO {
    private val banco = BancoHelper(context)

    override fun listarTodos(): List<Produto>{
        val db = banco.readableDatabase
        val produtos = mutableListOf<Produto>()
        val cursor = db.query(BancoHelper.TABELA,null,null,null,null,null,"${BancoHelper.CAMPO_ID} ASC")

        cursor.use{
            while (it.moveToNext()){
                produtos.add(cursorParaProdutos(it))
            }

        }
        return produtos
    }

    override fun buscarporID(id: Long): Produto? {
        val db = banco.readableDatabase
        val cursor = db.query(BancoHelper.TABELA,null,"${BancoHelper.CAMPO_ID} = ?",arrayOf(id.toString()),null,null,null)

        return cursor.use {
            if(it.moveToNext()) cursorParaProdutos(it) else null
        }
    }

    override fun inserir(produto: Produto): Long{
        val db = banco.writableDatabase
        return db.insert(BancoHelper.TABELA,null,paraContentValues(produto))
    }

    override fun atualizar(produto: Produto): Int {
        val db = banco.writableDatabase
        return db.update(BancoHelper.TABELA,paraContentValues(produto),"${BancoHelper.CAMPO_ID} = ?",arrayOf(produto.id.toString()))
    }


    override fun excluir(id: Long):Int {
        val db = banco.writableDatabase
        return db.delete(BancoHelper.TABELA, "${BancoHelper.CAMPO_ID} = ?",arrayOf(id.toString()))
    }

    private fun paraContentValues(produto: Produto)= ContentValues().apply {
        put(BancoHelper.CAMPO_NOME,produto.nome)
        put(BancoHelper.CAMPO_QTD,produto.quantidade)
        put(BancoHelper.CAMPO_UNIDADE,produto.unidade)
        put(BancoHelper.CAMPO_CAT,produto.categoria)
        put(BancoHelper.CAMPO_COMPRADO,if (produto.comprado) 1 else 0)
        put(BancoHelper.CAMPO_PRECO,produto.precoUnitarioCentavos)
    }

    private fun cursorParaProdutos(cursor: Cursor) = Produto(
        id = cursor.getInt(cursor.getColumnIndexOrThrow(BancoHelper.CAMPO_ID)),
        nome = cursor.getString(cursor.getColumnIndexOrThrow(BancoHelper.CAMPO_NOME)),
        quantidade = cursor.getString(cursor.getColumnIndexOrThrow(BancoHelper.CAMPO_QTD)),
        unidade = cursor.getString(cursor.getColumnIndexOrThrow(BancoHelper.CAMPO_UNIDADE)),
        categoria = cursor.getString(cursor.getColumnIndexOrThrow(BancoHelper.CAMPO_CAT)),
        comprado = cursor.getInt(cursor.getColumnIndexOrThrow(BancoHelper.CAMPO_COMPRADO)) == 1,
        precoUnitarioCentavos = cursor.getLong(cursor.getColumnIndexOrThrow(BancoHelper.CAMPO_PRECO))
    )
}
