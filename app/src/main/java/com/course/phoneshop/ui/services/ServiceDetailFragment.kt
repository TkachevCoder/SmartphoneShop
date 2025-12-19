package com.course.phoneshop.ui.services

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.course.phoneshop.data.ShopRepository
import com.course.phoneshop.databinding.FragmentServiceDetailBinding

class ServiceDetailFragment : Fragment() {

    private var _binding: FragmentServiceDetailBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: ShopRepository
    private var currentService: com.course.phoneshop.data.models.Service? = null // Добавляем переменную

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentServiceDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = ShopRepository(requireContext())

        val serviceId = arguments?.getInt("serviceId") ?: 1
        currentService = repository.getServiceById(serviceId) // Сохраняем в переменную

        currentService?.let { service ->
            binding.serviceName.text = service.name
            binding.servicePrice.text = "Цена: ${service.price} руб."
            binding.serviceDescription.text = service.description
            binding.serviceId.text = "ID услуги: ${service.id}"

            // Кнопка "Заказать услугу" - добавляем в корзину
            binding.orderButton.setOnClickListener {
                // Используем переменную service, а не it
                repository.addServiceToCart(service)

                // Показываем сообщение
                android.widget.Toast.makeText(
                    requireContext(),
                    "Услуга '${service.name}' добавлена в корзину!",
                    android.widget.Toast.LENGTH_SHORT
                ).show()

                println("DEBUG: Услуга '${service.name}' добавлена в корзину")

                // Проверим что добавилось
                val cartItems = repository.getCartItems()
                println("DEBUG: В корзине теперь ${cartItems.size} элементов")
            }
        }

        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        binding.toolbar.title = "Детали услуги"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}