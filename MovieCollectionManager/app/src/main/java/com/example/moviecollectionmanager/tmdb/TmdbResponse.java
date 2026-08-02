package com.example.moviecollectionmanager.tmdb;

import java.util.List;

/**
 * Top-level JSON response returned by TMDB's /search/movie endpoint.
 */
public class TmdbResponse {
    public int page;
    public List<TmdbMovie> results;
}
