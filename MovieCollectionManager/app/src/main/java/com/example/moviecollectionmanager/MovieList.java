package com.example.moviecollectionmanager;

import java.io.Serializable;

/**
 * A user-created custom list (e.g. "Watchlist", "Best of 2024").
 */
public class MovieList implements Serializable {

    private int id;
    private String name;
    private int count;          // number of movies in the list
    private String coverUrl;    // poster of the first movie, for display

    public MovieList() {
    }

    public MovieList(int id, String name, int count, String coverUrl) {
        this.id = id;
        this.name = name;
        this.count = count;
        this.coverUrl = coverUrl;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getCount() { return count; }
    public void setCount(int count) { this.count = count; }

    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
}
