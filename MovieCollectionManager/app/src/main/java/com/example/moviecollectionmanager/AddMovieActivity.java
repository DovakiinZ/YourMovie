package com.example.moviecollectionmanager;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.moviecollectionmanager.tmdb.RetrofitClient;
import com.example.moviecollectionmanager.tmdb.TmdbMovie;
import com.example.moviecollectionmanager.tmdb.TmdbResponse;
import com.example.moviecollectionmanager.tmdb.TmdbResultAdapter;

import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Screen with a form for adding a new movie to the collection.
 *
 * Two ways to fill the form:
 *   1. Manually type the fields.
 *   2. "Search online" (TMDB) — pick a result and the fields (including the
 *      poster URL) are auto-filled.
 *
 * On save, the movie is inserted into the SQLite database (INSERT).
 */
public class AddMovieActivity extends AppCompatActivity {

    private EditText etTitle, etGenre, etYear, etRating, etDescription, etOnlineSearch;
    private ImageView ivPosterPreview;
    private DatabaseHelper dbHelper;

    /** Poster URL chosen from an online search; null when entered manually. */
    private String selectedPosterUrl = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_movie);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Add Movie");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        etTitle = findViewById(R.id.etTitle);
        etGenre = findViewById(R.id.etGenre);
        etYear = findViewById(R.id.etYear);
        etRating = findViewById(R.id.etRating);
        etDescription = findViewById(R.id.etDescription);
        etOnlineSearch = findViewById(R.id.etOnlineSearch);
        ivPosterPreview = findViewById(R.id.ivPosterPreview);

        Button btnSearchOnline = findViewById(R.id.btnSearchOnline);
        btnSearchOnline.setOnClickListener(v -> searchOnline());

        Button btnSave = findViewById(R.id.btnSave);
        btnSave.setOnClickListener(v -> saveMovie());
    }

    // ---------------------------------------------------------------------
    // Online search (TMDB)
    // ---------------------------------------------------------------------

    private void searchOnline() {
        String query = etOnlineSearch.getText().toString().trim();
        if (TextUtils.isEmpty(query)) {
            etOnlineSearch.setError("Enter a title to search");
            etOnlineSearch.requestFocus();
            return;
        }

        String apiKey = BuildConfig.TMDB_API_KEY;
        if (TextUtils.isEmpty(apiKey)) {
            Toast.makeText(this,
                    "TMDB API key missing. Add TMDB_API_KEY to local.properties.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        Toast.makeText(this, "Searching...", Toast.LENGTH_SHORT).show();

        RetrofitClient.getApi().searchMovies(apiKey, query).enqueue(new Callback<TmdbResponse>() {
            @Override
            public void onResponse(@NonNull Call<TmdbResponse> call,
                                   @NonNull Response<TmdbResponse> response) {
                if (response.isSuccessful() && response.body() != null
                        && response.body().results != null) {
                    showResultsDialog(response.body().results);
                } else {
                    Toast.makeText(AddMovieActivity.this,
                            "No results (check your API key).", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<TmdbResponse> call, @NonNull Throwable t) {
                Toast.makeText(AddMovieActivity.this,
                        "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showResultsDialog(List<TmdbMovie> results) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_search_results, null);
        RecyclerView recyclerView = dialogView.findViewById(R.id.recyclerViewResults);
        TextView emptyView = dialogView.findViewById(R.id.resultsEmpty);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Select a movie")
                .setView(dialogView)
                .setNegativeButton("Cancel", null)
                .create();

        TmdbResultAdapter adapter = new TmdbResultAdapter(this, movie -> {
            fillFormFrom(movie);
            dialog.dismiss();
        });
        recyclerView.setAdapter(adapter);
        adapter.setResults(results);

        emptyView.setVisibility(results.isEmpty() ? View.VISIBLE : View.GONE);
        dialog.show();
    }

    /** Copies the chosen TMDB result into the form fields. */
    private void fillFormFrom(TmdbMovie movie) {
        etTitle.setText(movie.title);
        etGenre.setText(movie.getPrimaryGenre());
        etYear.setText(movie.getYear() > 0 ? String.valueOf(movie.getYear()) : "");
        etRating.setText(String.format(Locale.getDefault(), "%.1f", movie.voteAverage));
        etDescription.setText(movie.overview);

        selectedPosterUrl = movie.getPosterUrl();
        if (selectedPosterUrl != null) {
            ivPosterPreview.setVisibility(View.VISIBLE);
            Glide.with(this)
                    .load(selectedPosterUrl)
                    .placeholder(R.drawable.poster_placeholder)
                    .error(R.drawable.poster_placeholder)
                    .into(ivPosterPreview);
        } else {
            ivPosterPreview.setVisibility(View.GONE);
        }

        Toast.makeText(this, "Details filled — review and tap Save", Toast.LENGTH_SHORT).show();
    }

    // ---------------------------------------------------------------------
    // Save (SQLite INSERT)
    // ---------------------------------------------------------------------

    private void saveMovie() {
        String title = etTitle.getText().toString().trim();
        String genre = etGenre.getText().toString().trim();
        String yearStr = etYear.getText().toString().trim();
        String ratingStr = etRating.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Title is required");
            etTitle.requestFocus();
            return;
        }

        int year = 0;
        if (!TextUtils.isEmpty(yearStr)) {
            try {
                year = Integer.parseInt(yearStr);
            } catch (NumberFormatException e) {
                etYear.setError("Enter a valid year");
                etYear.requestFocus();
                return;
            }
        }

        double rating = 0;
        if (!TextUtils.isEmpty(ratingStr)) {
            try {
                rating = Double.parseDouble(ratingStr);
            } catch (NumberFormatException e) {
                etRating.setError("Enter a valid rating");
                etRating.requestFocus();
                return;
            }
        }

        if (rating < 0 || rating > 10) {
            etRating.setError("Rating must be between 0 and 10");
            etRating.requestFocus();
            return;
        }

        Movie movie = new Movie(title, genre, year, rating, description, selectedPosterUrl, false);
        long id = dbHelper.insertMovie(movie);

        if (id != -1) {
            Toast.makeText(this, "Movie added successfully", Toast.LENGTH_SHORT).show();
            finish(); // return to Home, which refreshes in onResume()
        } else {
            Toast.makeText(this, "Failed to add movie", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
