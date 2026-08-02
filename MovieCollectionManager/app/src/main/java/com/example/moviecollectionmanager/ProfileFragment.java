package com.example.moviecollectionmanager;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Profile screen: editable user name, movie/list counts, a Favorites carousel,
 * and the user's custom lists (tap to open, trash icon to delete).
 */
public class ProfileFragment extends BaseMovieFragment
        implements ListsAdapter.Listener, DeleteConfirmationDialog.DeleteDialogListener {

    private static final String PREFS = "profile";
    private static final String KEY_NAME = "name";

    private TextView nameView, statsView, favoritesEmpty, listsEmpty;
    private PosterAdapter favoritesAdapter;
    private ListsAdapter listsAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        nameView = view.findViewById(R.id.profileName);
        statsView = view.findViewById(R.id.profileStats);
        favoritesEmpty = view.findViewById(R.id.favoritesEmpty);
        listsEmpty = view.findViewById(R.id.listsEmpty);

        nameView.setText(getName());
        nameView.setOnClickListener(v -> editName());

        RecyclerView favRv = view.findViewById(R.id.recyclerFavorites);
        favRv.setLayoutManager(new LinearLayoutManager(requireContext(),
                LinearLayoutManager.HORIZONTAL, false));
        favoritesAdapter = new PosterAdapter(requireContext(), this, 110, true);
        favRv.setAdapter(favoritesAdapter);

        RecyclerView listsRv = view.findViewById(R.id.recyclerLists);
        listsRv.setLayoutManager(new LinearLayoutManager(requireContext()));
        listsAdapter = new ListsAdapter(requireContext(), this);
        listsRv.setAdapter(listsAdapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        List<Movie> favorites = db.getFavoriteMovies();
        favoritesAdapter.setMovies(favorites);
        favoritesEmpty.setVisibility(favorites.isEmpty() ? View.VISIBLE : View.GONE);

        List<MovieList> lists = db.getLists();
        listsAdapter.setLists(lists);
        listsEmpty.setVisibility(lists.isEmpty() ? View.VISIBLE : View.GONE);

        int movieCount = db.getSavedMovieCount();
        statsView.setText(movieCount + (movieCount == 1 ? " Movie · " : " Movies · ")
                + lists.size() + (lists.size() == 1 ? " List" : " Lists"));
    }

    // --- name ---

    private String getName() {
        SharedPreferences p = requireContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return p.getString(KEY_NAME, "Guest");
    }

    private void editName() {
        final EditText input = new EditText(requireContext());
        input.setText(getName());
        input.setTextColor(getResources().getColor(R.color.textPrimary));
        new AlertDialog.Builder(requireActivity())
                .setTitle("Your name")
                .setView(input)
                .setPositiveButton("Save", (d, w) -> {
                    String name = input.getText().toString().trim();
                    if (name.isEmpty()) name = "Guest";
                    requireContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                            .edit().putString(KEY_NAME, name).apply();
                    nameView.setText(name);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // --- lists ---

    @Override
    public void onListClick(MovieList list) {
        Intent intent = new Intent(requireContext(), ListDetailActivity.class);
        intent.putExtra("list_id", list.getId());
        intent.putExtra("list_name", list.getName());
        startActivity(intent);
    }

    @Override
    public void onListDelete(MovieList list) {
        DeleteConfirmationDialog dialog = DeleteConfirmationDialog.newInstance(
                "Delete the list \"" + list.getName() + "\"?", list.getId());
        dialog.setListener(this);
        dialog.show(getChildFragmentManager(), "deleteList");
    }

    @Override
    public void onDeleteConfirmed(int token) {
        db.deleteList(token);
        refresh();
    }
}
