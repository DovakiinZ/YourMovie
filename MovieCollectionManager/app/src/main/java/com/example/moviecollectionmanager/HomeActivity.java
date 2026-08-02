package com.example.moviecollectionmanager;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/**
 * Main screen. Shows all movies in a RecyclerView (CardView rows),
 * provides a live search box, a button to open the Favorites screen,
 * and a floating action button to add a new movie.
 */
public class HomeActivity extends AppCompatActivity implements MovieAdapter.OnMovieClickListener {

    private MovieAdapter adapter;
    private DatabaseHelper dbHelper;
    private EditText searchInput;
    private TextView emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("My Movie Collection");
        }

        dbHelper = new DatabaseHelper(this);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewMovies);
        searchInput = findViewById(R.id.searchInput);
        emptyView = findViewById(R.id.emptyView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MovieAdapter(this, this);
        recyclerView.setAdapter(adapter);

        FloatingActionButton fabAdd = findViewById(R.id.fabAddMovie);
        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, AddMovieActivity.class)));

        Button btnFavorites = findViewById(R.id.btnFavorites);
        btnFavorites.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, FavoritesActivity.class)));

        // Live search: reload the list every time the query text changes.
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadMovies(s.toString().trim());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh whenever we return from Add / Details so changes are reflected.
        loadMovies(searchInput.getText().toString().trim());
    }

    private void loadMovies(String query) {
        List<Movie> movies;
        if (query == null || query.isEmpty()) {
            movies = dbHelper.getAllMovies();
        } else {
            movies = dbHelper.searchMovies(query);
        }
        adapter.setMovies(movies);
        emptyView.setVisibility(movies.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onMovieClick(Movie movie) {
        Intent intent = new Intent(this, MovieDetailsActivity.class);
        intent.putExtra("movie_id", movie.getId());
        startActivity(intent);
    }
}
