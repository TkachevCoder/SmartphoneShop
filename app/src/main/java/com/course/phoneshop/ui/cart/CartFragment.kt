package com.course.phoneshop.ui.cart

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.course.phoneshop.R
import com.course.phoneshop.data.ShopRepository
import com.course.phoneshop.databinding.FragmentCartBinding

class CartFragment : Fragment() {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: ShopRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = ShopRepository(requireContext())
        updateCartUI()

        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        binding.checkoutButton.setOnClickListener {
            // Проверяем, есть ли товары в корзине
            if (repository.getCartItems().isNotEmpty()) {
                // Переходим к оформлению заказа
                findNavController().navigate(R.id.checkoutFragment)
            } else {
                Toast.makeText(
                    requireContext(),
                    "Корзина пуста. Добавьте товары для оформления заказа.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        binding.clearCartButton.setOnClickListener {
            repository.clearCart()
            updateCartUI()
            Toast.makeText(
                requireContext(),
                "Корзина очищена",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun updateCartUI() {
        val cartItems = repository.getCartItems()
        val totalPrice = repository.getTotalPrice()

        val adapter = CartAdapter(
            onQuantityChange = { itemId, newQuantity ->
                repository.updateQuantity(itemId, newQuantity)
                updateCartUI()
            },
            onRemoveItem = { itemId ->
                repository.removeFromCart(itemId)
                updateCartUI()
            }
        )

        binding.cartRecyclerView.adapter = adapter
        binding.cartRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        adapter.submitList(cartItems)

        // Обновляем итоговую сумму
        binding.totalPrice.text = "Итого: ${String.format("%.2f", totalPrice)} руб."

        // Показываем/скрываем сообщение о пустой корзине
        if (cartItems.isEmpty()) {
            binding.emptyCartMessage.visibility = View.VISIBLE
            binding.cartRecyclerView.visibility = View.GONE
            binding.checkoutButton.visibility = View.GONE
            binding.clearCartButton.visibility = View.GONE
            binding.totalPrice.visibility = View.GONE
        } else {
            binding.emptyCartMessage.visibility = View.GONE
            binding.cartRecyclerView.visibility = View.VISIBLE
            binding.checkoutButton.visibility = View.VISIBLE
            binding.clearCartButton.visibility = View.VISIBLE
            binding.totalPrice.visibility = View.VISIBLE
        }

        println("В корзине: ${repository.getTotalItems()} товаров")
    }

    override fun onResume() {
        super.onResume()
        // Обновляем UI при возвращении на фрагмент
        updateCartUI()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}