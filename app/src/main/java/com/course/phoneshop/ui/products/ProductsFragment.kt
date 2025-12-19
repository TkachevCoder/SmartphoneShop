package com.course.phoneshop.ui.products

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.course.phoneshop.R  // ← ДОБАВЬ ЭТОТ ИМПОРТ
import com.course.phoneshop.data.ShopRepository
import com.course.phoneshop.databinding.FragmentProductsBinding

class ProductsFragment : Fragment() {

    private var _binding: FragmentProductsBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: ShopRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProductsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = ShopRepository(requireContext())

        val categoryId = arguments?.getInt("categoryId") ?: 1
        val products = repository.getProductsByCategory(categoryId)

        val adapter = ProductAdapter { product ->
            // Переход к деталям товара
            val bundle = Bundle().apply {
                putInt("productId", product.id)
            }
            findNavController().navigate(R.id.productDetailFragment, bundle)
        }

        binding.productsRecyclerView.adapter = adapter
        binding.productsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        adapter.submitList(products)

        val categoryName = when (categoryId) {
            1 -> "Смартфоны"
            2 -> "Аксессуары"
            else -> "Товары"
        }
        binding.toolbar.title = categoryName

        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        println("Загружено товаров: ${products.size} для категории '$categoryName'")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}