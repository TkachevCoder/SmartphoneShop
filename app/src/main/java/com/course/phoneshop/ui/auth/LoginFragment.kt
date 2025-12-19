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
import com.course.phoneshop.databinding.FragmentLoginBinding

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: ShopRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = ShopRepository(requireContext())
        setupUI()
        setupListeners()
    }

    private fun setupUI() {
        // Если пользователь уже авторизован, показываем его имя
        val currentUser = repository.getCurrentUser()
        if (currentUser != null) {
            binding.welcomeText.text = "Добро пожаловать, ${currentUser.name}!"
            // Скрываем форму входа и показываем кнопку выхода
            binding.loginButton.visibility = View.GONE
            binding.registerButton.visibility = View.GONE
            binding.skipButton.text = "Выйти"
            binding.skipButton.setOnClickListener {
                repository.logout()
                setupUI() // Перерисовываем UI
            }
        } else {
            binding.welcomeText.text = "Добро пожаловать!"
            binding.loginButton.visibility = View.VISIBLE
            binding.registerButton.visibility = View.VISIBLE
            binding.skipButton.text = "Продолжить без регистрации"
            binding.skipButton.setOnClickListener {
                findNavController().navigate(R.id.categoriesFragment)
            }
        }
    }

    private fun setupListeners() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        binding.loginButton.setOnClickListener {
            if (validateLoginForm()) {
                performLogin()
            }
        }

        binding.registerButton.setOnClickListener {
            // Переход к регистрации
            findNavController().navigate(R.id.registerFragment)
        }

        binding.skipButton.setOnClickListener {
            // Пропуск авторизации
            findNavController().navigate(R.id.categoriesFragment)
        }

        // Тестовые данные для быстрого входа
        binding.testLoginButton.setOnClickListener {
            binding.emailEditText.setText("test@example.com")
            binding.passwordEditText.setText("password123")
        }
    }

    private fun validateLoginForm(): Boolean {
        var isValid = true

        // Проверка email
        val email = binding.emailEditText.text.toString().trim()
        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.emailTextInput.error = "Введите корректный email"
            isValid = false
        } else {
            binding.emailTextInput.error = null
        }

        // Проверка пароля
        val password = binding.passwordEditText.text.toString().trim()
        if (password.length < 6) {
            binding.passwordTextInput.error = "Пароль должен быть не менее 6 символов"
            isValid = false
        } else {
            binding.passwordTextInput.error = null
        }

        return isValid
    }

    private fun performLogin() {
        val email = binding.emailEditText.text.toString().trim()
        val password = binding.passwordEditText.text.toString().trim()

        binding.progressBar.visibility = View.VISIBLE
        binding.loginButton.isEnabled = false

        // Имитация загрузки (в реальном приложении - сетевой запрос)
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            val user = repository.login(email, password)

            binding.progressBar.visibility = View.GONE
            binding.loginButton.isEnabled = true

            if (user != null) {
                Toast.makeText(
                    requireContext(),
                    "Добро пожаловать, ${user.name}!",
                    Toast.LENGTH_SHORT
                ).show()

                // Переход на главный экран
                findNavController().navigate(R.id.categoriesFragment)
            } else {
                Toast.makeText(
                    requireContext(),
                    "Неверный email или пароль",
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