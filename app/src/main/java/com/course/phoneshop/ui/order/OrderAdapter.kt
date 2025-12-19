package com.course.phoneshop.ui.order

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.course.phoneshop.data.models.Order
import com.course.phoneshop.data.models.OrderStatus
import com.course.phoneshop.databinding.ItemOrderBinding
import java.text.SimpleDateFormat
import java.util.Locale

class OrderAdapter(
    private val onItemClick: (Order) -> Unit
) : ListAdapter<Order, OrderAdapter.OrderViewHolder>(OrderDiffCallback) {

    class OrderViewHolder(
        private val binding: ItemOrderBinding,
        private val onItemClick: (Order) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(order: Order) {
            binding.orderNumber.text = order.orderNumber
            binding.orderDate.text = formatDate(order.date)
            binding.orderTotal.text = "Сумма: ${String.format("%.2f", order.totalPrice)} руб."
            binding.orderStatus.text = getStatusText(order.status)
            binding.orderItemsCount.text = "Товаров: ${order.items.size}"

            // Цвет статуса
            binding.orderStatus.setTextColor(
                when (order.status) {
                    OrderStatus.PENDING -> 0xFFFF9800.toInt() // Оранжевый
                    OrderStatus.PROCESSING -> 0xFF2196F3.toInt() // Синий
                    OrderStatus.COMPLETED -> 0xFF4CAF50.toInt() // Зеленый
                    OrderStatus.CANCELLED -> 0xFFF44336.toInt() // Красный
                }
            )

            binding.root.setOnClickListener {
                onItemClick(order)
            }
        }

        private fun formatDate(date: java.util.Date): String {
            val formatter = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
            return formatter.format(date)
        }

        private fun getStatusText(status: OrderStatus): String {
            return when (status) {
                OrderStatus.PENDING -> "Ожидает обработки"
                OrderStatus.PROCESSING -> "В обработке"
                OrderStatus.COMPLETED -> "Выполнен"
                OrderStatus.CANCELLED -> "Отменен"
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemOrderBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return OrderViewHolder(binding, onItemClick)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val current = getItem(position)
        holder.bind(current)
    }

    companion object {
        private val OrderDiffCallback = object : DiffUtil.ItemCallback<Order>() {
            override fun areItemsTheSame(oldItem: Order, newItem: Order): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: Order, newItem: Order): Boolean {
                return oldItem == newItem
            }
        }
    }
}