package com.course.phoneshop.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.course.phoneshop.R
import com.course.phoneshop.data.ShopRepository
import com.course.phoneshop.databinding.FragmentProfileBinding

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: ShopRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = ShopRepository(requireContext())
        loadUserData()
        setupListeners()
    }

    private fun loadUserData() {
        val currentUser = repository.getCurrentUser()

        if (currentUser != null) {
            binding.nameText.text = currentUser.name
            binding.emailText.text = currentUser.email
            binding.phoneText.text = currentUser.phone

            // Форматируем дату регистрации
            val registrationDate = android.text.format.DateFormat.format(
                "dd.MM.yyyy",
                java.util.Date(currentUser.registrationDate)
            )
            binding.registrationDateText.text = "Дата регистрации: $registrationDate"

            // Показываем количество заказов пользователя
            val ordersCount = repository.getOrdersCount()
            binding.ordersCountText.text = "Заказов: $ordersCount"

            // Показываем профиль, скрываем форму входа
            binding.loginContainer.visibility = View.GONE
            binding.profileContainer.visibility = View.VISIBLE

            println("DEBUG: Загружен профиль пользователя ${currentUser.name}, заказов: $ordersCount")
        } else {
            // Показываем форму входа, скрываем профиль
            binding.loginContainer.visibility = View.VISIBLE
            binding.profileContainer.visibility = View.GONE
            println("DEBUG: Пользователь не авторизован")
        }
    }

    private fun setupListeners() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        // Кнопки для неавторизованных пользователей
        binding.loginButton.setOnClickListener {
            findNavController().navigate(R.id.loginFragment)
        }

        binding.registerButton.setOnClickListener {
            findNavController().navigate(R.id.registerFragment)
        }



        binding.logoutButton.setOnClickListener {
            repository.logout()
            Toast.makeText(
                requireContext(),
                "Вы успешно вышли из системы",
                Toast.LENGTH_SHORT
            ).show()
            loadUserData() // Обновляем UI
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}