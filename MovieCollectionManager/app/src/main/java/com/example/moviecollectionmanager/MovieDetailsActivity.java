package com.example.moviecollectionmanager;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import java.util.Locale;

/**
 * Screen that shows the full details of one movie.
 * Allows toggling favorite status and deleting the movie
 * (delete is confirmed through a DialogFragment).
 */
public class MovieDetailsActivity extends AppCompatActivity
        implements DeleteConfirmationDialog.DeleteDialogListener {

    private DatabaseHelper dbHelper;
    private Movie movie;
    private Button btnFavorite;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_details);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Movie Details");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        int movieId = getIntent().getIntExtra("movie_id", -1);
        movie = dbHelper.getMovie(movieId);

        if (movie == null) {
            Toast.makeText(this, "Movie not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ImageView ivPoster = findViewById(R.id.ivPoster);
        Glide.with(this)
                .load(movie.getPosterUrl())
                .placeholder(R.drawable.poster_placeholder)
                .error(R.drawable.poster_placeholder)
                .into(ivPoster);

        TextView tvTitle = findViewById(R.id.tvTitle);
        TextView tvGenre = findViewById(R.id.tvGenre);
        TextView tvYear = findViewById(R.id.tvYear);
        TextView tvRating = findViewById(R.id.tvRating);
        TextView tvDescription = findViewById(R.id.tvDescription);

        tvTitle.setText(movie.getTitle());
        tvGenre.setText("Genre: " + (movie.getGenre() == null || movie.getGenre().isEmpty()
                ? "Unknown" : movie.getGenre()));
        tvYear.setText("Year: " + (movie.getYear() > 0 ? String.valueOf(movie.getYear()) : "—"));
        tvRating.setText(String.format(Locale.getDefault(), "Rating: %.1f / 10", movie.getRating()));
        tvDescription.setText(movie.getDescription() == null || movie.getDescription().isEmpty()
                ? "No description provided." : movie.getDescription());

        btnFavorite = findViewById(R.id.btnFavorite);
        updateFavoriteButton();
        btnFavorite.setOnClickListener(v -> toggleFavorite());

        Button btnDelete = findViewById(R.id.btnDelete);
        btnDelete.setOnClickListener(v -> showDeleteDialog());
    }

    private void updateFavoriteButton() {
        btnFavorite.setText(movie.isFavorite() ? "★ Remove from Favorites" : "☆ Add to Favorites");
    }

    private void toggleFavorite() {
        boolean newState = !movie.isFavorite();
        dbHelper.updateFavorite(movie.getId(), newState);
        movie.setFavorite(newState);
        updateFavoriteButton();
        Toast.makeText(this, newState ? "Added to favorites" : "Removed from favorites",
                Toast.LENGTH_SHORT).show();
    }

    /** Shows the delete confirmation DialogFragment. */
    private void showDeleteDialog() {
        DeleteConfirmationDialog dialog = new DeleteConfirmationDialog();
        dialog.show(getSupportFragmentManager(), "delete_confirmation");
    }

    /** Called back by the DialogFragment when the user confirms deletion (DELETE). */
    @Override
    public void onDeleteConfirmed() {
        dbHelper.deleteMovie(movie.getId());
        Toast.makeText(this, "Movie deleted", Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
