package br.com.listadecompra.ui

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import br.com.listadecompra.R
import br.com.listadecompra.model.Produto
import br.com.listadecompra.model.formatarMoeda

class ProdutoAdapter(private val listener: ProdutoListener): RecyclerView.Adapter<ProdutoAdapter.ProdutoViewHolder>() {
    private var produtos: List<Produto> = emptyList()
    @SuppressLint("NotifyDataSetChanged")

    fun atualizar(novaLista: List<Produto>){
        this.produtos = novaLista
        notifyDataSetChanged()
    }

    class ProdutoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val txtNomeProduto: TextView = itemView.findViewById(R.id.txtNomeProduto)
        val txtQuantidadeUnidade: TextView = itemView.findViewById(R.id.txtQuantidadeUnidade)
        val txtPreco: TextView = itemView.findViewById(R.id.txtPreco)
        val txtCategoria: TextView = itemView.findViewById(R.id.txtCategoria)
        val chkComprado: CheckBox = itemView.findViewById(R.id.chkComprado)
        val btnExcluir: ImageButton = itemView.findViewById(R.id.btnExcluir)
   }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProdutoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_produto, parent, false)
        return ProdutoViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProdutoViewHolder, position: Int) {
        val produto = produtos[position]
        holder.txtNomeProduto.text = produto.nome
        holder.txtQuantidadeUnidade.text = "${produto.quantidade} ${produto.unidade}"
        holder.txtPreco.text = holder.itemView.context.getString(
            R.string.preco_unitario_produto,
            formatarMoeda(produto.precoUnitarioCentavos)
        )
        holder.txtCategoria.text = produto.categoria
        holder.btnExcluir.contentDescription = holder.itemView.context.getString(
            R.string.descricao_excluir_produto,
            produto.nome
        )
        holder.chkComprado.setOnCheckedChangeListener(null)
        holder.chkComprado.isChecked = produto.comprado

        holder.chkComprado.setOnCheckedChangeListener { _, marcado ->
            listener.aoMarcarComprado(produto, marcado)
        }
        holder.itemView.setOnClickListener {
            listener.aoClicar(produto)
        }
        holder.btnExcluir.setOnClickListener {
            listener.aoExcluir(produto)
        }
    }
    override fun getItemCount(): Int = produtos.size

}
