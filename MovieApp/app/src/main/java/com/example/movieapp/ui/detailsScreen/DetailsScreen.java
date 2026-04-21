package com.example.movieapp.ui.detailsScreen;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;


import com.bumptech.glide.Glide;
import com.example.movieapp.R;
import com.example.movieapp.common.DateFormatter;
import com.example.movieapp.databinding.DetailsLayoutBinding;
import com.example.movieapp.domain.models.CastUi;
import com.example.movieapp.domain.models.DetailsBasicUi;
import com.example.movieapp.domain.models.GenreUi;
import com.example.movieapp.domain.models.MovieDetailsWithReviewsUi;
import com.example.movieapp.domain.models.ReviewsUi;
import com.google.android.material.snackbar.Snackbar;
import com.example.movieapp.domain.models.MovieUi;

import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class DetailsScreen extends Fragment {

    private DetailsLayoutBinding binding;
    private DetailsViewModel detailsViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = DetailsLayoutBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        detailsViewModel = new ViewModelProvider(this).get(DetailsViewModel.class);

        if (getArguments() != null) {
            int movieId = getArguments().getInt("MOVIE_ID", -1);
            if (movieId != -1) {
                detailsViewModel.fetchMovieDetailsWithReviews(movieId);
                detailsViewModel.loadFavoriteStatus(movieId);
                detailsViewModel.fetchCast(movieId);
                detailsViewModel.fetchSimilarMovies(movieId);
            }
        }

// ΝΕΟ - Favorite button
        binding.favoriteIcon.setOnClickListener(v -> {
            int movieId = getArguments().getInt("MOVIE_ID", -1);
            if (movieId != -1) {
                detailsViewModel.toggleFavorite(movieId);
            }
        });

        observeViewModel();
        binding.backButton.setOnClickListener(v -> requireActivity().onBackPressed());

        //Share Button
        binding.shareButton.setOnClickListener(v -> {
            DetailsBasicUi movie = detailsViewModel.movieDetailsLiveData.getValue().getMovieDetails();
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, movie.getTitle() + "\n" + movie.getHomepage());
            startActivity(Intent.createChooser(shareIntent, "Share via"));
        });

    }

    private void observeViewModel() {
        detailsViewModel.movieDetailsLiveData.observe(getViewLifecycleOwner(),
                this::updateUI
        );

        detailsViewModel.isLoading.observe(getViewLifecycleOwner(), isLoading ->
                binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE)
        );

        detailsViewModel.error.observe(getViewLifecycleOwner(), errorMsg -> {
            if (errorMsg != null && !errorMsg.isEmpty()) {
                Snackbar.make(binding.getRoot(), errorMsg, Snackbar.LENGTH_LONG).show();
            }
        });

        detailsViewModel.isFavorite.observe(getViewLifecycleOwner(), isFav -> {
            binding.favoriteIcon.setImageResource(
                    isFav ? R.drawable.ic_favorite_selected : R.drawable.ic_favorite_unselect
            );
        });

        detailsViewModel.castLiveData.observe(getViewLifecycleOwner(), castList -> {
            if (castList != null && !castList.isEmpty()) {
                StringBuilder names = new StringBuilder();
                for (CastUi cast : castList) {
                    if (names.length() > 0) names.append(", ");
                    names.append(cast.getName());
                }
                binding.castNames.setText(names.toString());
            }
        });

        detailsViewModel.similarMoviesLiveData.observe(getViewLifecycleOwner(), movies -> {
            if (movies != null && !movies.isEmpty()) {
                SimilarMoviesAdapter adapter = new SimilarMoviesAdapter(movies, movieId -> {
                    Bundle bundle = new Bundle();
                    bundle.putInt("MOVIE_ID", movieId);
                    Navigation.findNavController(binding.getRoot())
                            .navigate(R.id.action_detailsScreen_to_detailsScreen, bundle);
                });
                binding.similarMoviesRecyclerView.setAdapter(adapter);
            }
        });
    }

    private void updateUI(MovieDetailsWithReviewsUi data) {
        if (data == null) return;
        DetailsBasicUi movie = data.getMovieDetails();
         // Τίτλος
        binding.movieTitle.setText(movie.getTitle());

         // Είδος
        if (movie.getGenres() != null && !movie.getGenres().isEmpty()) {
            StringBuilder genres = new StringBuilder();
            for (GenreUi genre : movie.getGenres()) {
                if (genres.length() > 0) genres.append(", ");
                genres.append(genre.getName());
            }
            binding.movieGenre.setText(genres.toString());
        }

         // Ημερομηνία
        binding.movieDate.setText(DateFormatter.formatDate(movie.getReleaseDate()));

         // Διάρκεια
        int hours = movie.getRuntime() / 60;
        int minutes = movie.getRuntime() % 60;
        binding.movieRuntime.setText(hours + "h " + minutes + "min");

         // Rating (0-10 → 0-5 αστέρια)
        binding.movieRating.setRating((float) movie.getVoteAverage() / 2);

          // Περιγραφή
        binding.contentDescription.setText(movie.getOverview());

         // Εικόνα με Glide
        Glide.with(this)
                .load("https://image.tmdb.org/t/p/w780" + movie.getBackdropPath())
                .into(binding.backdropImage);

        // Share button - κρύβεται αν δεν υπάρχει homepage
        if (movie.getHomepage() == null || movie.getHomepage().isEmpty()) {
            binding.shareButton.setVisibility(View.GONE);
        } else {
            binding.shareButton.setVisibility(View.VISIBLE);
        }


        List<ReviewsUi> reviews = data.getReviews();

        if (reviews == null || reviews.isEmpty()) {
            binding.noReviewsText.setVisibility(View.VISIBLE);
            binding.review1Author.setVisibility(View.GONE);
            binding.review1Content.setVisibility(View.GONE);
            binding.review2Author.setVisibility(View.GONE);
            binding.review2Content.setVisibility(View.GONE);
            binding.review3Author.setVisibility(View.GONE);
            binding.review3Content.setVisibility(View.GONE);
        } else {
            binding.noReviewsText.setVisibility(View.GONE);

            // Review 1
            if (reviews.size() > 0) {
                binding.review1Author.setVisibility(View.VISIBLE);
                binding.review1Content.setVisibility(View.VISIBLE);
                binding.review1Author.setText(reviews.get(0).getAuthor());
                binding.review1Content.setText(reviews.get(0).getContent());
            }

            // Review 2
            if (reviews.size() > 1) {
                binding.review2Author.setVisibility(View.VISIBLE);
                binding.review2Content.setVisibility(View.VISIBLE);
                binding.review2Author.setText(reviews.get(1).getAuthor());
                binding.review2Content.setText(reviews.get(1).getContent());
            } else {
            binding.review2Author.setVisibility(View.GONE);
            binding.review2Content.setVisibility(View.GONE);
        }

            // Review 3
            if (reviews.size() > 2) {
                binding.review3Author.setVisibility(View.VISIBLE);
                binding.review3Content.setVisibility(View.VISIBLE);
                binding.review3Author.setText(reviews.get(2).getAuthor());
                binding.review3Content.setText(reviews.get(2).getContent());
            }else {
                binding.review3Author.setVisibility(View.GONE);
                binding.review3Content.setVisibility(View.GONE);
            }
        }
        }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
