package com.course.phoneshop.ui.categories

import android.os.Bundle
import android.view.*
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.course.phoneshop.R
import com.course.phoneshop.data.ShopRepository
import com.course.phoneshop.data.models.Category
import com.course.phoneshop.data.models.Product
import com.course.phoneshop.data.models.Service
import com.course.phoneshop.databinding.FragmentCategoriesBinding

class CategoriesFragment : Fragment() {

    private var _binding: FragmentCategoriesBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: ShopRepository
    private lateinit var categoriesAdapter: CategoryAdapter

    // Данные для поиска
    private val allProducts = mutableListOf<Product>()
    private val allServices = mutableListOf<Service>()
    private var isSearchMode = false
    private lateinit var searchAdapter: SearchAdapter
    private val allSearchItems = mutableListOf<SearchResultItem>() // Все элементы для поиска

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCategoriesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = ShopRepository(requireContext())
        setupSearchAdapter()
        setupRecyclerView()
        setupSearchView()
        loadAllData()
        setupSortingButtons() // Добавляем кнопки сортировки
    }

    private fun setupSearchAdapter() {
        searchAdapter = SearchAdapter(
            onItemClick = { resultItem ->
                when (resultItem) {
                    is SearchResultItem.ProductItem -> {
                        val bundle = Bundle().apply {
                            putInt("productId", resultItem.product.id)
                        }
                        findNavController().navigate(R.id.productDetailFragment, bundle)
                    }
                    is SearchResultItem.ServiceItem -> {
                        val bundle = Bundle().apply {
                            putInt("serviceId", resultItem.service.id)
                        }
                        findNavController().navigate(R.id.serviceDetailFragment, bundle)
                    }
                }
            },
            onItemLongClick = { resultItem ->
                // Реальная обработка долгого нажатия
                showSearchItemContextMenu(resultItem)
                true
            }
        )
    }

    private fun setupRecyclerView() {
        val categories = repository.getCategories()

        categoriesAdapter = CategoryAdapter { category ->
            when (category.id) {
                3 -> findNavController().navigate(R.id.servicesFragment)
                else -> {
                    val bundle = Bundle().apply {
                        putInt("categoryId", category.id)
                    }
                    findNavController().navigate(R.id.productsFragment, bundle)
                }
            }
        }

        binding.categoriesRecyclerView.apply {
            adapter = categoriesAdapter
            layoutManager = GridLayoutManager(requireContext(), 2)
        }

        categoriesAdapter.submitList(categories)
    }

    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                if (!newText.isNullOrEmpty()) {
                    performSearch(newText)
                    isSearchMode = true
                    showSearchUI() // Показываем UI для поиска
                } else {
                    showCategories()
                    isSearchMode = false
                    hideSearchUI() // Скрываем UI для поиска
                }
                return true
            }
        })

        binding.searchView.setOnCloseListener {
            showCategories()
            isSearchMode = false
            hideSearchUI()
            false
        }
    }

    private fun setupSortingButtons() {
        // Добавьте эти кнопки в ваш layout файл fragment_categories.xml
        binding.btnSortByName.setOnClickListener {
            if (isSearchMode) {
                searchAdapter.sortByName(true) // Сортировка по имени А-Я
                updateSearchStats()
            }
        }

        binding.btnSortByNameDesc.setOnClickListener {
            if (isSearchMode) {
                searchAdapter.sortByName(false) // Сортировка по имени Я-А
                updateSearchStats()
            }
        }

        binding.btnSortByPrice.setOnClickListener {
            if (isSearchMode) {
                searchAdapter.sortByPrice(true) // Сортировка по цене (дешевые first)
                updateSearchStats()
            }
        }

        binding.btnSortByPriceDesc.setOnClickListener {
            if (isSearchMode) {
                searchAdapter.sortByPrice(false) // Сортировка по цене (дорогие first)
                updateSearchStats()
            }
        }

        binding.btnShowStats.setOnClickListener {
            if (isSearchMode) {
                showSearchStats()
            }
        }
    }

    private fun loadAllData() {
        // Загружаем все товары из всех категорий
        allProducts.clear()
        val categories = repository.getCategories()
        categories.forEach { category ->
            if (category.id != 3) {
                val products = repository.getProductsByCategory(category.id)
                allProducts.addAll(products)
            }
        }

        // Загружаем все услуги
        allServices.clear()
        allServices.addAll(repository.getAllServices())

        // Заполняем общий список для поиска
        allSearchItems.clear()
        allSearchItems.addAll(allProducts.map { SearchResultItem.ProductItem(it) })
        allSearchItems.addAll(allServices.map { SearchResultItem.ServiceItem(it) })

        println("DEBUG: Загружено ${allProducts.size} товаров и ${allServices.size} услуг для поиска")
    }

    private fun performSearch(query: String) {
        val searchQuery = query.lowercase().trim()

        if (searchQuery.length < 2) {
            showCategories()
            return
        }

        // Используем встроенную фильтрацию адаптера
        searchAdapter.filterItems(searchQuery, allSearchItems)
        binding.categoriesRecyclerView.adapter = searchAdapter

        // Показываем статистику
        updateSearchStats()
    }

    private fun showSearchUI() {
        // Показываем кнопки сортировки когда активен поиск
        binding.sortingButtonsGroup.visibility = View.VISIBLE
        binding.searchStatsText.visibility = View.VISIBLE
    }

    private fun hideSearchUI() {
        // Скрываем кнопки сортировки когда поиск не активен
        binding.sortingButtonsGroup.visibility = View.GONE
        binding.searchStatsText.visibility = View.GONE
    }

    private fun updateSearchStats() {
        val (productCount, serviceCount) = searchAdapter.getStats()
        val totalCount = productCount + serviceCount
        binding.searchStatsText.text = "Найдено: $totalCount (Товары: $productCount, Услуги: $serviceCount)"

        println("DEBUG: Статистика - Товары: $productCount, Услуги: $serviceCount")
    }

    private fun showSearchStats() {
        val (productCount, serviceCount) = searchAdapter.getStats()
        val totalCount = productCount + serviceCount

        // Показываем диалог или Toast со статистикой
        android.widget.Toast.makeText(
            requireContext(),
            "Всего найдено: $totalCount\nТовары: $productCount\nУслуги: $serviceCount",
            android.widget.Toast.LENGTH_LONG
        ).show()
    }

    private fun showSearchResults(results: List<SearchResultItem>) {
        binding.categoriesRecyclerView.adapter = searchAdapter
        searchAdapter.submitList(results)
        updateSearchStats()
    }

    private fun showCategories() {
        binding.categoriesRecyclerView.adapter = categoriesAdapter
        val categories = repository.getCategories()
        categoriesAdapter.submitList(categories)
        hideSearchUI()
    }

    private fun showNoResults() {
        binding.categoriesRecyclerView.adapter = searchAdapter
        searchAdapter.submitList(emptyList())
        binding.searchStatsText.text = "Ничего не найдено"
    }

    private fun showSearchItemContextMenu(item: SearchResultItem) {
        // Реальная реализация контекстного меню
        val actions = arrayOf("Добавить в избранное", "Поделиться", "Скопировать название")

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Действия с ${item.type.lowercase()}")
            .setItems(actions) { dialog, which ->
                when (which) {
                    0 -> addToFavorites(item)
                    1 -> shareItem(item)
                    2 -> copyItemName(item)
                }
            }
            .show()
    }

    private fun addToFavorites(item: SearchResultItem) {
        android.widget.Toast.makeText(
            requireContext(),
            "Добавлено в избранное: ${item.name}",
            android.widget.Toast.LENGTH_SHORT
        ).show()
    }

    private fun shareItem(item: SearchResultItem) {
        val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(android.content.Intent.EXTRA_TEXT, "Посмотрите ${item.type.lowercase()}: ${item.name} - ${item.price} руб.")
        }
        startActivity(android.content.Intent.createChooser(shareIntent, "Поделиться"))
    }

    private fun copyItemName(item: SearchResultItem) {
        val clipboard = requireContext().getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
        val clip = android.content.ClipData.newPlainText("Название", item.name)
        clipboard.setPrimaryClip(clip)

        android.widget.Toast.makeText(
            requireContext(),
            "Название скопировано",
            android.widget.Toast.LENGTH_SHORT
        ).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}