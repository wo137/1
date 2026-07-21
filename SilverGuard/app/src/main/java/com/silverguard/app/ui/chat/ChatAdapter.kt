package com.silverguard.app.ui.chat

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.silverguard.app.R
import com.silverguard.app.core.VoiceSpeaker
import com.silverguard.app.data.local.ChatMessageEntity
import com.silverguard.app.databinding.ItemChatAiMessageBinding
import com.silverguard.app.databinding.ItemChatUserMessageBinding

class ChatAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val messages = mutableListOf<ChatMessageEntity>()
    var voiceSpeaker: VoiceSpeaker? = null
    var onTtsClickListener: ((ChatMessageEntity) -> Unit)? = null

    private var currentlyPlayingId: Long = -1

    companion object {
        private const val VIEW_TYPE_USER = 1
        private const val VIEW_TYPE_AI = 2
    }

    fun submitList(newMessages: List<ChatMessageEntity>) {
        messages.clear()
        messages.addAll(newMessages)
        notifyDataSetChanged()
    }

    fun setPlayingMessageId(id: Long) {
        val oldId = currentlyPlayingId
        currentlyPlayingId = id
        if (oldId >= 0) {
            val oldPos = messages.indexOfFirst { it.id == oldId }
            if (oldPos >= 0) notifyItemChanged(oldPos)
        }
        if (id >= 0) {
            val newPos = messages.indexOfFirst { it.id == id }
            if (newPos >= 0) notifyItemChanged(newPos)
        }
    }

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].role == "user") VIEW_TYPE_USER else VIEW_TYPE_AI
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == VIEW_TYPE_USER) {
            UserMessageHolder(ItemChatUserMessageBinding.inflate(inflater, parent, false))
        } else {
            AiMessageHolder(ItemChatAiMessageBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = messages[position]
        when (holder) {
            is UserMessageHolder -> holder.bind(message)
            is AiMessageHolder -> holder.bind(message)
        }
    }

    override fun getItemCount() = messages.size

    override fun onViewRecycled(holder: RecyclerView.ViewHolder) {
        if (holder is AiMessageHolder) {
            holder.binding.btnTts.clearColorFilter()
        }
        super.onViewRecycled(holder)
    }

    inner class UserMessageHolder(
        val binding: ItemChatUserMessageBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(message: ChatMessageEntity) {
            binding.tvUserMessage.text = message.content
        }
    }

    inner class AiMessageHolder(
        val binding: ItemChatAiMessageBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(message: ChatMessageEntity) {
            binding.tvAiMessage.text = message.content

            val isPlaying = message.id == currentlyPlayingId
            if (isPlaying) {
                binding.btnTts.setColorFilter(Color.RED)
                binding.btnTts.contentDescription = itemView.context.getString(R.string.chat_tts_playing)
            } else {
                binding.btnTts.clearColorFilter()
                binding.btnTts.contentDescription = itemView.context.getString(R.string.chat_tts_play)
            }

            binding.btnTts.setOnClickListener {
                onTtsClickListener?.invoke(message)
            }
        }
    }
}
