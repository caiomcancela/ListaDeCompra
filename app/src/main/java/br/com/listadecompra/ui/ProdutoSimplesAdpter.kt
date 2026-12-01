package br.com.listadecompra.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import br.com.listadecompra.model.Produto

class ProdutoSimplesAdpter (private val produtos: List<Produto>): RecyclerView.Adapter<ProdutoSimplesAdpter.ViewHolder>() {
    class ViewHolder(itemView: View): RecyclerView.ViewHolder(itemView){
        val texto1: TextView = itemView.findViewById(android.R.id.text1)
        val texto2: TextView = itemView.findViewById(android.R.id.text2)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_2, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int){
        val produto = produtos[position]
        holder.texto1.text = produto.nome
        holder.texto2.text = "${produto.quantidade} ${produto.unidade}"
    }

    override fun getItemCount(): Int = produtos.size
}
