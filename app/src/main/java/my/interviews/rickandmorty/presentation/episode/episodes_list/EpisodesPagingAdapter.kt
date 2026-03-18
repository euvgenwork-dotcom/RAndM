package my.interviews.rickandmorty.presentation.episode.episodes_list

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import my.interviews.rickandmorty.databinding.ItemEpisodeBinding
import my.interviews.rickandmorty.domain.model.Episode

class EpisodesPagingAdapter(
    private val onItemClick: (Episode) -> Unit
) : PagingDataAdapter<Episode, EpisodesPagingAdapter.ViewHolder>(EpisodeDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemEpisodeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val episode = getItem(position)
        if (episode != null) {
            holder.bind(episode)
        }
    }

    inner class ViewHolder(
        private val binding: ItemEpisodeBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(episode: Episode) {
            binding.textEpisodeName.text = "${episode.id}. ${episode.name}"
            binding.textEpisodeAirDate.text = episode.airDate
            binding.root.setOnClickListener { onItemClick(episode) }
        }
    }

    class EpisodeDiffCallback : DiffUtil.ItemCallback<Episode>() {
        override fun areItemsTheSame(oldItem: Episode, newItem: Episode) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Episode, newItem: Episode) = oldItem == newItem
    }
}