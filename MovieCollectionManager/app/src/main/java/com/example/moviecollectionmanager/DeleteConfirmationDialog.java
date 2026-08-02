package com.example.moviecollectionmanager;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

/**
 * Reusable confirmation DialogFragment. Carries a message and an int "token"
 * so the host activity/fragment knows what was confirmed (e.g. a list id).
 */
public class DeleteConfirmationDialog extends DialogFragment {

    public interface DeleteDialogListener {
        void onDeleteConfirmed(int token);
    }

    private static final String ARG_MESSAGE = "message";
    private static final String ARG_TOKEN = "token";

    private DeleteDialogListener listener;

    public static DeleteConfirmationDialog newInstance(String message, int token) {
        DeleteConfirmationDialog d = new DeleteConfirmationDialog();
        Bundle b = new Bundle();
        b.putString(ARG_MESSAGE, message);
        b.putInt(ARG_TOKEN, token);
        d.setArguments(b);
        return d;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof DeleteDialogListener) {
            listener = (DeleteDialogListener) context;
        }
    }

    /** Allows a Fragment host to receive the callback. */
    public void setListener(DeleteDialogListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        String message = getArguments() != null
                ? getArguments().getString(ARG_MESSAGE) : "Are you sure?";
        int token = getArguments() != null ? getArguments().getInt(ARG_TOKEN) : 0;

        return new AlertDialog.Builder(requireActivity())
                .setTitle("Confirm")
                .setMessage(message)
                .setPositiveButton("Delete", (d, w) -> {
                    if (listener != null) listener.onDeleteConfirmed(token);
                })
                .setNegativeButton("Cancel", (d, w) -> dismiss())
                .create();
    }
}
