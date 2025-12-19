package com.course.phoneshop.ui.products

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.course.phoneshop.data.ShopRepository
import com.course.phoneshop.databinding.FragmentProductDetailBinding

class ProductDetailFragment : Fragment() {

    private var _binding: FragmentProductDetailBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: ShopRepository
    private var currentProduct: com.course.phoneshop.data.models.Product? = null // Добавляем переменную

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProductDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = ShopRepository(requireContext())

        val productId = arguments?.getInt("productId") ?: 1
        currentProduct = repository.getProductById(productId) // Сохраняем в переменную

        currentProduct?.let { product ->
            binding.productName.text = product.name
            binding.productPrice.text = "Цена: ${product.price} руб."
            binding.productDescription.text = product.description
            binding.productImage.setImageResource(product.imageResId)
            binding.productCategory.text = "Категория: ${getCategoryName(product.categoryId)}"
            binding.productId.text = "ID товара: ${product.id}"

            // Обработчик кнопки добавления в корзину
            binding.addToCartButton.setOnClickListener {
                // Используем переменную product, а не it
                repository.addProductToCart(product)

                android.widget.Toast.makeText(
                    requireContext(),
                    "Товар '${product.name}' добавлен в корзину!",
                    android.widget.Toast.LENGTH_SHORT
                ).show()

                println("DEBUG: Товар '${product.name}' добавлен в корзину")
            }
        }

        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        binding.toolbar.title = "Детали товара"
    }

    private fun getCategoryName(categoryId: Int): String {
        return when (categoryId) {
            1 -> "Смартфоны"
            2 -> "Аксессуары"
            else -> "Другое"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}