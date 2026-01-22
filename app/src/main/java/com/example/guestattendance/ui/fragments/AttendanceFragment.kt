package com.example.guestattendance.ui.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.guestattendance.R
import com.example.guestattendance.databinding.FragmentAttendanceBinding
import com.example.guestattendance.databinding.DialogCheckInBinding
import com.example.guestattendance.model.AttendanceRecord
import com.example.guestattendance.model.Guest
import com.example.guestattendance.viewmodel.AttendanceViewModel
import com.example.guestattendance.databinding.DialogBulkCheckInBinding
import com.example.guestattendance.model.BulkCheckInResponse

class AttendanceFragment : Fragment() {
    private var _binding: FragmentAttendanceBinding? = null
    private val binding get() = _binding!!
    private val attendanceViewModel: AttendanceViewModel by viewModels()

    private lateinit var attendanceAdapter: AttendanceAdapter
    private var guestsList: List<Guest> = emptyList()

    companion object {
        private const val TAG = "AttendanceFragment"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAttendanceBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        Log.d(TAG, "AttendanceFragment created")
        setupRecyclerView()
        setupObservers()
        setupClickListeners()
        loadData()
    }

    private fun setupRecyclerView() {
        attendanceAdapter = AttendanceAdapter { attendanceRecord ->
            if (attendanceRecord.canCheckOut) {
                showCheckOutConfirmation(attendanceRecord)
            }
        }

        binding.attendanceRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = attendanceAdapter
        }
    }

    private fun setupObservers() {
        attendanceViewModel.guests.observe(viewLifecycleOwner) { result ->
            result.onSuccess { guests ->
                guestsList = guests
                Log.d(TAG, "Loaded ${guests.size} ")
            }.onFailure { exception ->
                Log.e(TAG, "Failed to load learners: ${exception.message}")
            }
        }

        attendanceViewModel.attendanceRecords.observe(viewLifecycleOwner) { result ->
            binding.swipeRefresh.isRefreshing = false
            binding.progressBar.visibility = View.GONE

            result.onSuccess { records ->
                Log.d(TAG, "Loaded ${records.size} attendance records")
                if (records.isNotEmpty()) {
                    binding.attendanceRecyclerView.visibility = View.VISIBLE
                    binding.emptyState.visibility = View.GONE
                    attendanceAdapter.submitList(records)
                } else {
                    binding.attendanceRecyclerView.visibility = View.GONE
                    binding.emptyState.visibility = View.VISIBLE
                }
            }.onFailure { exception ->
                Log.e(TAG, "Failed to load attendance: ${exception.message}")
                binding.attendanceRecyclerView.visibility = View.GONE
                binding.emptyState.visibility = View.VISIBLE
                Toast.makeText(
                    requireContext(),
                    "Failed to load attendance: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        attendanceViewModel.checkInResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess { response ->
                Toast.makeText(
                    requireContext(),
                    response.message,
                    Toast.LENGTH_LONG
                ).show()
                loadAttendanceData() // Refresh the list
            }.onFailure { exception ->
                Toast.makeText(
                    requireContext(),
                    "Check-in failed: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        attendanceViewModel.checkOutResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess { response ->
                Toast.makeText(
                    requireContext(),
                    response.message,
                    Toast.LENGTH_LONG
                ).show()
                loadAttendanceData() // Refresh the list
            }.onFailure { exception ->
                Toast.makeText(
                    requireContext(),
                    "Check-out failed: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        attendanceViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            if (!binding.swipeRefresh.isRefreshing) {
                binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            }
        }

        // In setupObservers() method, add the bulk check-in observer:
        attendanceViewModel.bulkCheckInResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess { response ->
                Toast.makeText(
                    requireContext(),
                    "${response.message} - ${response.checkedInCount} learner(s) checked in",
                    Toast.LENGTH_LONG
                ).show()
                loadAttendanceData() // Refresh the list
            }.onFailure { exception ->
                Toast.makeText(
                    requireContext(),
                    "Bulk check-in failed: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun setupClickListeners() {
        binding.swipeRefresh.setOnRefreshListener {
            loadData()
        }

        binding.checkInButton.setOnClickListener {
            showCheckInDialog()
        }

        binding.filterButton.setOnClickListener {
            toggleFiltersVisibility()
        }

        binding.applyFiltersButton.setOnClickListener {
            applyFilters()
        }

        binding.clearFiltersButton.setOnClickListener {
            clearFilters()
        }

        // Setup text watchers for real-time filtering
        binding.guestFilterEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                applyFilters()
            }
        })

        // In setupClickListeners() method, add:
        binding.bulkCheckInButton.setOnClickListener {
            showBulkCheckInDialog()
        }
    }

    private fun loadData() {
        attendanceViewModel.loadGuests()
        loadAttendanceData()
    }

    private fun loadAttendanceData() {
        val filters = attendanceViewModel.filters.value
        attendanceViewModel.loadAttendance(filters?.date, filters?.guest, filters?.status)
    }

    private fun showCheckInDialog() {
        val dialogBinding = DialogCheckInBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Check In Learner")
            .setView(dialogBinding.root)
            .setPositiveButton("Check In", null) // We'll override this later
            .setNegativeButton("Cancel", null)
            .create()

        // Setup guest spinner
        val guestNames = guestsList.map { it.name }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, guestNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        dialogBinding.guestSpinner.adapter = adapter

        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            positiveButton.setOnClickListener {
                val selectedPosition = dialogBinding.guestSpinner.selectedItemPosition
                if (selectedPosition >= 0) {
                    val selectedGuest = guestsList[selectedPosition]
                    val purpose = dialogBinding.purposeEditText.text.toString().trim()

                    attendanceViewModel.checkInGuest(selectedGuest.id, purpose)
                    dialog.dismiss()
                } else {
                    Toast.makeText(requireContext(), "Please select a learner", Toast.LENGTH_SHORT).show()
                }
            }
        }

        dialog.show()
    }

    private fun showCheckOutConfirmation(attendanceRecord: AttendanceRecord) {
        AlertDialog.Builder(requireContext())
            .setTitle("Check Out Learner")
            .setMessage("Check out ${attendanceRecord.guestName}?")
            .setPositiveButton("Check Out") { _, _ ->
                attendanceViewModel.checkOutGuest(attendanceRecord.id)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun toggleFiltersVisibility() {
        val isVisible = binding.filtersCard.visibility == View.VISIBLE
        binding.filtersCard.visibility = if (isVisible) View.GONE else View.VISIBLE
    }

    private fun applyFilters() {
        val date = if (binding.dateFilterEditText.text.isNullOrEmpty()) null else binding.dateFilterEditText.text.toString()
        val guest = if (binding.guestFilterEditText.text.isNullOrEmpty()) null else binding.guestFilterEditText.text.toString()
        val status = when (binding.statusFilterSpinner.selectedItemPosition) {
            1 -> "active"
            2 -> "completed"
            else -> null
        }

        attendanceViewModel.updateFilters(date, guest, status)
    }

    private fun clearFilters() {
        binding.dateFilterEditText.text?.clear()
        binding.guestFilterEditText.text?.clear()
        binding.statusFilterSpinner.setSelection(0)
        attendanceViewModel.updateFilters()
    }

    // Add this method to AttendanceFragment.kt
    private fun showBulkCheckInDialog() {
        val dialogBinding = DialogBulkCheckInBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Bulk Check In Learners")
            .setView(dialogBinding.root)
            .setPositiveButton("Check In Selected", null) // We'll override this later
            .setNegativeButton("Cancel", null)
            .create()

        // Setup guests recycler view
        val guestAdapter = GuestSelectionAdapter()
        dialogBinding.guestsRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = guestAdapter
        }

        // Submit the current guests list to the adapter
        guestAdapter.submitList(guestsList)

        // Setup button listeners
        dialogBinding.selectAllButton.setOnClickListener {
            guestAdapter.selectAll()
            updateSelectedCount(dialogBinding.selectedCountText, guestAdapter.getSelectedGuestIds().size)
        }

        dialogBinding.deselectAllButton.setOnClickListener {
            guestAdapter.deselectAll()
            updateSelectedCount(dialogBinding.selectedCountText, guestAdapter.getSelectedGuestIds().size)
        }

        // Update selected count initially
        updateSelectedCount(dialogBinding.selectedCountText, guestAdapter.getSelectedGuestIds().size)

        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            positiveButton.setOnClickListener {
                val selectedGuestIds = guestAdapter.getSelectedGuestIds()
                val purpose = dialogBinding.purposeEditText.text.toString().trim()

                if (selectedGuestIds.isEmpty()) {
                    Toast.makeText(requireContext(), "Please select at least one learner", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                attendanceViewModel.bulkCheckIn(selectedGuestIds, purpose)
                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun updateSelectedCount(textView: TextView, count: Int) {
        textView.text = "$count learner(s) selected"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}