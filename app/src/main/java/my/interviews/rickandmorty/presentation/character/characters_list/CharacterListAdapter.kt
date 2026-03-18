package my.interviews.rickandmorty.presentation.character.characters_list

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import my.interviews.rickandmorty.R
import my.interviews.rickandmorty.databinding.ItemCharacterVerticalBinding
import my.interviews.rickandmorty.domain.model.Character

class CharactersAdapter(
    private val onItemClick: (Character) -> Unit
) : ListAdapter<Character, CharactersAdapter.ViewHolder>(CharacterDiffCallback()) {

    private var ifNearBottomPosition: () -> Unit = {}

    fun setActionIfNearBottomPosition(action: () -> Unit) {
        ifNearBottomPosition = action
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            ItemCharacterVerticalBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val character = getItem(position)
        holder.bind(character)
        val listSize = currentList.size
        if (position >= listSize - 10) {
            ifNearBottomPosition.invoke()
        }
    }

    inner class ViewHolder(
        private val binding: ItemCharacterVerticalBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(character: Character) {
            binding.textCharacterName.text = character.id.toString() + ". " + character.name
            binding.textCharacterStatus.text = character.gender
            Glide.with(binding.root.context)
                .load(character.image)
                .placeholder(R.drawable.ic_face)
                .error(R.drawable.ic_face)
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
}