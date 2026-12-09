
package com.example.studentregistrationform;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "students")
public class Student {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String studentName;
    public String registrationNumber;
    public String email;
    public String gender;
    public String school;
    public String department;
    public String programme;
    public String studyMode;
    public boolean notificationsEnabled;

    public Student(
            String studentName,
            String registrationNumber,
            String email,
            String gender,
            String school,
            String department,
            String programme,
            String studyMode,
            boolean notificationsEnabled
    ) {
        this.studentName = studentName;
        this.registrationNumber = registrationNumber;
        this.email = email;
        this.gender = gender;
        this.school = school;
        this.department = department;
        this.programme = programme;
        this.studyMode = studyMode;
        this.notificationsEnabled = notificationsEnabled;
    }
}
