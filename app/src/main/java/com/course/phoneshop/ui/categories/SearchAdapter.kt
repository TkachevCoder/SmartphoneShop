package com.course.phoneshop.ui.categories

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.course.phoneshop.databinding.ItemSearchProductBinding
import com.course.phoneshop.databinding.ItemSearchServiceBinding

class SearchAdapter(
    private val onItemClick: (SearchResultItem) -> Unit,
    private val onItemLongClick: (SearchResultItem) -> Boolean = { false }
) : ListAdapter<SearchResultItem, RecyclerView.ViewHolder>(DiffCallback) {

    companion object {
        private const val TYPE_PRODUCT = 0
        private const val TYPE_SERVICE = 1

        private val DiffCallback = object : DiffUtil.ItemCallback<SearchResultItem>() {
            override fun areItemsTheSame(oldItem: SearchResultItem, newItem: SearchResultItem): Boolean {
                return oldItem.id == newItem.id && oldItem::class == newItem::class
            }

            override fun areContentsTheSame(oldItem: SearchResultItem, newItem: SearchResultItem): Boolean {
                return oldItem == newItem
            }
        }
    }

    // Фильтрация элементов по запросу
    fun filterItems(query: String?, originalList: List<SearchResultItem>) {
        val filteredList = if (query.isNullOrEmpty()) {
            originalList
        } else {
            originalList.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.type.contains(query, ignoreCase = true)
            }
        }
        submitList(filteredList)
    }

    // Сортировка по цене
    fun sortByPrice(ascending: Boolean = true) {
        val sortedList = currentList.sortedBy { it.price }
        submitList(if (ascending) sortedList else sortedList.reversed())
    }

    // Сортировка по имени
    fun sortByName(ascending: Boolean = true) {
        val sortedList = currentList.sortedBy { it.name }
        submitList(if (ascending) sortedList else sortedList.reversed())
    }

    // Получение общего количества товаров и услуг
    fun getStats(): Pair<Int, Int> {
        val products = currentList.count { it is SearchResultItem.ProductItem }
        val services = currentList.count { it is SearchResultItem.ServiceItem }
        return Pair(products, services)
    }

    override fun getItemViewType(position: Int): Int {
        return when (getItem(position)) {
            is SearchResultItem.ProductItem -> TYPE_PRODUCT
            is SearchResultItem.ServiceItem -> TYPE_SERVICE
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            TYPE_PRODUCT -> {
                val binding = ItemSearchProductBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                ProductViewHolder(binding, onItemClick, onItemLongClick)
            }
            TYPE_SERVICE -> {
                val binding = ItemSearchServiceBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                ServiceViewHolder(binding, onItemClick, onItemLongClick)
            }
            else -> throw IllegalArgumentException("Unknown view type: $viewType")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is ProductViewHolder -> {
                val item = getItem(position) as SearchResultItem.ProductItem
                holder.bind(item)
            }
            is ServiceViewHolder -> {
                val item = getItem(position) as SearchResultItem.ServiceItem
                holder.bind(item)
            }
        }
    }

    class ProductViewHolder(
        private val binding: ItemSearchProductBinding,
        private val onItemClick: (SearchResultItem) -> Unit,
        private val onItemLongClick: (SearchResultItem) -> Boolean
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: SearchResultItem.ProductItem) {
            with(binding) {
                productName.text = item.name
                productPrice.text = "Цена: ${item.price} руб."
                productDescription.text = item.product.description
                productImage.setImageResource(item.product.imageResId)
                productType.text = item.type

                root.setOnClickListener {
                    onItemClick(item)
                }

                root.setOnLongClickListener {
                    onItemLongClick(item)
                }
            }
        }
    }

    class ServiceViewHolder(
        private val binding: ItemSearchServiceBinding,
        private val onItemClick: (SearchResultItem) -> Unit,
        private val onItemLongClick: (SearchResultItem) -> Boolean
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: SearchResultItem.ServiceItem) {
            with(binding) {
                serviceName.text = item.name
                servicePrice.text = "Цена: ${item.price} руб."
                serviceDescription.text = item.service.description
                serviceType.text = item.type

                root.setOnClickListener {
                    onItemClick(item)
                }

                root.setOnLongClickListener {
                    onItemLongClick(item)
                }
            }
        }
    }
}