package com.example.moviecollectionmanager;

import android.app.Dialog;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import java.util.ArrayList;
import java.util.List;

/**
 * DialogFragment that lets the user add a movie to one of their custom lists,
 * or create a new list on the spot.
 */
public class AddToListDialog extends DialogFragment {

    private static final String ARG_MOVIE = "movie";

    public interface OnChangedListener {
        void onListsChanged();
    }

    private OnChangedListener changedListener;

    public static AddToListDialog newInstance(Movie movie) {
        AddToListDialog d = new AddToListDialog();
        Bundle b = new Bundle();
        b.putSerializable(ARG_MOVIE, movie);
        d.setArguments(b);
        return d;
    }

    public void setOnChangedListener(OnChangedListener l) {
        this.changedListener = l;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Movie movie = getArguments() != null ? (Movie) getArguments().getSerializable(ARG_MOVIE) : null;
        DatabaseHelper db = new DatabaseHelper(requireContext());
        List<MovieList> lists = db.getLists();

        List<String> options = new ArrayList<>();
        for (MovieList l : lists) {
            options.add(l.getName() + "  (" + l.getCount() + ")");
        }
        options.add("＋  Create new list…");
        CharSequence[] items = options.toArray(new CharSequence[0]);

        return new AlertDialog.Builder(requireActivity())
                .setTitle("Add to list")
                .setItems(items, (dialog, which) -> {
                    if (which < lists.size()) {
                        boolean added = db.addMovieToList(lists.get(which).getId(), movie);
                        Toast.makeText(requireContext(),
                                added ? "Added to " + lists.get(which).getName()
                                        : "Already in that list",
                                Toast.LENGTH_SHORT).show();
                        notifyChanged();
                    } else {
                        showCreateListDialog(db, movie);
                    }
                })
                .setNegativeButton("Cancel", null)
                .create();
    }

    private void showCreateListDialog(DatabaseHelper db, Movie movie) {
        final EditText input = new EditText(requireContext());
        input.setHint("List name (e.g. Watchlist)");
        input.setTextColor(getResources().getColor(R.color.textPrimary));
        input.setHintTextColor(getResources().getColor(R.color.textMuted));

        new AlertDialog.Builder(requireActivity())
                .setTitle("New list")
                .setView(input)
                .setPositiveButton("Create", (d, w) -> {
                    String name = input.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(requireContext(), "Enter a name", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int listId = (int) db.createList(name);
                    db.addMovieToList(listId, movie);
                    Toast.makeText(requireContext(), "Added to " + name, Toast.LENGTH_SHORT).show();
                    notifyChanged();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void notifyChanged() {
        if (changedListener != null) changedListener.onListsChanged();
    }
}
