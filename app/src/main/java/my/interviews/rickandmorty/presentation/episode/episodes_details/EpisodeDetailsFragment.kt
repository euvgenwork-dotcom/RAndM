package my.interviews.rickandmorty.presentation.episode.episodes_details

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.github.terrakok.cicerone.Router
import my.interviews.rickandmorty.RickAndMortyApp
import my.interviews.rickandmorty.databinding.FragmentEpisodeDetailsBinding
import my.interviews.rickandmorty.presentation.common.Screens
import my.interviews.rickandmorty.presentation.common.ViewModelFactory
import javax.inject.Inject


class EpisodeDetailsFragment : Fragment() {

    private var _binding: FragmentEpisodeDetailsBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var viewModelFactory: ViewModelFactory
    private lateinit var viewModel: EpisodeDetailsViewModel

    @Inject
    lateinit var router: Router

    private lateinit var charactersAdapter: CharactersHorizontalAdapter

    private var isFirstLoad = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        (requireActivity().application as RickAndMortyApp).appComponent.inject(this)
        viewModel = ViewModelProvider(this, viewModelFactory)[EpisodeDetailsViewModel::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEpisodeDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSwipeRefresh()
        observeViewModel()
        val episodeId = arguments?.getInt(ARG_EPISODE_ID) ?: 0
        viewModel.loadEpisode(episodeId)
    }

    private fun setupRecyclerView() {
        charactersAdapter = CharactersHorizontalAdapter { character ->
            router.navigateTo(Screens.characterDetails(character.id))
        }
        binding.recyclerCharacters.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.recyclerCharacters.adapter = charactersAdapter
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            val episodeId = arguments?.getInt(ARG_EPISODE_ID) ?: 0
            viewModel.refreshEpisode(episodeId)
        }
    }

    private fun observeViewModel() {
        viewModel.episode.observe(viewLifecycleOwner) { episode ->
            binding.textEpisodeName.text = episode?.name ?: ""
            binding.textEpisodeAirDate.text = episode?.airDate ?: ""
        }

        viewModel.characters.observe(viewLifecycleOwner) { characters ->
            charactersAdapter.submitList(characters)
            characters.forEach { character ->
                Glide.with(requireContext())
                    .load(character.image)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .preload()
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            if (isLoading) {
                if (!isFirstLoad) {
                    binding.swipeRefreshLayout.isRefreshing = true
                }
            } else {
                binding.swipeRefreshLayout.isRefreshing = false
                isFirstLoad = false
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            if (error != null) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
                viewModel.clearError()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_EPISODE_ID = "episode_id"

        fun newInstance(episodeId: Int): EpisodeDetailsFragment {
            return EpisodeDetailsFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_EPISODE_ID, episodeId)
                }
            }
        }
    }
}