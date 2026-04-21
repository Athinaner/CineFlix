package com.example.movieapp.ui.detailsScreen;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.movieapp.domain.models.CastUi;
import java.util.List;

import com.example.movieapp.domain.models.MovieDetailsWithReviewsUi;
import com.example.movieapp.domain.models.MovieUi;
import com.example.movieapp.domain.usecase.DetailsUseCase;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

@HiltViewModel
public class DetailsViewModel extends ViewModel {

    private final DetailsUseCase detailsUseCase;
    private final CompositeDisposable disposables = new CompositeDisposable();

    private final MutableLiveData<MovieDetailsWithReviewsUi> _movieDetails = new MutableLiveData<>();
    public final LiveData<MovieDetailsWithReviewsUi> movieDetailsLiveData = _movieDetails;

    private final MutableLiveData<Boolean> _isLoading = new MutableLiveData<>(false);
    public final LiveData<Boolean> isLoading = _isLoading;

    private final MutableLiveData<String> _error = new MutableLiveData<>();
    public final LiveData<String> error = _error;

    private final MutableLiveData<List<CastUi>> _cast = new MutableLiveData<>();
    public final LiveData<List<CastUi>> castLiveData = _cast;

    private final MutableLiveData<List<MovieUi>> _similarMovies = new MutableLiveData<>();
    public final LiveData<List<MovieUi>> similarMoviesLiveData = _similarMovies;

    @Inject
    public DetailsViewModel(DetailsUseCase detailsUseCase) {
        this.detailsUseCase = detailsUseCase;
    }

    public void fetchMovieDetailsWithReviews(int movieId) {
        _isLoading.setValue(true);
        disposables.add(
                detailsUseCase.execute(movieId)
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(
                                details -> {
                                    _isLoading.setValue(false);
                                    _movieDetails.setValue(details);
                                },
                                throwable -> {
                                    _isLoading.setValue(false);
                                    _error.setValue("Error loading details: " + throwable.getMessage());
                                    Log.e("DetailsViewModel", "fetchMovieDetailsWithReviews", throwable);
                                }
                        )
        );
    }

    private final MutableLiveData<Boolean> _isFavorite = new MutableLiveData<>(false);
    public final LiveData<Boolean> isFavorite = _isFavorite;

    public void fetchCast(int movieId) {
        disposables.add(
                detailsUseCase.getCast(movieId)
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(
                                cast -> _cast.setValue(cast),
                                throwable -> Log.e("DetailsViewModel", "fetchCast", throwable)
                        )
        );
    }

    public void fetchSimilarMovies(int movieId) {
        disposables.add(
                detailsUseCase.getSimilarMovies(movieId)
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(
                                movies -> _similarMovies.setValue(movies),
                                throwable -> Log.e("DetailsViewModel", "fetchSimilarMovies", throwable)
                        )
        );
    }

    public void loadFavoriteStatus(int movieId) {
        disposables.add(
                detailsUseCase.isFavorite(movieId)
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(
                                isFav -> _isFavorite.setValue(isFav),
                                throwable -> Log.e("DetailsViewModel", "loadFavoriteStatus", throwable)
                        )
        );
    }

    public void toggleFavorite(int movieId) {
        disposables.add(
                detailsUseCase.toggleFavorite(movieId)
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(
                                () -> _isFavorite.setValue(Boolean.FALSE.equals(_isFavorite.getValue())),
                                throwable -> Log.e("DetailsViewModel", "toggleFavorite", throwable)
                        )
        );
    }

    @Override
    protected void onCleared() {
        disposables.clear();
        super.onCleared();
    }
}
