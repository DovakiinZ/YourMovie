package com.example.moviecollectionmanager;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.moviecollectionmanager.tmdb.RetrofitClient;
import com.example.moviecollectionmanager.tmdb.TmdbMovie;
import com.example.moviecollectionmanager.tmdb.TmdbResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Search screen: queries TMDB and shows results in a 3-column poster grid,
 * each with favorite / add-to-list actions.
 */
public class SearchFragment extends BaseMovieFragment {

    private PosterAdapter adapter;
    private TextView status;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_search, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        status = view.findViewById(R.id.searchStatus);

        RecyclerView rv = view.findViewById(R.id.recyclerResults);
        rv.setLayoutManager(new GridLayoutManager(requireContext(), 3));
        adapter = new PosterAdapter(requireContext(), this, 0, true);
        rv.setAdapter(adapter);

        EditText input = view.findViewById(R.id.searchInput);
        input.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                search(input.getText().toString().trim());
                return true;
            }
            return false;
        });
    }

    private void search(String query) {
        if (TextUtils.isEmpty(query)) return;
        String apiKey = BuildConfig.TMDB_API_KEY;
        if (TextUtils.isEmpty(apiKey)) {
            setStatus("TMDB API key missing.");
            return;
        }
        setStatus("Searching…");
        RetrofitClient.getApi().searchMovies(apiKey, query).enqueue(new Callback<TmdbResponse>() {
            @Override
            public void onResponse(@NonNull Call<TmdbResponse> c, @NonNull Response<TmdbResponse> r) {
                if (!isAdded()) return;
                if (r.isSuccessful() && r.body() != null && r.body().results != null) {
                    List<Movie> movies = new ArrayList<>();
                    for (TmdbMovie t : r.body().results) {
                        movies.add(t.toMovie());
                    }
                    adapter.setMovies(movies);
                    setStatus(movies.isEmpty() ? "No results found." : null);
                } else {
                    setStatus("Search failed (check your API key).");
                }
            }

            @Override
            public void onFailure(@NonNull Call<TmdbResponse> c, @NonNull Throwable t) {
                if (isAdded()) setStatus("Network error: " + t.getMessage());
            }
        });
    }

    private void setStatus(String msg) {
        if (msg == null) {
            status.setVisibility(View.GONE);
        } else {
            status.setVisibility(View.VISIBLE);
            status.setText(msg);
        }
    }
}
