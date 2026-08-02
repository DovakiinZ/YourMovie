package com.example.moviecollectionmanager.tmdb;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * Retrofit interface for the TMDB (The Movie Database) v3 REST API.
 */
public interface TmdbApi {

    @GET("search/movie")
    Call<TmdbResponse> searchMovies(
            @Query("api_key") String apiKey,
            @Query("query") String query);

    @GET("movie/now_playing")
    Call<TmdbResponse> nowPlaying(@Query("api_key") String apiKey);

    @GET("movie/popular")
    Call<TmdbResponse> popular(@Query("api_key") String apiKey);

    @GET("movie/top_rated")
    Call<TmdbResponse> topRated(@Query("api_key") String apiKey);
}
