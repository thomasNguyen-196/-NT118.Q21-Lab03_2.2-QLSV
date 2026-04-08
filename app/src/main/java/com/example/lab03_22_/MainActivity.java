package com.example.lab03_22_;

import android.content.ContentValues;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab03_22_.Model.DatabaseHandler;
import com.example.lab03_22_.Model.Student;
import com.example.lab03_22_.Model.StudentAdapter;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private DatabaseHandler db;
    private RecyclerView rv_student;
    private ArrayList<Student> students;
    private StudentAdapter custom_adapter;
    private EditText et_id;
    private EditText et_name;
    private EditText et_class;
    Button btn_insert;
    Button btn_delete;
    Button btn_update;
    Button btn_query;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(v.getPaddingLeft(), systemBars.top, v.getPaddingRight(), systemBars.bottom);
            return insets;
        });
        db = new DatabaseHandler(this);

        rv_student = findViewById(R.id.rv_student);
        students = new ArrayList<Student>();
        custom_adapter = new StudentAdapter(this, students);

        et_id = findViewById(R.id.et_id);
        et_name = findViewById(R.id.et_name);
        et_class = findViewById(R.id.et_class);

        btn_insert = findViewById(R.id.btn_insert);
        btn_delete = findViewById(R.id.btn_delete);
        btn_update = findViewById(R.id.btn_update);
        btn_query = findViewById(R.id.btn_query);

        testCRUD();
        initFillInContainer();
        initRVContainer();
    }

    private void initFillInContainer() {
        btn_insert.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String id = et_id.getText().toString();
                String name = et_name.getText().toString();
                String class_id = et_class.getText().toString();

                Student obj = new Student(id, name, class_id);
                students.add(obj);

                custom_adapter.notifyDataSetChanged();
                resetEditText();
                
                db.open();
                db.addStudent(obj);
                db.close();

                Toast.makeText(getApplicationContext(), "Added student successfully", Toast.LENGTH_LONG).show();
            }
        });
        btn_delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String id = et_id.getText().toString();
                String name = et_name.getText().toString();
                String class_id = et_class.getText().toString();

                Student obj = new Student(id, name, class_id);
                for (int i = 0; i < students.size(); i++) {
                    if (students.get(i).get_id().equals(id)) {
                        students.remove(i);
                        break;
                    }
                }

                custom_adapter.notifyDataSetChanged();
                resetEditText();

                db.open();
                db.deleteStudent(obj);
                db.close();

                Toast.makeText(getApplicationContext(), "Delete student successfully", Toast.LENGTH_LONG).show();
            }
        });
        btn_update.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String id = et_id.getText().toString();
                String name = et_name.getText().toString();
                String class_id = et_class.getText().toString();

                Student obj = new Student(id, name, class_id);
                for (int i = 0; i < students.size(); i++) {
                    if (students.get(i).get_id().equals(id)) {
                        students.set(i, obj); // thay object cũ bằng object mới
                        break;
                    }
                }

                custom_adapter.notifyDataSetChanged();
                resetEditText();

                db.open();
                db.updateStudent(obj);
                db.close();

                Toast.makeText(getApplicationContext(), "Update student successfully", Toast.LENGTH_LONG).show();
            }
        });
        btn_query.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String id = et_id.getText().toString();
                String name = et_name.getText().toString();
                String class_id = et_class.getText().toString();

                db.open();

                students.clear();

                if (id.isBlank() && name.isBlank() && class_id.isBlank()) {
                    students.addAll(db.getAllStudents());
                } else {
                    Student s = db.getStudent(id);
                    if (s != null) {
                        students.add(s);
                    }
                }

                custom_adapter.notifyDataSetChanged();
                db.close();

                resetEditText();
                Toast.makeText(getApplicationContext(), "Query student(s) successfully", Toast.LENGTH_LONG).show();
            }
        });
    }
    private void initRVContainer() {
        rv_student.setAdapter(custom_adapter);
        rv_student.setLayoutManager(new LinearLayoutManager(this));
    }

    private void resetEditText() {
        et_id.setText("");
        et_name.setText("");
        et_class.setText("");
    }
    private void testCRUD() {
        db = new DatabaseHandler(MainActivity.this);
        db.open();

        /**
         * CRUD Operations
         * */
        // 1. Inserting Students (CREATE)
        Log.d("[CRUD]", "Inserting ...");
        db.addStudent(new Student("23521743", "Nguyen Quang Tung", "MMTT2023.3"));
        db.addStudent(new Student("23521525", "Nguyen Minh Thong", "MMTT2023.3"));
        db.addStudent(new Student("23521572", "Le Quang Tien", "MMTT2023.3"));
        db.addStudent(new Student("23521744", "Nguyen Thanh Tung", "MMTT2023.3"));

        // 2. Reading all studentss (READ)
        Log.d("[CRUD]", "Reading all students..");
        logAllStudents(db);

        // 3. Updating a student (UPDATE)
        Log.d("[CRUD]", "Updating student with ID 1...");
        Student studentToUpdate = new Student("23521525", "jenny the bus master", "Bus 150");
        db.updateStudent(studentToUpdate);

        // 4. Getting a single student (READ)
        Log.d("[CRUD]", "Getting student with ID 23521743...");
        Student student1 = db.getStudent("23521743");
        ContentValues cv1 = student1.getContentValues("id", "name", "class_id");
        Log.d("[Student]", "ID: " + cv1.getAsString("id") + ", Name: " + cv1.getAsString("name") + ", Class: " + cv1.getAsString("class_id"));

        // 5. Deleting a student (DELETE)
        Log.d("[CRUD]", "Deleting student with ID 23521744...");
        Student studentToDelete = new Student("23521744", "Nguyen Thanh Tung", "MMTT2023.3");
        db.deleteStudent(studentToDelete);

        // 6. Reading all students again to verify
        Log.d("[CRUD]", "Reading all students after UPDATE and DELETE..");
        logAllStudents(db);

        db.close_and_erase();
    }
    private void logAllStudents(DatabaseHandler db) {
        ArrayList<Student> students = db.getAllStudents();
        for (Student st : students) {
            ContentValues valueEntry = st.getContentValues("id", "name", "class_id");
            String log = "Id: " + valueEntry.getAsString("id") +
                    ", Name: " + valueEntry.getAsString("name") +
                    ", Class: " + valueEntry.getAsString("class_id");
            Log.d("[student]", log);
        }
    }
}