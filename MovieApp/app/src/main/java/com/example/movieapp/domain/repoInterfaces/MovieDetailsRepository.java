package com.example.movieapp.domain.repoInterfaces;

import com.example.movieapp.domain.models.DetailsBasicUi;
import com.example.movieapp.domain.models.MovieUi;
import com.example.movieapp.domain.models.ReviewsUi;

import java.util.List;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import com.example.movieapp.domain.models.CastUi;

public interface MovieDetailsRepository {

    Single<DetailsBasicUi> getMovieById(Integer movie_id);
    Single<List<ReviewsUi>> getReviewsById(Integer movie_id);

    Single<List<CastUi>> getCastById(Integer movie_id);

    Single<List<MovieUi>> getSimilarMovies(Integer movie_id);
}
