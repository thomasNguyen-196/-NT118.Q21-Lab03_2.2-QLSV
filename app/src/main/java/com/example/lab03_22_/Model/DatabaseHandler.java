package com.example.lab03_22_.Model;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;

public class DatabaseHandler extends SQLiteOpenHelper {
    private static final String TAG = "DatabaseHandler";
    // All Static variables
    // Database Version
    private static final int DATABASE_VERSION = 1;
    // Database Name
    private static final String DATABASE_NAME = "studentsManager";
    // Contacts table name
    private static final String TABLE_STUDENTS = "students";
    // Contacts Table Columns names
    private static final String KEY_ID = "id";
    private static final String KEY_NAME = "name";
    private static final String KEY_CLASS_ID = "class_id";
    private SQLiteDatabase sqLiteDatabase;

    public DatabaseHandler(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    // Creating Tables
    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_CONTACTS_TABLE = "CREATE TABLE " +
                TABLE_STUDENTS + "(" + KEY_ID + " TEXT PRIMARY KEY,"
                + KEY_NAME + " TEXT," + KEY_CLASS_ID + " TEXT" + ")";
        db.execSQL(CREATE_CONTACTS_TABLE);
    }
    // Upgrading database
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop older table if existed
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STUDENTS);
        // Create tables again
        onCreate(db);
    }

    public void open() {
        sqLiteDatabase = this.getWritableDatabase();
    }
    @Override
    public void close() {
        if (sqLiteDatabase != null && sqLiteDatabase.isOpen()) {
            sqLiteDatabase.close();
        }
        super.close();
    }
    public void close_and_erase() {
        if (sqLiteDatabase != null && sqLiteDatabase.isOpen()) {
            deleteAllStudents();
            sqLiteDatabase.close();
        }
        super.close();
    }

    // Adding new student
    public void addStudent(Student student) {
        ContentValues valueEntry = student.getContentValues(KEY_ID, KEY_NAME, KEY_CLASS_ID);
        if (!isStudentExists(valueEntry.getAsString(KEY_ID))) {
            sqLiteDatabase.insert(TABLE_STUDENTS, null, valueEntry);
        } else {
            Log.w(TAG, "Unable to add Student with existing id: " + valueEntry.getAsInteger(KEY_ID));
        }
    }
    // Getting single student
    public Student getStudent(String id) {
        Student res = new Student();
        String selection = "id = ?";
        String[] selectionArgs = { id };
        Cursor curr = sqLiteDatabase.query(
                TABLE_STUDENTS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                null);
        if (curr.moveToFirst()) {
            try {
                String name = curr.getString(curr.getColumnIndexOrThrow(KEY_NAME));
                String class_id = curr.getString(curr.getColumnIndexOrThrow(KEY_CLASS_ID));

                res = new Student(id, name, class_id);
            } catch (Exception e) {
                Log.e(TAG, "An error occurred when getting Student: ", e);
            }
        } else {
            Log.d(TAG, "There is no Contact with id: " + id + ". Returning default Student...");
        }
        curr.close();
        return res;
    }
    // Getting All Students
    public ArrayList<Student> getAllStudents() {
        ArrayList<Student> res = new ArrayList<Student>();
        Cursor curr = sqLiteDatabase.query(
                TABLE_STUDENTS,
                null,
                null,
                null,
                null,
                null,
                null);
        if (curr.moveToFirst()) {
            do {
                try {
                    String id = curr.getString(curr.getColumnIndexOrThrow(KEY_ID));
                    String name = curr.getString(curr.getColumnIndexOrThrow(KEY_NAME));
                    String class_id = curr.getString(curr.getColumnIndexOrThrow(KEY_CLASS_ID));

                    res.add(new Student(id, name, class_id));
                } catch (Exception e) {
                    Log.e(TAG, "An error occurred when getting all Students: ", e);
                }
            } while (curr.moveToNext());
        } else {
            Log.d(TAG, "DB is empty! Returning empty array...");
        }

        curr.close();
        return res;
    }
    // Updating single student (can only update name and phone number)
    public void updateStudent(Student student) {
        ContentValues valueEntry = student.getContentValues(KEY_ID, KEY_NAME, KEY_CLASS_ID);
        String selection = "id = ?";
        String[] selectionArgs = {
                valueEntry.getAsString(KEY_ID)
        };

        int rowsAffected = sqLiteDatabase.update(
                TABLE_STUDENTS,
                valueEntry,
                selection,
                selectionArgs
        );

        if (rowsAffected > 0) {
            Log.d(TAG, "Successfully update Student with id " + valueEntry.getAsString(KEY_ID));
        } else {
            Log.w(TAG, "Unable to update Student with id " + valueEntry.getAsString(KEY_ID));
        }
    }
    // Deleting single student
    public void deleteStudent(Student student) {
        ContentValues valueEntry = student.getContentValues(KEY_ID, KEY_NAME, KEY_CLASS_ID);
        String selection = "id = ?";
        String[] selectionArgs = {
                valueEntry.getAsString(KEY_ID)
        };

        int rowsAffected = sqLiteDatabase.delete(
                TABLE_STUDENTS,
                selection,
                selectionArgs
        );

        if (rowsAffected > 0) {
            Log.d(TAG, "Successfully delete Student with id " + valueEntry.getAsString(KEY_ID));
        } else {
            Log.w(TAG, "Unable to delete Student with id " + valueEntry.getAsString(KEY_ID));
        }
    }

    private boolean deleteAllStudents() {
        Log.w(TAG, "Deleting all students...");
        return sqLiteDatabase.delete(TABLE_STUDENTS, "1", null) > 0;
    }

    private boolean isStudentExists(String id) {
        String selection = "id = ?";
        String[] selectionArgs = { id };
        Cursor curr = sqLiteDatabase.query(
                TABLE_STUDENTS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                null);

        boolean exists = curr.moveToFirst();
        curr.close();
        return exists;
    }
}
