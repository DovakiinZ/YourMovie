package com.example.moviecollectionmanager.tmdb;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.moviecollectionmanager.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for the "Search Online" results list (shown inside a dialog).
 * Each row shows the poster thumbnail, title, and year of a TMDB result.
 */
public class TmdbResultAdapter extends RecyclerView.Adapter<TmdbResultAdapter.ResultViewHolder> {

    public interface OnResultClickListener {
        void onResultClick(TmdbMovie movie);
    }

    private final Context context;
    private final OnResultClickListener listener;
    private List<TmdbMovie> results = new ArrayList<>();

    public TmdbResultAdapter(Context context, OnResultClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setResults(List<TmdbMovie> results) {
        this.results = results != null ? results : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ResultViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_search_result, parent, false);
        return new ResultViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ResultViewHolder holder, int position) {
        TmdbMovie movie = results.get(position);
        holder.title.setText(movie.title);
        holder.year.setText(movie.getYear() > 0 ? String.valueOf(movie.getYear()) : "Year unknown");
        holder.rating.setText(String.format(Locale.getDefault(), "★ %.1f", movie.voteAverage));

        Glide.with(context)
                .load(movie.getPosterUrl())
                .placeholder(R.drawable.poster_placeholder)
                .error(R.drawable.poster_placeholder)
                .into(holder.poster);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onResultClick(movie);
            }
        });
    }

    @Override
    public int getItemCount() {
        return results.size();
    }

    static class ResultViewHolder extends RecyclerView.ViewHolder {
        final ImageView poster;
        final TextView title;
        final TextView year;
        final TextView rating;

        ResultViewHolder(@NonNull View itemView) {
            super(itemView);
            poster = itemView.findViewById(R.id.resultPoster);
            title = itemView.findViewById(R.id.resultTitle);
            year = itemView.findViewById(R.id.resultYear);
            rating = itemView.findViewById(R.id.resultRating);
        }
    }
}
