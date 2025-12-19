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
import com.course.phoneshop.data.models.User
import com.course.phoneshop.databinding.FragmentRegisterBinding

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: ShopRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = ShopRepository(requireContext())
        setupListeners()
    }

    private fun setupListeners() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        binding.registerButton.setOnClickListener {
            if (validateRegisterForm()) {
                performRegistration()
            }
        }

        binding.loginLink.setOnClickListener {
            // Возврат к авторизации
            findNavController().navigateUp()
        }
    }

    private fun validateRegisterForm(): Boolean {
        var isValid = true

        // Проверка имени
        val name = binding.nameEditText.text.toString().trim()
        if (name.length < 2) {
            binding.nameTextInput.error = "Введите имя (минимум 2 символа)"
            isValid = false
        } else {
            binding.nameTextInput.error = null
        }

        // Проверка email
        val email = binding.emailEditText.text.toString().trim()
        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.emailTextInput.error = "Введите корректный email"
            isValid = false
        } else {
            binding.emailTextInput.error = null
        }

        // Проверка телефона
        val phone = binding.phoneEditText.text.toString().trim()
        if (phone.length < 10) {
            binding.phoneTextInput.error = "Введите корректный номер телефона"
            isValid = false
        } else {
            binding.phoneTextInput.error = null
        }

        // Проверка пароля
        val password = binding.passwordEditText.text.toString().trim()
        if (password.length < 6) {
            binding.passwordTextInput.error = "Пароль должен быть не менее 6 символов"
            isValid = false
        } else {
            binding.passwordTextInput.error = null
        }

        // Проверка подтверждения пароля
        val confirmPassword = binding.confirmPasswordEditText.text.toString().trim()
        if (confirmPassword != password) {
            binding.confirmPasswordTextInput.error = "Пароли не совпадают"
            isValid = false
        } else {
            binding.confirmPasswordTextInput.error = null
        }

        // Проверка согласия с правилами
        if (!binding.termsCheckBox.isChecked) {
            Toast.makeText(
                requireContext(),
                "Необходимо согласиться с правилами",
                Toast.LENGTH_SHORT
            ).show()
            isValid = false
        }

        return isValid
    }

    private fun performRegistration() {
        val name = binding.nameEditText.text.toString().trim()
        val email = binding.emailEditText.text.toString().trim()
        val phone = binding.phoneEditText.text.toString().trim()
        val password = binding.passwordEditText.text.toString().trim()

        val newUser = User(
            email = email,
            password = password,
            name = name,
            phone = phone
        )

        binding.progressBar.visibility = View.VISIBLE
        binding.registerButton.isEnabled = false

        // Имитация загрузки
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            val isSuccess = repository.register(newUser)

            binding.progressBar.visibility = View.GONE
            binding.registerButton.isEnabled = true

            if (isSuccess) {
                Toast.makeText(
                    requireContext(),
                    "Регистрация успешна! Теперь выполните вход.",
                    Toast.LENGTH_SHORT
                ).show()

                // Возврат к авторизации
                findNavController().navigateUp()
            } else {
                Toast.makeText(
                    requireContext(),
                    "Пользователь с таким email уже существует",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }, 1000)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}