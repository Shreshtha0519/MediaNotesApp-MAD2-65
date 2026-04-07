package com.example.medianotesapp;

import android.content.Context;
import android.graphics.Color;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.NoteViewHolder> {

    private final Context       context;
    private       List<Note>    noteList;
    private final OnDeleteClickListener deleteListener;

    public interface OnDeleteClickListener {
        void onDeleteClick(Note note, int position);
    }

    public NotesAdapter(Context context, List<Note> noteList,
                        OnDeleteClickListener deleteListener) {
        this.context        = context;
        this.noteList       = noteList;
        this.deleteListener = deleteListener;
    }

    // ── ViewHolder ───────────────────────────────────────────────────────────

    public static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView  tvTitle, tvDescription, tvDate, tvPriority;
        ImageView ivThumbnail;
        Button    btnDelete;

        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle       = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvDate        = itemView.findViewById(R.id.tvDate);
            tvPriority    = itemView.findViewById(R.id.tvPriority);
            ivThumbnail   = itemView.findViewById(R.id.ivThumbnail);
            btnDelete     = itemView.findViewById(R.id.btnDelete);
        }
    }

    // ── Adapter Methods ──────────────────────────────────────────────────────

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note note = noteList.get(position);

        // Basic fields
        holder.tvTitle.setText(note.getTitle());
        holder.tvDescription.setText(
                note.getDescription() != null && !note.getDescription().isEmpty()
                        ? note.getDescription()
                        : "No description"
        );
        holder.tvDate.setText("🗓 " + note.getDate());

        // Priority badge with color
        String priority = note.getPriority() != null ? note.getPriority() : "Low";
        holder.tvPriority.setText(priority);
        holder.tvPriority.getBackground().setTint(getPriorityColor(priority));

        // Image thumbnail
        String imagePath = note.getImagePath();
        if (imagePath != null && !imagePath.isEmpty()) {
            holder.ivThumbnail.setVisibility(View.VISIBLE);
            try {
                holder.ivThumbnail.setImageURI(Uri.parse(imagePath));
            } catch (Exception e) {
                holder.ivThumbnail.setVisibility(View.GONE);
            }
        } else {
            holder.ivThumbnail.setVisibility(View.GONE);
        }

        // Delete button
        holder.btnDelete.setOnClickListener(v ->
                deleteListener.onDeleteClick(note, holder.getAdapterPosition()));
    }

    @Override
    public int getItemCount() {
        return noteList.size();
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    public void updateList(List<Note> newList) {
        this.noteList = newList;
        notifyDataSetChanged();
    }

    private int getPriorityColor(String priority) {
        switch (priority) {
            case "Critical": return Color.parseColor("#B71C1C"); // dark red
            case "High":     return Color.parseColor("#E53935"); // red
            case "Medium":   return Color.parseColor("#FB8C00"); // orange
            case "Low":
            default:         return Color.parseColor("#43A047"); // green
        }
    }
}