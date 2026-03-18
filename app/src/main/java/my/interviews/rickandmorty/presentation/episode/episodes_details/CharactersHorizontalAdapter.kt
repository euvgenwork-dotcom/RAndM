package my.interviews.rickandmorty.presentation.episode.episodes_details

import android.graphics.drawable.Drawable
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import my.interviews.rickandmorty.R
import my.interviews.rickandmorty.databinding.ItemCharacterHorizontalBinding
import my.interviews.rickandmorty.domain.model.Character

class CharactersHorizontalAdapter(
    private val onItemClick: (Character) -> Unit
) : ListAdapter<Character, CharactersHorizontalAdapter.ViewHolder>(CharacterDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCharacterHorizontalBinding.inflate(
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
        private val binding: ItemCharacterHorizontalBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(character: Character) {
            binding.textCharacterName.text = character.name

            Glide.with(itemView)
                .load(character.image)
                .placeholder(R.drawable.ic_face)
                .error(R.drawable.ic_face)
                .centerCrop()
                .dontAnimate()
                .listener(object : RequestListener<Drawable> {
                    override fun onLoadFailed(
                        e: GlideException?,
                        model: Any?,
                        target: Target<Drawable>,
                        isFirstResource: Boolean
                    ): Boolean {
                        Log.e(
                            CHAR_LOG_TAG,
                            "Failed to load ${character.image} for character ${character.id}",
                            e
                        )
                        return false
                    }

                    override fun onResourceReady(
                        resource: Drawable,
                        model: Any,
                        target: Target<Drawable>,
                        dataSource: DataSource,
                        isFirstResource: Boolean
                    ): Boolean {
                        Log.d(CHAR_LOG_TAG, "Success loading ${character.id}")
                        return false
                    }
                })
                .into(binding.imageCharacter)

            binding.root.setOnClickListener { onItemClick(character) }
        }
    }

    class CharacterDiffCallback : DiffUtil.ItemCallback<Character>() {
        override fun areItemsTheSame(oldItem: Character, newItem: Character): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Character, newItem: Character): Boolean {
            return oldItem == newItem
        }
    }

    companion object {
        val CHAR_LOG_TAG = "charLogTag"
    }
}


