package my.interviews.rickandmorty.presentation.episode.episodes_list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.paging.LoadState
import androidx.recyclerview.widget.LinearLayoutManager
import com.github.terrakok.cicerone.Router
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import my.interviews.rickandmorty.RickAndMortyApp
import my.interviews.rickandmorty.databinding.FragmentEpisodesListBinding
import my.interviews.rickandmorty.presentation.common.Screens
import my.interviews.rickandmorty.presentation.common.ViewModelFactory
import javax.inject.Inject

class EpisodesListFragment : Fragment() {

    private var _binding: FragmentEpisodesListBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var router: Router

    @Inject
    lateinit var viewModelFactory: ViewModelFactory
    private lateinit var viewModel: EpisodesListViewModel

    private lateinit var adapter: EpisodesPagingAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        (requireActivity().application as RickAndMortyApp).appComponent.inject(this)
        viewModel = ViewModelProvider(this, viewModelFactory)[EpisodesListViewModel::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEpisodesListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeData()

        binding.swipeRefreshLayout.setOnRefreshListener {
            adapter.refresh()
        }
    }

    private fun setupRecyclerView() {
        adapter = EpisodesPagingAdapter { episode ->
            router.navigateTo(Screens.episodeDetails(episode.id))
        }
        val layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.layoutManager = layoutManager
        binding.recyclerView.adapter = adapter

        var isFirstLoad = true
        var firstVisible = 0

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                adapter.loadStateFlow.collectLatest { loadState ->
                    when (loadState.refresh) {
                        is LoadState.Loading -> {
                            if (!isFirstLoad) {
                                binding.swipeRefreshLayout.isRefreshing = true
                                firstVisible = layoutManager.findFirstVisibleItemPosition()
                            }
                        }
                        is LoadState.NotLoading -> {
                            binding.swipeRefreshLayout.isRefreshing = false
                            layoutManager.scrollToPositionWithOffset(firstVisible, 0)
                            isFirstLoad = false
                        }
                        is LoadState.Error -> {
                            binding.swipeRefreshLayout.isRefreshing = false
                            isFirstLoad = false
                        }
                    }
                }
            }
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.pagingDataFlow.collectLatest { pagingData ->
                    adapter.submitData(pagingData)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance() = EpisodesListFragment()
    }
}