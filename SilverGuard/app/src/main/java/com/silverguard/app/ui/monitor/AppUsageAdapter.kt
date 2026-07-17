package com.silverguard.app.ui.monitor

import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.silverguard.app.core.formatDurationMs
import com.silverguard.app.data.local.AppUsageEntity
import com.silverguard.app.databinding.ItemAppUsageBinding

class AppUsageAdapter : ListAdapter<AppUsageEntity, AppUsageAdapter.ViewHolder>(DiffCallback) {

    private var appIconLoader: ((String, (Drawable?) -> Unit) -> Unit)? = null

    fun setAppIconLoader(loader: (String, (Drawable?) -> Unit) -> Unit) {
        appIconLoader = loader
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAppUsageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(
        private val binding: ItemAppUsageBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(entity: AppUsageEntity) {
            binding.tvAppName.text = entity.appName
            binding.tvUsageTime.text = entity.totalTimeInForeground.formatDurationMs()

            appIconLoader?.let { loader ->
                loader(entity.packageName) { drawable ->
                    drawable?.let { binding.ivAppIcon.setImageDrawable(it) }
                }
            }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<AppUsageEntity>() {
        override fun areItemsTheSame(oldItem: AppUsageEntity, newItem: AppUsageEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: AppUsageEntity, newItem: AppUsageEntity): Boolean {
            return oldItem == newItem
        }
    }
}
