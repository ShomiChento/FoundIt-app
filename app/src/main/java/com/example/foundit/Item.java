package com.example.foundit;

import java.io.Serializable;

public class Item implements Serializable {
    public int id, userId;
    public String name, description, category, date, location, type, photo, contact;
    public double latitude, longitude;
    public boolean returned;
}
