package com.silverguard.app.ui.settings

import android.app.AlertDialog
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.silverguard.app.R
import com.silverguard.app.databinding.FragmentPairingBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

data class PairedChild(
    val id: String,
    val name: String,
    val lastSyncTime: Long
)

class PairingFragment : Fragment() {

    private var _binding: FragmentPairingBinding? = null
    private val binding get() = _binding!!

    private lateinit var pairingPrefs: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPairingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        pairingPrefs = requireActivity().getSharedPreferences("pairing_data", 0)

        generateAndShowCode()

        binding.btnRefreshCode.setOnClickListener {
            generateAndShowCode()
        }

        renderPairedChildren()
    }

    private fun generateAndShowCode() {
        val code = Random.nextInt(100000, 999999).toString()
        pairingPrefs.edit()
            .putString("pairing_code", code)
            .putLong("pairing_code_time", System.currentTimeMillis())
            .apply()
        binding.tvPairingCode.text = code
    }

    private fun getPairedChildren(): List<PairedChild> {
        val childrenJson = pairingPrefs.getString("paired_children", "") ?: ""
        if (childrenJson.isBlank()) return emptyList()

        return childrenJson.split(";").mapNotNull { entry ->
            if (entry.isBlank()) return@mapNotNull null
            val parts = entry.split(",")
            if (parts.size >= 3) {
                PairedChild(
                    id = parts[0],
                    name = parts[1],
                    lastSyncTime = parts[2].toLongOrNull() ?: 0L
                )
            } else null
        }
    }

    private fun savePairedChildren(children: List<PairedChild>) {
        val joined = children.joinToString(";") { "${it.id},${it.name},${it.lastSyncTime}" }
        pairingPrefs.edit().putString("paired_children", joined).apply()
    }

    private fun renderPairedChildren() {
        val children = getPairedChildren()
        val container = binding.layoutChildrenList

        // Remove all child views except the "no children" text
        if (binding.tvNoChildren.parent == container) {
            container.removeView(binding.tvNoChildren)
        }
        // Remove previously added child views (tag them)
        val toRemove = (0 until container.childCount).mapNotNull { i ->
            val child = container.getChildAt(i)
            if (child.tag == "paired_child_entry") child else null
        }
        toRemove.forEach { container.removeView(it) }

        if (children.isEmpty()) {
            container.addView(binding.tvNoChildren)
            return
        }

        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

        for (child in children) {
            val entryView = layoutInflater.inflate(R.layout.item_paired_child, container, false)
            entryView.tag = "paired_child_entry"

            val tvName = entryView.findViewById<TextView>(R.id.tv_child_name)
            val tvSync = entryView.findViewById<TextView>(R.id.tv_last_sync)
            val btnRemove = entryView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btn_remove_child)

            tvName.text = child.name
            tvSync.text = getString(R.string.pairing_last_sync, dateFormat.format(Date(child.lastSyncTime)))

            btnRemove.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle(R.string.pairing_remove)
                    .setMessage(getString(R.string.pairing_remove_confirm, child.name))
                    .setPositiveButton(R.string.confirm) { _, _ ->
                        val updated = getPairedChildren().filter { it.id != child.id }
                        savePairedChildren(updated)
                        renderPairedChildren()
                    }
                    .setNegativeButton(R.string.cancel, null)
                    .show()
            }

            container.addView(entryView)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
