package com.example.moviecollectionmanager;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Reusable poster-card adapter used across the app (home carousels, search
 * grid, favorites, list contents). Each card is a CardView showing the poster,
 * with overlay star (favorite) and + (add-to-list) buttons.
 */
public class PosterAdapter extends RecyclerView.Adapter<PosterAdapter.PosterViewHolder> {

    public interface Listener {
        void onMovieClick(Movie movie);
        void onFavoriteClick(Movie movie);
        void onAddToListClick(Movie movie);
        default void onMovieLongClick(Movie movie) { }
    }

    private final Context context;
    private final Listener listener;
    private final DatabaseHelper dbHelper;
    private final int fixedWidthDp; // >0 for horizontal carousels; 0 for grid (match_parent)
    private final boolean showActions;
    private List<Movie> movies = new ArrayList<>();

    public PosterAdapter(Context context, Listener listener, int fixedWidthDp, boolean showActions) {
        this.context = context;
        this.listener = listener;
        this.fixedWidthDp = fixedWidthDp;
        this.showActions = showActions;
        this.dbHelper = new DatabaseHelper(context);
    }

    public void setMovies(List<Movie> movies) {
        this.movies = movies != null ? movies : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PosterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_poster, parent, false);
        if (fixedWidthDp > 0) {
            int px = (int) (fixedWidthDp * context.getResources().getDisplayMetrics().density);
            ViewGroup.LayoutParams lp = view.getLayoutParams();
            lp.width = px;
            view.setLayoutParams(lp);
        }
        return new PosterViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PosterViewHolder h, int position) {
        Movie movie = movies.get(position);
        h.title.setText(movie.getTitle());
        h.year.setText(movie.getYear() > 0 ? String.valueOf(movie.getYear()) : "—");
        h.rating.setText(String.format(Locale.getDefault(), "★ %.1f", movie.getRating()));

        Glide.with(context)
                .load(movie.getPosterUrl())
                .placeholder(R.drawable.poster_placeholder)
                .error(R.drawable.poster_placeholder)
                .into(h.poster);

        if (showActions) {
            h.btnFavorite.setVisibility(View.VISIBLE);
            h.btnAddList.setVisibility(View.VISIBLE);
            boolean fav = dbHelper.isFavorite(movie);
            h.btnFavorite.setImageResource(fav ? R.drawable.ic_star : R.drawable.ic_star_outline);
            h.btnFavorite.setOnClickListener(v -> {
                listener.onFavoriteClick(movie);
                boolean nowFav = dbHelper.isFavorite(movie);
                h.btnFavorite.setImageResource(nowFav ? R.drawable.ic_star : R.drawable.ic_star_outline);
            });
            h.btnAddList.setOnClickListener(v -> listener.onAddToListClick(movie));
        } else {
            h.btnFavorite.setVisibility(View.GONE);
            h.btnAddList.setVisibility(View.GONE);
        }

        h.itemView.setOnClickListener(v -> listener.onMovieClick(movie));
        h.itemView.setOnLongClickListener(v -> {
            listener.onMovieLongClick(movie);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return movies.size();
    }

    static class PosterViewHolder extends RecyclerView.ViewHolder {
        final ImageView poster, btnFavorite, btnAddList;
        final TextView title, year, rating;

        PosterViewHolder(@NonNull View v) {
            super(v);
            poster = v.findViewById(R.id.poster);
            btnFavorite = v.findViewById(R.id.btnFavorite);
            btnAddList = v.findViewById(R.id.btnAddList);
            title = v.findViewById(R.id.title);
            year = v.findViewById(R.id.year);
            rating = v.findViewById(R.id.ratingChip);
        }
    }
}
