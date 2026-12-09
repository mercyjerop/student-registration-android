package com.example.studentregistrationform;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class StudentsActivity extends AppCompatActivity {

    private RecyclerView studentsRecyclerView;
    private TextView emptyMessage;
    private StudentAdapter adapter;
    private StudentDatabase studentDatabase;
    private final ExecutorService databaseExecutor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_students);

        studentsRecyclerView = findViewById(R.id.studentsRecyclerView);
        emptyMessage = findViewById(R.id.emptyMessage);

        studentsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new StudentAdapter(new ArrayList<>(), this::deleteStudent);
        studentsRecyclerView.setAdapter(adapter);

        studentDatabase = StudentDatabase.getDatabase(getApplicationContext());

        loadStudents();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStudents();
    }

    private void loadStudents() {
        databaseExecutor.execute(() -> {
            List<Student> students = studentDatabase.studentDao().getAllStudents();
            runOnUiThread(() -> {
                if (students == null || students.isEmpty()) {
                    emptyMessage.setVisibility(View.VISIBLE);
                    studentsRecyclerView.setVisibility(View.GONE);
                } else {
                    emptyMessage.setVisibility(View.GONE);
                    studentsRecyclerView.setVisibility(View.VISIBLE);
                    adapter.setStudents(students);
                }
            });
        });
    }

    private void deleteStudent(Student student) {
        databaseExecutor.execute(() -> {
            int deletedRows = studentDatabase.studentDao().deleteStudentByRegistrationNumber(student.registrationNumber);
            runOnUiThread(() -> {
                if (deletedRows > 0) {
                    Toast.makeText(StudentsActivity.this, "Student deleted successfully", Toast.LENGTH_SHORT).show();
                    loadStudents();
                } else {
                    Toast.makeText(StudentsActivity.this, "Failed to delete student", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private interface OnDeleteClickListener {
        void onDeleteClick(Student student);
    }

    private static class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

        private List<Student> studentList;
        private final OnDeleteClickListener onDeleteClickListener;

        public StudentAdapter(List<Student> studentList, OnDeleteClickListener onDeleteClickListener) {
            this.studentList = studentList;
            this.onDeleteClickListener = onDeleteClickListener;
        }

        public void setStudents(List<Student> students) {
            this.studentList = students;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student, parent, false);
            return new StudentViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
            Student student = studentList.get(position);
            holder.itemStudentName.setText(student.studentName);

            String details = student.registrationNumber + " | " + student.email;
            holder.itemStudentDetails.setText(details);

            String programmeInfo = student.programme + " (" + student.department + ", " + student.school + ")";
            holder.itemStudentProgramme.setText(programmeInfo);

            holder.deleteStudentButton.setOnClickListener(v -> {
                if (onDeleteClickListener != null) {
                    onDeleteClickListener.onDeleteClick(student);
                }
            });
        }

        @Override
        public int getItemCount() {
            return studentList.size();
        }

        static class StudentViewHolder extends RecyclerView.ViewHolder {
            TextView itemStudentName;
            TextView itemStudentDetails;
            TextView itemStudentProgramme;
            Button deleteStudentButton;

            public StudentViewHolder(@NonNull View itemView) {
                super(itemView);
                itemStudentName = itemView.findViewById(R.id.itemStudentName);
                itemStudentDetails = itemView.findViewById(R.id.itemStudentDetails);
                itemStudentProgramme = itemView.findViewById(R.id.itemStudentProgramme);
                deleteStudentButton = itemView.findViewById(R.id.deleteStudentButton);
            }
        }
    }
}
