package com.example.foundit;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/** Заедничка основа за Home / Lost / Found фрагментите. */
public abstract class ItemListFragment extends Fragment implements MainActivity.Refreshable {

    private ItemAdapter adapter;
    private DatabaseHelper db;
    private TextView empty;

    /** "LOST", "FOUND" или null (сите). */
    protected abstract String type();
    protected int limit() { return 0; }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle s) {
        View v = inf.inflate(R.layout.fragment_list, c, false);
        db = new DatabaseHelper(requireContext());
        empty = v.findViewById(R.id.empty);
        RecyclerView rv = v.findViewById(R.id.rv);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ItemAdapter(item -> {
            Intent i = new Intent(getContext(), DetailsActivity.class);
            i.putExtra("item", item);
            startActivity(i);
        });
        rv.setAdapter(adapter);
        return v;
    }

    @Override
    public void onResume() { super.onResume(); refresh(); }

    @Override
    public void refresh() {
        MainActivity m = (MainActivity) getActivity();
        if (m == null || adapter == null) return;
        List<Item> list = db.getItems(type(), m.query, m.category, m.date, limit());
        adapter.setItems(list);
        empty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
