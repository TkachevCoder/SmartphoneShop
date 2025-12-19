package com.course.phoneshop.ui.order

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.course.phoneshop.R
import com.course.phoneshop.data.ShopRepository
import com.course.phoneshop.data.models.OrderStatus
import com.course.phoneshop.databinding.FragmentOrderHistoryBinding

class OrderHistoryFragment : Fragment() {

    private var _binding: FragmentOrderHistoryBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: ShopRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrderHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = ShopRepository(requireContext())
        setupUI()
        setupListeners()
        loadOrders()
    }

    private fun setupUI() {
        binding.toolbar.title = "Мои заказы"
    }

    private fun setupListeners() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        binding.clearOrdersButton.setOnClickListener {
            repository.clearAllOrders()
            loadOrders()
        }
    }

    private fun loadOrders() {
        val orders = repository.getAllOrders().sortedByDescending { it.id }

        if (orders.isEmpty()) {
            binding.emptyOrdersMessage.visibility = View.VISIBLE
            binding.ordersRecyclerView.visibility = View.GONE
            binding.clearOrdersButton.visibility = View.GONE
            binding.ordersSummary.visibility = View.GONE
        } else {
            binding.emptyOrdersMessage.visibility = View.GONE
            binding.ordersRecyclerView.visibility = View.VISIBLE
            binding.clearOrdersButton.visibility = View.VISIBLE
            binding.ordersSummary.visibility = View.VISIBLE

            // Обновляем статистику
            val totalOrders = orders.size
            val totalAmount = orders.sumOf { it.totalPrice }
            val pendingOrders = orders.count { it.status == OrderStatus.PENDING }

            binding.ordersSummary.text =
                "Всего заказов: $totalOrders\n" +
                        "На сумму: ${String.format("%.2f", totalAmount)} руб.\n" +
                        "Ожидают обработки: $pendingOrders"

            // Настраиваем RecyclerView
            val adapter = OrderAdapter { order ->
                // Переход к деталям заказа через Bundle
                val bundle = Bundle().apply {
                    putInt("orderId", order.id)
                }
                findNavController().navigate(R.id.orderDetailFragment, bundle)
            }

            binding.ordersRecyclerView.adapter = adapter
            binding.ordersRecyclerView.layoutManager = LinearLayoutManager(requireContext())
            adapter.submitList(orders)
        }
    }

    override fun onResume() {
        super.onResume()
        // Обновляем список при возвращении на экран
        loadOrders()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}