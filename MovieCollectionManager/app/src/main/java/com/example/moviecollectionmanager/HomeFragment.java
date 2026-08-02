package com.example.moviecollectionmanager;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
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
 * Home feed: three horizontal carousels loaded live from TMDB —
 * Latest (Now Playing), Popular, and Top Rated ("Most Ranked").
 */
public class HomeFragment extends BaseMovieFragment {

    private PosterAdapter latestAdapter, popularAdapter, topRatedAdapter;
    private TextView status;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        status = view.findViewById(R.id.homeStatus);

        latestAdapter = setupRow(view, R.id.recyclerLatest);
        popularAdapter = setupRow(view, R.id.recyclerPopular);
        topRatedAdapter = setupRow(view, R.id.recyclerTopRated);

        loadFeeds();
    }

    private PosterAdapter setupRow(View root, int id) {
        RecyclerView rv = root.findViewById(id);
        rv.setLayoutManager(new LinearLayoutManager(requireContext(),
                LinearLayoutManager.HORIZONTAL, false));
        PosterAdapter adapter = new PosterAdapter(requireContext(), this, 120, true);
        rv.setAdapter(adapter);
        return rv.getAdapter() instanceof PosterAdapter ? adapter : adapter;
    }

    private void loadFeeds() {
        String apiKey = BuildConfig.TMDB_API_KEY;
        if (TextUtils.isEmpty(apiKey)) {
            status.setVisibility(View.VISIBLE);
            status.setText("TMDB API key missing (add TMDB_API_KEY to local.properties).");
            return;
        }
        fetch(RetrofitClient.getApi().nowPlaying(apiKey), latestAdapter);
        fetch(RetrofitClient.getApi().popular(apiKey), popularAdapter);
        fetch(RetrofitClient.getApi().topRated(apiKey), topRatedAdapter);
    }

    private void fetch(Call<TmdbResponse> call, PosterAdapter adapter) {
        call.enqueue(new Callback<TmdbResponse>() {
            @Override
            public void onResponse(@NonNull Call<TmdbResponse> c, @NonNull Response<TmdbResponse> r) {
                if (!isAdded()) return;
                if (r.isSuccessful() && r.body() != null && r.body().results != null) {
                    List<Movie> movies = new ArrayList<>();
                    for (TmdbMovie t : r.body().results) {
                        movies.add(t.toMovie());
                    }
                    adapter.setMovies(movies);
                } else {
                    showError("Couldn't load films (check your API key).");
                }
            }

            @Override
            public void onFailure(@NonNull Call<TmdbResponse> c, @NonNull Throwable t) {
                if (isAdded()) showError("Network error: " + t.getMessage());
            }
        });
    }

    private void showError(String msg) {
        status.setVisibility(View.VISIBLE);
        status.setText(msg);
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh favorite icons when returning to this screen.
        if (latestAdapter != null) latestAdapter.notifyDataSetChanged();
        if (popularAdapter != null) popularAdapter.notifyDataSetChanged();
        if (topRatedAdapter != null) topRatedAdapter.notifyDataSetChanged();
    }
}
