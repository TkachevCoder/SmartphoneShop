package com.course.phoneshop.ui.order

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.course.phoneshop.data.ShopRepository
import com.course.phoneshop.data.models.OrderStatus
import com.course.phoneshop.databinding.FragmentOrderDetailBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrderDetailFragment : Fragment() {

    private var _binding: FragmentOrderDetailBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: ShopRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrderDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = ShopRepository(requireContext())
        setupListeners()
        loadOrderDetails()
    }

    private fun setupListeners() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        binding.reorderButton.setOnClickListener {
            Toast.makeText(
                requireContext(),
                "Функция повторного заказа в разработке",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun loadOrderDetails() {
        // Получаем orderId из аргументов (старый способ)
        val orderId = arguments?.getInt("orderId") ?: 0
        val order = repository.getOrderById(orderId)

        order?.let {
            // Заполняем информацию о заказе
            binding.orderNumber.text = "Заказ №${it.orderNumber}"
            binding.orderDate.text = "Дата: ${formatDate(it.date)}"
            binding.orderStatus.text = getStatusText(it.status)
            binding.customerName.text = "Имя: ${it.customerName}"
            binding.customerPhone.text = "Телефон: ${it.customerPhone}"

            if (it.customerEmail.isNotEmpty()) {
                binding.customerEmail.text = "Email: ${it.customerEmail}"
                binding.customerEmail.visibility = View.VISIBLE
            } else {
                binding.customerEmail.visibility = View.GONE
            }

            if (!it.deliveryAddress.isNullOrEmpty()) {
                binding.deliveryAddress.text = "Адрес: ${it.deliveryAddress}"
                binding.deliveryAddress.visibility = View.VISIBLE
            } else {
                binding.deliveryAddress.visibility = View.GONE
            }

            if (!it.notes.isNullOrEmpty()) {
                binding.orderNotes.text = "Комментарий: ${it.notes}"
                binding.orderNotes.visibility = View.VISIBLE
            } else {
                binding.orderNotes.visibility = View.GONE
            }

            binding.orderTotal.text = "Итого: ${String.format("%.2f", it.totalPrice)} руб."

            // Настраиваем список товаров
            val adapter = OrderItemsAdapter()
            binding.orderItemsRecyclerView.adapter = adapter
            binding.orderItemsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
            adapter.submitList(it.items)

            // Цвет статуса
            binding.orderStatus.setTextColor(
                when (it.status) {
                    OrderStatus.PENDING -> 0xFFFF9800.toInt()
                    OrderStatus.PROCESSING -> 0xFF2196F3.toInt()
                    OrderStatus.COMPLETED -> 0xFF4CAF50.toInt()
                    OrderStatus.CANCELLED -> 0xFFF44336.toInt()
                }
            )

            // Показываем/скрываем кнопку повторного заказа
            binding.reorderButton.visibility = if (it.status != OrderStatus.CANCELLED) {
                View.VISIBLE
            } else {
                View.GONE
            }

        } ?: run {
            // Если заказ не найден
            binding.errorMessage.visibility = View.VISIBLE
            binding.orderInfoContainer.visibility = View.GONE
        }
    }

    private fun formatDate(date: Date): String {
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}