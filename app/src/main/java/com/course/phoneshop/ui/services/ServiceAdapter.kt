package com.course.phoneshop.ui.services

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.course.phoneshop.data.models.Service
import com.course.phoneshop.databinding.ItemServiceBinding

class ServiceAdapter(private val onItemClick: (Service) -> Unit) :
    ListAdapter<Service, ServiceAdapter.ServiceViewHolder>(DiffCallback) {

    class ServiceViewHolder(
        private val binding: ItemServiceBinding,
        private val onItemClick: (Service) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(service: Service) {
            binding.serviceName.text = service.name
            binding.servicePrice.text = "Цена: ${service.price} руб."
            binding.serviceDescription.text = service.description

            binding.root.setOnClickListener {
                onItemClick(service)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ServiceViewHolder {
        val binding = ItemServiceBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ServiceViewHolder(binding, onItemClick)
    }

    override fun onBindViewHolder(holder: ServiceViewHolder, position: Int) {
        val current = getItem(position)
        holder.bind(current)
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<Service>() {
            override fun areItemsTheSame(oldItem: Service, newItem: Service): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: Service, newItem: Service): Boolean {
                return oldItem == newItem
            }
        }
    }
}