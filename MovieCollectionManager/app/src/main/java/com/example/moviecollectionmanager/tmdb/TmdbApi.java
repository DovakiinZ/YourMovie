package com.example.moviecollectionmanager.tmdb;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * Retrofit interface for the TMDB (The Movie Database) v3 REST API.
 * Docs: https://developer.themoviedb.org/reference/search-movie
 */
public interface TmdbApi {

    @GET("search/movie")
    Call<TmdbResponse> searchMovies(
            @Query("api_key") String apiKey,
            @Query("query") String query);
}
