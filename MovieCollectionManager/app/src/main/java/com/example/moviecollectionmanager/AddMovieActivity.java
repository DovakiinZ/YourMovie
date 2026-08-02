package com.example.moviecollectionmanager;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Screen with a form for adding a new movie to the collection.
 * On save, the movie is inserted into the SQLite database (INSERT).
 */
public class AddMovieActivity extends AppCompatActivity {

    private EditText etTitle, etGenre, etYear, etRating, etDescription;
    private DatabaseHelper dbHelper;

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

        Button btnSave = findViewById(R.id.btnSave);
        btnSave.setOnClickListener(v -> saveMovie());
    }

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

        Movie movie = new Movie(title, genre, year, rating, description, false);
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
