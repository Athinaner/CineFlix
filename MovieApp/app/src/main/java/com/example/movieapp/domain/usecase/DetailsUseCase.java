package com.example.movieapp.domain.usecase;

import com.example.movieapp.domain.models.CastUi;
import com.example.movieapp.domain.models.DetailsBasicUi;
import com.example.movieapp.domain.models.MovieDetailsWithReviewsUi;
import com.example.movieapp.domain.models.MovieUi;
import com.example.movieapp.domain.models.ReviewsUi;
import com.example.movieapp.domain.repoInterfaces.MovieDBRepository;
import com.example.movieapp.domain.repoInterfaces.MovieDetailsRepository;

import java.util.List;

import javax.inject.Inject;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public class DetailsUseCase {

    private MovieDetailsRepository movieDetailsRepository;
    private MovieDBRepository movieDBRepository;

    @Inject
    public DetailsUseCase(MovieDetailsRepository movieDetailsRepository,
                          MovieDBRepository movieDBRepository) {
        this.movieDetailsRepository = movieDetailsRepository;
        this.movieDBRepository = movieDBRepository;
    }

    public Single<MovieDetailsWithReviewsUi> execute(Integer movieId) {
        Single<DetailsBasicUi> movieDetailsObservable = movieDetailsRepository.getMovieById(movieId);
        Single<List<ReviewsUi>> reviewsObservable = movieDetailsRepository.getReviewsById(movieId);

        return Single.zip(
                movieDetailsObservable,
                reviewsObservable,
                MovieDetailsWithReviewsUi::new
        );
    }

    public Completable toggleFavorite(int movieId) {
        return movieDBRepository.toggleFavorite(movieId);
    }

    public Single<Boolean> isFavorite(int movieId) {
        return movieDBRepository.isFavorite(movieId);
    }

    public Single<List<CastUi>> getCast(Integer movieId) {
        return movieDetailsRepository.getCastById(movieId);
    }

    public Single<List<MovieUi>> getSimilarMovies(Integer movieId) {
        return movieDetailsRepository.getSimilarMovies(movieId);
    }
}