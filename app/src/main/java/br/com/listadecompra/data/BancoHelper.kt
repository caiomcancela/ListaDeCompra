package br.com.listadecompra.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper


class BancoHelper (context : Context) :
    SQLiteOpenHelper(context,NOME_BANCO,null,VERSAO_BANCO){
    override fun onCreate(db : SQLiteDatabase) {
        db.execSQL(
            """
             CREATE TABLE $TABELA(
                $CAMPO_ID        INTEGER PRIMARY KEY AUTOINCREMENT,
                $CAMPO_NOME     TEXT NOT NULL,
                $CAMPO_QTD       TEXT NOT NULL,
                $CAMPO_UNIDADE   TEXT NOT NULL,
                $CAMPO_CAT       TEXT,
                $CAMPO_COMPRADO  INTEGER NOT NULL DEFAULT 0,
                $CAMPO_PRECO     INTEGER NOT NULL DEFAULT 0
             )
             """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase,versaoAntiga: Int,versaoNova: Int ){
        if (versaoAntiga < 2) {
            db.execSQL("ALTER TABLE $TABELA ADD COLUMN $CAMPO_PRECO INTEGER NOT NULL DEFAULT 0")
        }
    }

    companion object {
        const val NOME_BANCO = "ListaDeTarefa"
        const val VERSAO_BANCO= 2
        const val TABELA = "produtos"
        const val CAMPO_ID = "id"
        const val CAMPO_NOME = "nome"
        const val CAMPO_QTD = "quantidade"
        const val CAMPO_UNIDADE = "unidade"
        const val CAMPO_CAT = "categoria"
        const val CAMPO_COMPRADO = "comprado"
        const val CAMPO_PRECO = "preco_unitario_centavos"
    }
}



