package com.example.lab03_22_.Model;

import android.content.ContentValues;

public class Student {
    private String id;
    private String full_name;
    private String class_id;

    public Student() {
        this.id = null;
        this.full_name = null;
        this.class_id = null;
    }

    public Student(String id, String full_name, String class_id) {
        this.id = id;
        this.full_name = full_name;
        this.class_id = class_id;
    }

    public String get_id() {return this.id;}
    public String get_full_name() {return this.full_name;}
    public String get_class_id() {return this.class_id;}
    public ContentValues getContentValues(String KEY_ID, String KEY_NAME, String KEY_CLASS_ID) {
        ContentValues valueEntry = new ContentValues();
        valueEntry.put(KEY_ID, this.id);
        valueEntry.put(KEY_NAME, this.full_name);
        valueEntry.put(KEY_CLASS_ID, this.class_id);

        return valueEntry;
    }
    public String getString() {
        return id + " - " + full_name + " - " + class_id + ".";
    }
}
