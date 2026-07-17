package com.silverguard.app.ui.monitor

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.silverguard.app.core.hasUsageStatsPermission
import com.silverguard.app.core.openUsageStatsSettings
import com.silverguard.app.databinding.FragmentPermissionGuideBinding

class PermissionGuideFragment : Fragment() {

    private var _binding: FragmentPermissionGuideBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPermissionGuideBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnGoToSettings.setOnClickListener {
            requireContext().openUsageStatsSettings()
        }
    }

    override fun onResume() {
        super.onResume()
        updatePermissionState()
    }

    private fun updatePermissionState() {
        val hasPermission = requireContext().hasUsageStatsPermission()
        if (hasPermission) {
            binding.layoutPermissionGuide.visibility = View.GONE
            binding.layoutPermissionGranted.visibility = View.VISIBLE
        } else {
            binding.layoutPermissionGuide.visibility = View.VISIBLE
            binding.layoutPermissionGranted.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
