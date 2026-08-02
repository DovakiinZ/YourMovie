package com.example.moviecollectionmanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Shows the films inside one custom list. Tap a film to open details,
 * long-press to remove it from the list (confirmed via DialogFragment).
 */
public class ListDetailActivity extends AppCompatActivity
        implements PosterAdapter.Listener, DeleteConfirmationDialog.DeleteDialogListener {

    private DatabaseHelper db;
    private PosterAdapter adapter;
    private TextView emptyView;
    private int listId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_detail);

        db = new DatabaseHelper(this);
        listId = getIntent().getIntExtra("list_id", -1);
        String listName = getIntent().getStringExtra("list_name");

        ((TextView) findViewById(R.id.listTitle)).setText(listName != null ? listName : "List");
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        emptyView = findViewById(R.id.listEmpty);

        RecyclerView rv = findViewById(R.id.recyclerListMovies);
        rv.setLayoutManager(new GridLayoutManager(this, 3));
        adapter = new PosterAdapter(this, this, 0, true);
        rv.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        List<Movie> movies = db.getMoviesInList(listId);
        adapter.setMovies(movies);
        emptyView.setVisibility(movies.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onMovieClick(Movie movie) {
        Intent intent = new Intent(this, MovieDetailsActivity.class);
        intent.putExtra("movie", movie);
        startActivity(intent);
    }

    @Override
    public void onFavoriteClick(Movie movie) {
        db.toggleFavorite(movie);
    }

    @Override
    public void onAddToListClick(Movie movie) {
        AddToListDialog.newInstance(movie).show(getSupportFragmentManager(), "addToList");
    }

    @Override
    public void onMovieLongClick(Movie movie) {
        DeleteConfirmationDialog dialog = DeleteConfirmationDialog.newInstance(
                "Remove \"" + movie.getTitle() + "\" from this list?", movie.getId());
        dialog.setListener(this);
        dialog.show(getSupportFragmentManager(), "removeFromList");
    }

    @Override
    public void onDeleteConfirmed(int token) {
        db.removeMovieFromList(listId, token);
        Toast.makeText(this, "Removed", Toast.LENGTH_SHORT).show();
        refresh();
    }
}
