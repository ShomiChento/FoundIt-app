package com.example.foundit;

public class HomeFragment extends ItemListFragment {
    @Override protected String type() { return null; }
    @Override protected int limit() { return 20; } // најнови објави
}
