package com.example.movieapp.ui.homeScreen;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.movieapp.R;
import com.example.movieapp.databinding.FragmentMovieBinding;
import com.google.android.material.snackbar.Snackbar;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class MovieListFragment extends Fragment {

    private MovieViewModel viewModel;
    private MovieListAdapter adapter;

    private FragmentMovieBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentMovieBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new MovieListAdapter(
                movie -> viewModel.toggleFavorite(movie),
                (movieId, isfavorite) -> {
                    Bundle bundle = new Bundle();
                    bundle.putInt("MOVIE_ID", movieId);
                    Navigation.findNavController(binding.getRoot()).navigate(R.id.action_movieListFragment_to_detailsScreen, bundle);
                }
        );
        binding.recyclerView.setAdapter(adapter);
        binding.recyclerView.setItemAnimator(null);

        viewModel = new ViewModelProvider(this).get(MovieViewModel.class);

        binding.swipeRefreshLayout.setOnRefreshListener(() -> {
            viewModel.refresh();
            binding.swipeRefreshLayout.setRefreshing(false);
        });

        viewModel.movies.observe(getViewLifecycleOwner(), movies -> {
            if (!isNetworkAvailable()) {
                adapter.submitList(movies.stream()
                        .filter(movie -> movie.isFavorite())
                        .collect(java.util.stream.Collectors.toList()));
                Snackbar.make(binding.getRoot(),
                        "Offline mode: showing favorites only",
                        Snackbar.LENGTH_LONG).show();
            } else {
                adapter.submitList(movies);
            }
        });

        // Loading state
        viewModel.isLoading.observe(getViewLifecycleOwner(), isLoading ->
                binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE)
        );

        // Errors shown as Snackbar with retry
        viewModel.error.observe(getViewLifecycleOwner(), errorMsg -> {
            if (errorMsg != null && !errorMsg.isEmpty()) {
                Snackbar.make(binding.getRoot(), errorMsg, Snackbar.LENGTH_LONG)
                        .setAction("Retry", v -> viewModel.refresh())
                        .show();
            }
        });

        // Errors shown as Snackbar with retry
        viewModel.error.observe(getViewLifecycleOwner(), errorMsg -> {
            if (errorMsg != null && !errorMsg.isEmpty()) {
                Snackbar.make(binding.getRoot(), errorMsg, Snackbar.LENGTH_LONG)
                        .setAction("Retry", v -> viewModel.refresh())
                        .show();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        viewModel.refresh();
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager = (ConnectivityManager)
                requireContext().getSystemService(Context.CONNECTIVITY_SERVICE);
        Network network = connectivityManager.getActiveNetwork();
        if (network == null) return false;
        NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(network);
        return capabilities != null && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

}

