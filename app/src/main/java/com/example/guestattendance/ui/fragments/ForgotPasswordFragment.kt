package com.example.guestattendance.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.guestattendance.R
import com.example.guestattendance.databinding.FragmentForgotPasswordBinding
import com.example.guestattendance.viewmodel.AuthViewModel

class ForgotPasswordFragment : Fragment() {
    private var _binding: FragmentForgotPasswordBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentForgotPasswordBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupObservers()
        setupClickListeners()
    }

    private fun setupObservers() {
        authViewModel.forgotPasswordResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess { response ->
                Toast.makeText(
                    requireContext(),
                    response.message ?: "Reset instructions sent to your email",
                    Toast.LENGTH_LONG
                ).show()
                findNavController().navigate(R.id.action_forgotPasswordFragment_to_loginFragment)
            }.onFailure { exception ->
                Toast.makeText(
                    requireContext(),
                    "Failed: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        authViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.resetButton.isEnabled = !isLoading
        }
    }

    private fun setupClickListeners() {
        binding.resetButton.setOnClickListener {
            val email = binding.emailEditText.text.toString().trim()

            if (validateEmail(email)) {
                authViewModel.forgotPassword(email)
            }
        }

        binding.backToLoginText.setOnClickListener {
            findNavController().navigate(R.id.action_forgotPasswordFragment_to_loginFragment)
        }
    }

    private fun validateEmail(email: String): Boolean {
        if (email.isEmpty()) {
            binding.emailEditText.error = "Email is required"
            return false
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.emailEditText.error = "Please enter a valid email address"
            return false
        }

        return true
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}