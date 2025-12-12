package com.example.assignment2notesmediamanager;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.Holder> {


    private List<Note> list;
    private Context ctx;
    private AppDatabase db;


    public NotesAdapter(List<Note> list, Context ctx) {
        this.list = list;
        this.ctx = ctx;
        this.db = AppDatabase.getInstance(ctx);
    }


    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_note, parent, false);
        return new Holder(v);
    }


    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Note n = list.get(position);
        holder.title.setText(n.title == null ? "(no title)" : n.title);
        holder.content.setText(n.content == null ? "" : n.content);


        holder.img.setVisibility(View.GONE);
        holder.video.setVisibility(View.GONE);


        if (n.mediaUri != null) {
            Uri uri = Uri.parse(n.mediaUri);
            String s = n.mediaUri.toLowerCase();
            if (s.contains("image") || s.endsWith(".jpg") || s.endsWith(".png") || s.endsWith(".jpeg")) {
                holder.img.setVisibility(View.VISIBLE);
                holder.img.setImageURI(uri);
            } else {
                holder.video.setVisibility(View.VISIBLE);
                holder.video.setVideoURI(uri);
                holder.video.start();
            }
        }

        if(db.favoriteDao().isFavorite(n.id) == 0){
            holder.btnFav.setImageResource(R.drawable.ic_star_outline_24);
        }else {
            holder.btnFav.setImageResource(R.drawable.ic_star_24);
        }


        holder.btnFav.setOnClickListener(v -> {
            if (db.favoriteDao().isFavorite(n.id) > 0) {
                db.favoriteDao().deleteByNoteId(n.id);
                Toast.makeText(ctx, "Removed from favorites", Toast.LENGTH_SHORT).show();
                notifyItemChanged(position);
            } else {
                Favorite f = new Favorite();
                f.noteId = n.id;
                db.favoriteDao().insert(f);
                Toast.makeText(ctx, "Added to favorites", Toast.LENGTH_SHORT).show();
                notifyItemChanged(position);
            }
        });


        holder.itemView.setOnLongClickListener(v -> {
            db.noteDao().delete(n);
            list.remove(position);
            notifyItemRemoved(position);
            return true;
        });
    }


    @Override
    public int getItemCount() {
        return list.size();
    }


    public static class Holder extends RecyclerView.ViewHolder {
        TextView title, content;
        ImageView img;
        VideoView video;
        ImageButton btnFav;


        public Holder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.txtTitle);
            content = itemView.findViewById(R.id.txtContent);
            img = itemView.findViewById(R.id.imgMedia);
            video = itemView.findViewById(R.id.videoMedia);
            btnFav = itemView.findViewById(R.id.btnFav);
        }
    }
}