package com.example.studentregistrationform;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface StudentDao {

    // INSERT: Save a student
    @Insert
    long insertStudent(Student student);

    // SELECT: Retrieve all students
    @Query("SELECT * FROM students ORDER BY id DESC")
    List<Student> getAllStudents();

    // SEARCH: Find students by name
    @Query("SELECT * FROM students WHERE studentName LIKE '%' || :keyword || '%'")
    List<Student> searchStudents(String keyword);

    // UPDATE: Edit student details
    @Update
    int updateStudent(Student student);

    // DELETE: Delete all students
    @Query("DELETE FROM students")
    void deleteAllStudents();

    // DELETE: Delete one student by registration number
    @Query("DELETE FROM students WHERE registrationNumber = :regNumber")
    int deleteStudentByRegistrationNumber(String regNumber);
}
