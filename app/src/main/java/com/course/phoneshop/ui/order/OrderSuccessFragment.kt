package com.course.phoneshop.ui.order

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.course.phoneshop.R
import com.course.phoneshop.databinding.FragmentOrderSuccessBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrderSuccessFragment : Fragment() {

    private var _binding: FragmentOrderSuccessBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrderSuccessBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Получаем номер заказа из аргументов
        val orderNumber = arguments?.getString("orderNumber") ?: "ORDER-00000"

        // Устанавливаем номер заказа
        binding.orderNumber.text = "Номер вашего заказа: $orderNumber"

        // Устанавливаем текущую дату
        val currentDate = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
            .format(Date())
        binding.orderDate.text = "Дата оформления: $currentDate"

        binding.continueShoppingButton.setOnClickListener {
            // Возвращаемся к категориям
            findNavController().navigate(R.id.categoriesFragment)
        }

        binding.viewOrdersButton.setOnClickListener {
            // Переход к истории заказов
            findNavController().navigate(R.id.orderHistoryFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}