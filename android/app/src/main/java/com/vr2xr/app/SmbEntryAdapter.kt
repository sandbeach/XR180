package com.vr2xr.app

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.vr2xr.R
import com.vr2xr.databinding.ItemSmbEntryBinding
import com.vr2xr.smb.MediaEntry
import com.vr2xr.smb.SmbThumbnailLoader

class SmbEntryAdapter(
    private val entries: List<MediaEntry>,
    private val thumbnailLoader: SmbThumbnailLoader,
    private val onClick: (MediaEntry) -> Unit
) : RecyclerView.Adapter<SmbEntryAdapter.EntryHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EntryHolder = EntryHolder(
        ItemSmbEntryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: EntryHolder, position: Int) {
        holder.bind(entries[position])
    }

    override fun getItemCount(): Int = entries.size

    override fun onViewRecycled(holder: EntryHolder) {
        holder.recycle()
    }

    inner class EntryHolder(
        private val binding: ItemSmbEntryBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun recycle() {
            thumbnailLoader.unbind(binding.smbEntryThumbnail)
        }

        fun bind(entry: MediaEntry) {
            binding.smbEntryName.text = entry.name
            recycle()
            binding.smbEntryThumbnail.scaleType = ImageView.ScaleType.CENTER_INSIDE
            if (entry.directory) {
                binding.smbEntryThumbnail.setImageResource(R.drawable.ic_smb_folder)
            } else {
                thumbnailLoader.bind(entry, binding.smbEntryThumbnail)
            }
            binding.root.setOnClickListener { onClick(entry) }
        }
    }
}
