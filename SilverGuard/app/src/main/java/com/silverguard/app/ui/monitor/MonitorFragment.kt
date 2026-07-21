package com.silverguard.app.ui.monitor

import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.silverguard.app.R
import com.silverguard.app.SilverGuardApp
import com.silverguard.app.core.formatDurationMs
import com.silverguard.app.core.hasUsageStatsPermission
import com.silverguard.app.core.openUsageStatsSettings
import com.silverguard.app.data.repository.AppUsageRepository
import com.silverguard.app.data.repository.UserConfigRepository
import com.silverguard.app.databinding.FragmentMonitorBinding
import kotlinx.coroutines.launch

class MonitorFragment : Fragment() {

    private var _binding: FragmentMonitorBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MonitorViewModel by lazy {
        val app = requireActivity().application as SilverGuardApp
        MonitorViewModel(
            AppUsageRepository(
                app.database.appUsageDao(),
                app.database.dailyUsageSummaryDao()
            ),
            UserConfigRepository(app.database.userConfigDao())
        )
    }

    private val appUsageAdapter = AppUsageAdapter()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMonitorBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupRefreshLayout()
        setupPermissionCard()
        observeData()

        binding.btnRefresh.setOnClickListener {
            refreshData()
        }
    }

    private fun setupRecyclerView() {
        appUsageAdapter.setAppIconLoader { packageName, callback ->
            try {
                val drawable = requireContext().packageManager
                    .getApplicationIcon(packageName)
                callback(drawable)
            } catch (e: PackageManager.NameNotFoundException) {
                callback(null)
            }
        }
        binding.rvAppUsage.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = appUsageAdapter
        }
    }

    private fun setupRefreshLayout() {
        binding.swipeRefreshLayout.setColorSchemeColors(
            resources.getColor(R.color.primary, null)
        )
        binding.swipeRefreshLayout.setOnRefreshListener {
            refreshData()
        }
    }

    private fun setupPermissionCard() {
        binding.btnGrantPermission.setOnClickListener {
            requireContext().openUsageStatsSettings()
        }
    }

    private fun refreshData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.refreshData()
            binding.swipeRefreshLayout.isRefreshing = false
        }
    }

    private fun checkPermission() {
        val hasPermission = requireContext().hasUsageStatsPermission()
        binding.cardPermissionPrompt.visibility = if (hasPermission) View.GONE else View.VISIBLE
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.todayTotalMs.collect { totalMs ->
                val total = totalMs ?: 0L
                binding.tvTodayUsage.text = total.formatDurationMs()

                val limitSeconds = viewModel.dailyLimitMinutes.value * 60L
                val ratio = if (limitSeconds > 0) (total / 1000).toFloat() / limitSeconds else 0f
                when {
                    ratio < 0.5f -> {
                        binding.tvStatusLabel.text = getString(R.string.monitor_status_safe)
                        binding.tvStatusLabel.setTextColor(
                            resources.getColor(R.color.status_safe, null)
                        )
                        binding.tvTodayUsage.setTextColor(
                            resources.getColor(R.color.status_safe, null)
                        )
                    }
                    ratio < 0.8f -> {
                        binding.tvStatusLabel.text = getString(R.string.monitor_status_warning)
                        binding.tvStatusLabel.setTextColor(
                            resources.getColor(R.color.status_warning, null)
                        )
                        binding.tvTodayUsage.setTextColor(
                            resources.getColor(R.color.status_warning, null)
                        )
                    }
                    else -> {
                        binding.tvStatusLabel.text = getString(R.string.monitor_status_danger)
                        binding.tvStatusLabel.setTextColor(
                            resources.getColor(R.color.status_danger, null)
                        )
                        binding.tvTodayUsage.setTextColor(
                            resources.getColor(R.color.status_danger, null)
                        )
                    }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.todayUsageList.collect { list ->
                appUsageAdapter.submitList(list)
                binding.tvNoData.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                binding.rvAppUsage.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
            }
        }
    }

    override fun onResume() {
        super.onResume()
        checkPermission()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
