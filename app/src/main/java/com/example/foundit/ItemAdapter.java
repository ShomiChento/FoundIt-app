package com.example.foundit;

import android.graphics.Color;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.VH> {

    public interface OnItemClick { void onClick(Item item); }

    private List<Item> items = new ArrayList<>();
    private final OnItemClick listener;

    public ItemAdapter(OnItemClick l) { listener = l; }

    public void setItems(List<Item> n) { items = n; notifyDataSetChanged(); }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_row, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Item i = items.get(pos);
        h.name.setText(i.name);
        h.meta.setText(i.category + " • " + i.date);
        boolean hasLoc = i.location != null && !i.location.isEmpty();
        h.loc.setVisibility(hasLoc ? View.VISIBLE : View.GONE);
        if (hasLoc) h.loc.setText("📍 " + i.location);

        String badge;
        int color;
        if (i.returned) { badge = "✔ Вратено"; color = Color.parseColor("#607D8B"); }
        else if ("LOST".equals(i.type)) { badge = "Изгубено"; color = Color.parseColor("#E53935"); }
        else { badge = "Пронајдено"; color = Color.parseColor("#43A047"); }
        h.badge.setText(badge);
        h.badge.setBackgroundResource(R.drawable.bg_badge);
        h.badge.getBackground().mutate().setTint(color);

        if (i.photo != null && new File(i.photo).exists())
            h.img.setImageURI(Uri.fromFile(new File(i.photo)));
        else
            h.img.setImageResource(android.R.drawable.ic_menu_gallery);
        h.itemView.setOnClickListener(v -> listener.onClick(i));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView img;
        TextView name, meta, loc, badge;
        VH(View v) {
            super(v);
            img = v.findViewById(R.id.img);
            name = v.findViewById(R.id.tvName);
            meta = v.findViewById(R.id.tvMeta);
            loc = v.findViewById(R.id.tvLoc);
            badge = v.findViewById(R.id.tvBadge);
        }
    }
}