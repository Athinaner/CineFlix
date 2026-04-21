package com.example.movieapp.data.repo;

import com.example.movieapp.common.MovieMapper;
import com.example.movieapp.data.model.details.reviews.MovieDetailsReviewApiResponse;
import com.example.movieapp.data.networkServices.MovieApiService;
import com.example.movieapp.domain.models.CastUi;
import com.example.movieapp.domain.models.DetailsBasicUi;
import com.example.movieapp.domain.models.ReviewsUi;
import com.example.movieapp.domain.repoInterfaces.MovieDetailsRepository;
import com.example.movieapp.domain.models.MovieUi;
import com.example.movieapp.data.model.home.MovieApiResponse;

import java.util.List;
import java.util.stream.Collectors;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

public class MovieDetailsRepositoryImpl implements MovieDetailsRepository {

    private MovieApiService apiService;

    public MovieDetailsRepositoryImpl(MovieApiService apiService) {
        this.apiService = apiService;
    }

    @Override
    public Single<DetailsBasicUi> getMovieById(Integer movie_id) {
        return apiService.getMovieById(movie_id)
                .map(MovieMapper::mapToUiModel);
    }

    @Override
    public Single<List<ReviewsUi>> getReviewsById(Integer movie_id) {
        return apiService.getReviewsById(movie_id)
                .map(MovieDetailsReviewApiResponse::getResults)
                .map(movies ->
                    movies.stream()
                            .map(MovieMapper::mapToUiModel)
                            .collect(Collectors.toList())
                );
    }

    @Override
    public Single<List<CastUi>> getCastById(Integer movie_id) {
        return apiService.getCastById(movie_id)
                .map(response -> response.getCast()
                        .stream()
                        .limit(5)
                        .map(cast -> new CastUi(cast.getName()))
                        .collect(Collectors.toList())
                );
    }

    @Override
    public Single<List<MovieUi>> getSimilarMovies(Integer movie_id) {
        return apiService.getSimilarMovie(movie_id)
                .map(MovieApiResponse::getResults)
                .map(movies ->
                        movies.stream()
                                .limit(6)
                                .map(MovieMapper::mapToUiMovie)
                                .collect(Collectors.toList())
                );
    }
}
