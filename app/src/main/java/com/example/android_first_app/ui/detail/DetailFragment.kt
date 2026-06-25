package com.example.android_first_app.ui.detail

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import coil3.load
import coil3.request.crossfade
import com.example.android_first_app.data.MovieDetailDto
import com.example.android_first_app.databinding.FragmentDetailBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class DetailFragment : Fragment() {
    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DetailViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("LifeCycle", "DetailFragment onCreate")
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        Log.d("LifeCycle", "DetailFragment onCreateView")
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d("LifeCycle", "DetailFragment onViewCreated")

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is DetailUiState.Loading -> {
                            binding.detailTitle.text = "Loading…"
                        }
                        is DetailUiState.Success -> bind(state.movie)
                        is DetailUiState.Error -> {
                            binding.detailTitle.text = "Error: ${state.message}"
                        }
                    }
                }
            }
        }
    }

    private fun bind(movie: MovieDetailDto) {
        binding.detailTitle.text = movie.title
        binding.detailRating.text = "★ %.1f".format(movie.voteAverage)
        binding.detailTagline.text = movie.tagline
        binding.detailOverview.text = movie.overview

        val posterUrl = movie.posterPath
            ?.let { "https://image.tmdb.org/t/p/w500$it" }
        binding.detailPoster.load(posterUrl) {
            crossfade(true)
        }
    }

    override fun onDestroyView() {
        Log.d("LifeCycle", "DetailFragment onDestroyView")
        super.onDestroyView()
        _binding = null
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("LifeCycle", "DetailFragment onDestroy")
    }
}
