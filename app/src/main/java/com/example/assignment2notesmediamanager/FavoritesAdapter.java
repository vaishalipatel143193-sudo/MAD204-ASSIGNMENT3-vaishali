package com.example.assignment2notesmediamanager;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FavoritesAdapter extends RecyclerView.Adapter<FavoritesAdapter.Holder> {


    private List<Note> list;
    private Context ctx;


    public FavoritesAdapter(List<Note> list, Context ctx) {
        this.list = list;
        this.ctx = ctx;
    }


    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(ctx).inflate(R.layout.item_favorite, parent, false));
    }


    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Note n = list.get(position);
        holder.title.setText(n.title == null ? "(no title)" : n.title);
        holder.content.setText(n.content == null ? "" : n.content);
    }


    @Override
    public int getItemCount() {
        return list.size();
    }


    static class Holder extends RecyclerView.ViewHolder {
        TextView title, content;

        Holder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.txtFavTitle);
            content = itemView.findViewById(R.id.txtFavContent);
        }
    }
}