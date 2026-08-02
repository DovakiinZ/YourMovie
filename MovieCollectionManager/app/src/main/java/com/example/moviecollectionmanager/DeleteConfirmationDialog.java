package com.example.moviecollectionmanager;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

/**
 * Reusable confirmation dialog shown before deleting a movie.
 * Implemented as a DialogFragment (required Android component).
 * The hosting activity must implement {@link DeleteDialogListener}.
 */
public class DeleteConfirmationDialog extends DialogFragment {

    public interface DeleteDialogListener {
        void onDeleteConfirmed();
    }

    private DeleteDialogListener listener;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof DeleteDialogListener) {
            listener = (DeleteDialogListener) context;
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        builder.setTitle("Delete Movie")
                .setMessage("Are you sure you want to delete this movie? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (listener != null) {
                        listener.onDeleteConfirmed();
                    }
                })
                .setNegativeButton("Cancel", (dialog, which) -> dismiss());
        return builder.create();
    }
}
