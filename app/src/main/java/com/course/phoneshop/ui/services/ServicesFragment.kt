package com.course.phoneshop.ui.services

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.course.phoneshop.R
import com.course.phoneshop.data.ShopRepository
import com.course.phoneshop.databinding.FragmentServicesBinding

class ServicesFragment : Fragment() {

    private var _binding: FragmentServicesBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: ShopRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentServicesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = ShopRepository(requireContext())
        val services = repository.getAllServices()

        val adapter = ServiceAdapter { service ->
            // Переход к деталям услуги
            val bundle = Bundle().apply {
                putInt("serviceId", service.id)
            }
            findNavController().navigate(R.id.serviceDetailFragment, bundle)
        }

        binding.servicesRecyclerView.adapter = adapter
        binding.servicesRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        adapter.submitList(services)

        // Кнопка назад
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        binding.toolbar.title = "Услуги"

        println("Загружено услуг: ${services.size}")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}