package com.course.phoneshop.ui.cart

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.course.phoneshop.data.models.CartItem
import com.course.phoneshop.data.models.ItemType
import com.course.phoneshop.databinding.ItemCartBinding
import com.course.phoneshop.databinding.ItemCartServiceBinding

// Выносим DiffCallback на уровень файла
private object CartItemDiffCallback : DiffUtil.ItemCallback<CartItem>() {
    override fun areItemsTheSame(oldItem: CartItem, newItem: CartItem): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: CartItem, newItem: CartItem): Boolean {
        return oldItem == newItem
    }
}

class CartAdapter(
    private val onQuantityChange: (Int, Int) -> Unit,
    private val onRemoveItem: (Int) -> Unit
) : ListAdapter<CartItem, RecyclerView.ViewHolder>(CartItemDiffCallback) {

    override fun getItemViewType(position: Int): Int {
        return when (getItem(position).type) {
            ItemType.PRODUCT -> 0
            ItemType.SERVICE -> 1
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            0 -> {
                val binding = ItemCartBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                ProductViewHolder(binding, onQuantityChange, onRemoveItem)
            }
            1 -> {
                val binding = ItemCartServiceBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                ServiceViewHolder(binding, onQuantityChange, onRemoveItem)
            }
            else -> throw IllegalArgumentException("Unknown view type: $viewType")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = getItem(position)
        when (holder) {
            is ProductViewHolder -> holder.bind(item)
            is ServiceViewHolder -> holder.bind(item)
        }
    }

    class ProductViewHolder(
        private val binding: ItemCartBinding,
        private val onQuantityChange: (Int, Int) -> Unit,
        private val onRemoveItem: (Int) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(cartItem: CartItem) {
            binding.productName.text = cartItem.name
            binding.productPrice.text = "Цена: ${cartItem.price} руб."
            binding.productImage.setImageResource(cartItem.imageResId)
            binding.quantity.text = cartItem.quantity.toString()
            binding.itemTotal.text = "Сумма: ${String.format("%.2f", cartItem.totalPrice)} руб."

            binding.increaseButton.setOnClickListener {
                onQuantityChange(cartItem.id, cartItem.quantity + 1)
            }

            binding.decreaseButton.setOnClickListener {
                onQuantityChange(cartItem.id, cartItem.quantity - 1)
            }

            binding.removeButton.setOnClickListener {
                onRemoveItem(cartItem.id)
            }
        }
    }

    class ServiceViewHolder(
        private val binding: ItemCartServiceBinding,
        private val onQuantityChange: (Int, Int) -> Unit,
        private val onRemoveItem: (Int) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(cartItem: CartItem) {
            binding.serviceName.text = cartItem.name
            binding.servicePrice.text = "Цена: ${cartItem.price} руб."
            binding.serviceImage.setImageResource(cartItem.imageResId)
            binding.quantity.text = cartItem.quantity.toString()
            binding.itemTotal.text = "Сумма: ${String.format("%.2f", cartItem.totalPrice)} руб."
            binding.itemType.text = "Услуга"

            binding.increaseButton.setOnClickListener {
                onQuantityChange(cartItem.id, cartItem.quantity + 1)
            }

            binding.decreaseButton.setOnClickListener {
                onQuantityChange(cartItem.id, cartItem.quantity - 1)
            }

            binding.removeButton.setOnClickListener {
                onRemoveItem(cartItem.id)
            }
        }
    }
}