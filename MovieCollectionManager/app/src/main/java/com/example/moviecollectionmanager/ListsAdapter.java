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

/**
 * Adapter for the user's custom lists shown on the Profile screen.
 */
public class ListsAdapter extends RecyclerView.Adapter<ListsAdapter.ListViewHolder> {

    public interface Listener {
        void onListClick(MovieList list);
        void onListDelete(MovieList list);
    }

    private final Context context;
    private final Listener listener;
    private List<MovieList> lists = new ArrayList<>();

    public ListsAdapter(Context context, Listener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setLists(List<MovieList> lists) {
        this.lists = lists != null ? lists : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_list, parent, false);
        return new ListViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ListViewHolder h, int position) {
        MovieList list = lists.get(position);
        h.name.setText(list.getName());
        h.count.setText(list.getCount() + (list.getCount() == 1 ? " film" : " films"));
        Glide.with(context)
                .load(list.getCoverUrl())
                .placeholder(R.drawable.poster_placeholder)
                .error(R.drawable.poster_placeholder)
                .into(h.cover);
        h.itemView.setOnClickListener(v -> listener.onListClick(list));
        h.delete.setOnClickListener(v -> listener.onListDelete(list));
    }

    @Override
    public int getItemCount() {
        return lists.size();
    }

    static class ListViewHolder extends RecyclerView.ViewHolder {
        final ImageView cover, delete;
        final TextView name, count;

        ListViewHolder(@NonNull View v) {
            super(v);
            cover = v.findViewById(R.id.listCover);
            delete = v.findViewById(R.id.listDelete);
            name = v.findViewById(R.id.listName);
            count = v.findViewById(R.id.listCount);
        }
    }
}
