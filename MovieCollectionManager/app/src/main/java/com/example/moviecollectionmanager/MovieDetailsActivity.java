package com.example.moviecollectionmanager;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;

import java.util.Locale;

/**
 * Movie details screen. Receives a Movie via the "movie" Serializable extra.
 * Lets the user favorite the film (★) or add it to a custom list (+).
 */
public class MovieDetailsActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private Movie movie;
    private MaterialButton btnFavorite;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_details);

        db = new DatabaseHelper(this);
        movie = (Movie) getIntent().getSerializableExtra("movie");
        if (movie == null) {
            Toast.makeText(this, "Movie not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        ImageView poster = findViewById(R.id.ivPoster);
        Glide.with(this)
                .load(movie.getPosterUrl())
                .placeholder(R.drawable.poster_placeholder)
                .error(R.drawable.poster_placeholder)
                .into(poster);

        ((TextView) findViewById(R.id.tvTitle)).setText(movie.getTitle());

        String genre = (movie.getGenre() == null || movie.getGenre().isEmpty())
                ? "Unknown" : movie.getGenre();
        String year = movie.getYear() > 0 ? String.valueOf(movie.getYear()) : "—";
        ((TextView) findViewById(R.id.tvMeta)).setText(year + " · " + genre);

        ((TextView) findViewById(R.id.tvRating))
                .setText(String.format(Locale.getDefault(), "★ %.1f / 10", movie.getRating()));

        String overview = (movie.getDescription() == null || movie.getDescription().isEmpty())
                ? "No overview available." : movie.getDescription();
        ((TextView) findViewById(R.id.tvOverview)).setText(overview);

        btnFavorite = findViewById(R.id.btnFavorite);
        updateFavoriteButton();
        btnFavorite.setOnClickListener(v -> {
            boolean nowFav = db.toggleFavorite(movie);
            updateFavoriteButton();
            Toast.makeText(this, nowFav ? "Added to favorites" : "Removed from favorites",
                    Toast.LENGTH_SHORT).show();
        });

        MaterialButton btnAddList = findViewById(R.id.btnAddList);
        btnAddList.setOnClickListener(v ->
                AddToListDialog.newInstance(movie).show(getSupportFragmentManager(), "addToList"));
    }

    private void updateFavoriteButton() {
        boolean fav = db.isFavorite(movie);
        btnFavorite.setText(fav ? "Favorited" : "Favorite");
        btnFavorite.setIconResource(fav ? R.drawable.ic_star : R.drawable.ic_star_outline);
    }
}
