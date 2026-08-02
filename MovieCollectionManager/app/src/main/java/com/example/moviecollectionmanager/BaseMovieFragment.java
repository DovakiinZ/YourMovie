package com.example.moviecollectionmanager;

import android.content.Context;
import android.content.Intent;

import androidx.fragment.app.Fragment;

/**
 * Base for the main fragments. Centralizes the shared poster actions:
 * open details, toggle favorite, and add-to-list.
 */
public abstract class BaseMovieFragment extends Fragment implements PosterAdapter.Listener {

    protected DatabaseHelper db;

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        db = new DatabaseHelper(context);
    }

    @Override
    public void onMovieClick(Movie movie) {
        Intent intent = new Intent(requireContext(), MovieDetailsActivity.class);
        intent.putExtra("movie", movie);
        startActivity(intent);
    }

    @Override
    public void onFavoriteClick(Movie movie) {
        db.toggleFavorite(movie);
    }

    @Override
    public void onAddToListClick(Movie movie) {
        AddToListDialog.newInstance(movie).show(getChildFragmentManager(), "addToList");
    }
}
