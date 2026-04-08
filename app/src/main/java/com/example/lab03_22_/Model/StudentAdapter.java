package com.example.lab03_22_.Model;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab03_22_.R;

import java.util.ArrayList;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.ViewHolder> {
    private Activity context;
    private final ArrayList<Student> students;

    public StudentAdapter(Activity context, ArrayList<Student> objs) {
        this.context = context;
        this.students = objs;
    }
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int ViewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View studentView = inflater.inflate(R.layout.item_student, parent,
                false);
        return new ViewHolder(studentView);
    }
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Student obj = students.get(position);
        if (obj.getString() != null) {
            holder.tv_student.setText(obj.getString());
        }

        if (position % 2 != 0) {
            holder.tv_student.setBackgroundResource(R.color.light_purple);
        }
    }
    @Override
    public int getItemCount() { return students.size(); }
    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView tv_student;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tv_student = itemView.findViewById(R.id.tv_student);
        }
    }
}
