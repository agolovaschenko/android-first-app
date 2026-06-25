package com.example.android_first_app.ui.list

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.android_first_app.data.MovieDto
import com.example.android_first_app.databinding.MovieItemBinding
import coil3.load
import coil3.request.crossfade

class MovieAdapter(
    private val onMovieClick: (MovieDto) -> Unit,
) : ListAdapter<MovieDto, MovieAdapter.MovieViewHolder>(DiffCallback) {
    // 1. ViewHolder — держит binding одной ячейки
    class MovieViewHolder(
        private val binding: MovieItemBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(movie: MovieDto) {
            binding.movieTitle.text = movie.title
            binding.movieRating.text = "★ %.1f".format(movie.voteAverage)

            val posterUrl = movie.posterPath
                ?.let { "https://image.tmdb.org/t/p/w500$it" }
            binding.moviePoster.load(posterUrl) {
                crossfade(true)
            }
        }
    }

    // 2. Создать новую ячейку (инфлейт layout) — редко, только когда переиспользовать нечего
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val binding = MovieItemBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return MovieViewHolder(binding)
    }

    // 3. Заполнить ячейку данными по позиции — вызывается часто, при скролле
    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = getItem(position)
        holder.bind(movie)
        holder.itemView.setOnClickListener { onMovieClick(movie) }
    }

    // 4. DiffUtil — как сравнивать элементы, чтобы анимировать только изменения
    object DiffCallback : DiffUtil.ItemCallback<MovieDto>() {
        override fun areItemsTheSame(old: MovieDto, new: MovieDto) = old.id == new.id
        override fun areContentsTheSame(old: MovieDto, new: MovieDto) = old == new
    }
}