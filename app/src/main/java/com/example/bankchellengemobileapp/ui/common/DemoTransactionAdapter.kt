
package com.example.bankchellengemobileapp.ui.common

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.bankchellengemobileapp.R
import com.example.bankchellengemobileapp.data.demo.DemoTransaction
import com.example.bankchellengemobileapp.data.enums.TransactionMethod
import java.text.NumberFormat
import java.time.format.DateTimeFormatter
import java.util.Locale

class DemoTransactionAdapter :
    RecyclerView.Adapter<DemoTransactionAdapter.TransactionViewHolder>() {

    private var transactions: List<DemoTransaction> = emptyList()

    fun submitList(items: List<DemoTransaction>) {
        transactions = items
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transactions, parent, false)

        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: TransactionViewHolder,
        position: Int
    ) {
        holder.bind(transactions[position])
    }

    override fun getItemCount(): Int = transactions.size

    class TransactionViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        private val iconBox: View =
            itemView.findViewById(R.id.transaction_icon_box)

        private val icon: ImageView =
            itemView.findViewById(R.id.transaction_icon)

        private val name: TextView =
            itemView.findViewById(R.id.transaction_name)

        private val type: TextView =
            itemView.findViewById(R.id.transaction_type)

        private val date: TextView =
            itemView.findViewById(R.id.transaction_date)

        private val amount: TextView =
            itemView.findViewById(R.id.transaction_amount)

        fun bind(transaction: DemoTransaction) {
            val context = itemView.context

            name.text = transaction.description

            type.text = when (transaction.method) {
                TransactionMethod.PIX ->
                    if (transaction.incoming) "PIX RECEBIDO" else "PAGAMENTO PIX"

                TransactionMethod.CARD ->
                    "COMPRA COM CARTÃO"
            }

            date.text = transaction.dateTime.format(
                DateTimeFormatter.ofPattern(
                    "dd MMM • HH:mm",
                    Locale.forLanguageTag("pt-BR")
                )
            ).uppercase()

            val money = NumberFormat.getCurrencyInstance(
                Locale.forLanguageTag("pt-BR")
            )

            val prefix = if (transaction.incoming) "+ " else "- "
            amount.text = prefix + money.format(transaction.amount)

            val color = ContextCompat.getColor(
                context,
                if (transaction.incoming) R.color.pixel_green
                else R.color.pixel_red
            )

            amount.setTextColor(color)
            iconBox.setBackgroundColor(color)

            icon.setImageResource(
                when {
                    transaction.incoming -> R.drawable.ic_arrow_down_left
                    transaction.method == TransactionMethod.PIX -> R.drawable.ic_zap
                    else -> R.drawable.ic_shoping_bag
                }
            )
        }
    }
}
