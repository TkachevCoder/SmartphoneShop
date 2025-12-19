package com.course.phoneshop.ui.order

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.course.phoneshop.R
import com.course.phoneshop.data.ShopRepository
import com.course.phoneshop.data.models.Order
import com.course.phoneshop.databinding.FragmentCheckoutBinding

class CheckoutFragment : Fragment() {

    private var _binding: FragmentCheckoutBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: ShopRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCheckoutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = ShopRepository(requireContext())
        setupUI()
        setupListeners()
    }

    private fun setupUI() {
        val cartItems = repository.getCartItems()
        val totalPrice = repository.getTotalPrice()

        // Показываем итоговую сумму
        binding.totalPrice.text = "Итого к оплате: ${String.format("%.2f", totalPrice)} руб."
        binding.itemsCount.text = "Товаров в заказе: ${cartItems.size}"

        // Если корзина пуста, блокируем оформление
        if (cartItems.isEmpty()) {
            binding.submitOrderButton.isEnabled = false
            binding.emptyCartMessage.visibility = View.VISIBLE
            binding.formContainer.visibility = View.GONE
        } else {
            binding.submitOrderButton.isEnabled = true
            binding.emptyCartMessage.visibility = View.GONE
            binding.formContainer.visibility = View.VISIBLE
        }
    }

    private fun setupListeners() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        binding.submitOrderButton.setOnClickListener {
            if (validateForm()) {
                createOrder()
            }
        }

        binding.cancelButton.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun validateForm(): Boolean {
        var isValid = true

        // Проверка имени
        val name = binding.nameEditText.text.toString().trim()
        if (name.length < 2) {
            binding.nameTextInput.error = "Введите имя (минимум 2 символа)"
            isValid = false
        } else {
            binding.nameTextInput.error = null
        }

        // Проверка телефона
        val phone = binding.phoneEditText.text.toString().trim()
        if (phone.length < 10) {
            binding.phoneTextInput.error = "Введите корректный номер телефона"
            isValid = false
        } else {
            binding.phoneTextInput.error = null
        }

        // Проверка email (опционально, но если введен - проверяем формат)
        val email = binding.emailEditText.text.toString().trim()
        if (email.isNotEmpty() && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.emailTextInput.error = "Введите корректный email"
            isValid = false
        } else {
            binding.emailTextInput.error = null
        }

        return isValid
    }

    private fun createOrder() {
        val cartItems = repository.getCartItems()
        val totalPrice = repository.getTotalPrice()

        val order = Order(
            customerName = binding.nameEditText.text.toString().trim(),
            customerPhone = binding.phoneEditText.text.toString().trim(),
            customerEmail = binding.emailEditText.text.toString().trim(),
            deliveryAddress = binding.addressEditText.text.toString().trim(),
            items = cartItems,
            totalPrice = totalPrice,
            notes = binding.notesEditText.text.toString().trim()
        )

        val isSuccess = repository.createOrder(order)

        if (isSuccess) {
            // Очищаем корзину после успешного оформления
            repository.clearCart()

            // Получаем последний заказ чтобы узнать его номер
            val allOrders = repository.getAllOrders()
            val lastOrder = allOrders.lastOrNull()
            val orderNumber = lastOrder?.orderNumber ?: "ORDER-${System.currentTimeMillis() % 100000}"

            // Показываем сообщение об успехе
            Toast.makeText(
                requireContext(),
                "Заказ оформлен успешно! Номер заказа: $orderNumber",
                Toast.LENGTH_LONG
            ).show()

            // Переходим на экран подтверждения через Bundle
            val bundle = Bundle().apply {
                putString("orderNumber", orderNumber)
            }
            findNavController().navigate(R.id.orderSuccessFragment, bundle)
        } else {
            Toast.makeText(
                requireContext(),
                "Ошибка при оформлении заказа. Попробуйте еще раз.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}