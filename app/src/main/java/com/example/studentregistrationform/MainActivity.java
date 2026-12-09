
package com.example.studentregistrationform;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Patterns;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    // Photo variables
    private ImageView studentPhoto;
    private Button takePhotoButton, selectGalleryButton;
    private Uri studentPhotoUri;

    // 1. Camera launcher
    private final ActivityResultLauncher<Intent> cameraLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK
                                && result.getData() != null) {

                            Bundle extras = result.getData().getExtras();

                            if (extras != null) {
                                Bitmap bitmap =
                                        (Bitmap) extras.get("data");

                                if (bitmap != null) {
                                    try {
                                        File photoFile = new File(
                                                getCacheDir(),
                                                "camera_photo.jpg"
                                        );

                                        try (FileOutputStream output =
                                                     new FileOutputStream(photoFile)) {

                                            bitmap.compress(
                                                    Bitmap.CompressFormat.JPEG,
                                                    90,
                                                    output
                                            );
                                        }

                                        cropImage(Uri.fromFile(photoFile));

                                    } catch (IOException e) {
                                        Toast.makeText(
                                                MainActivity.this,
                                                "Could not save photograph",
                                                Toast.LENGTH_SHORT
                                        ).show();
                                    }
                                }
                            }
                        }
                    }
            );

    // 2. Gallery launcher
    private final ActivityResultLauncher<String> galleryLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.GetContent(),
                    uri -> {
                        if (uri != null) {
                            cropImage(uri);
                        }
                    }
            );

    // 3. Crop result launcher
    private final ActivityResultLauncher<Intent> cropLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {

                        if (result.getResultCode() == RESULT_OK
                                && result.getData() != null) {

                            studentPhotoUri =
                                    UCrop.getOutput(result.getData());

                            if (studentPhotoUri != null) {
                                studentPhoto.setImageURI(studentPhotoUri);
                            }

                        } else {

                            Throwable error = null;

                            if (result.getData() != null) {
                                error = UCrop.getError(result.getData());
                            }

                            Toast.makeText(
                                    MainActivity.this,
                                    error != null
                                            ? error.toString()
                                            : "Cropping cancelled or failed. Result code: "
                                            + result.getResultCode(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );

    // Open the cropping screen
    private void cropImage(Uri sourceUri) {

        File destinationFile = new File(
                getCacheDir(),
                "cropped_student_photo.jpg"
        );

        if (destinationFile.exists()) {
            destinationFile.delete();
        }

        Uri destinationUri = Uri.fromFile(destinationFile);

        Intent cropIntent = UCrop.of(sourceUri, destinationUri)
                .withAspectRatio(1, 1)
                .withMaxResultSize(800, 800)
                .getIntent(this);

        cropLauncher.launch(cropIntent);

    }

    // Registration form variables
    EditText studentName, regNumber, email;

    RadioGroup genderGroup, studyModeGroup;

    Spinner schoolSpinner, departmentSpinner, programmeSpinner;

    Switch notificationSwitch;

    Button submitButton, viewStudentsButton;

    Map<String, ArrayList<String>> departments =
            new LinkedHashMap<>();

    Map<String, ArrayList<String>> programmes =
            new LinkedHashMap<>();

    boolean loadingDepartments = false;

    StudentDatabase studentDatabase;

    ExecutorService databaseExecutor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        // Connect photo views
        studentPhoto = findViewById(R.id.studentPhoto);

        takePhotoButton = findViewById(R.id.takePhotoButton);

        selectGalleryButton =
                findViewById(R.id.selectGalleryButton);

        // Open camera
        takePhotoButton.setOnClickListener(v -> {

            Intent cameraIntent =
                    new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

            cameraLauncher.launch(cameraIntent);
        });

        // Open gallery
        selectGalleryButton.setOnClickListener(v -> {

            galleryLauncher.launch("image/*");
        });

        // Connect registration fields
        studentName = findViewById(R.id.studentName);

        regNumber = findViewById(R.id.regNumber);

        email = findViewById(R.id.email);

        genderGroup = findViewById(R.id.genderGroup);

        studyModeGroup = findViewById(R.id.studyModeGroup);

        schoolSpinner = findViewById(R.id.schoolSpinner);

        departmentSpinner = findViewById(R.id.departmentSpinner);

        programmeSpinner = findViewById(R.id.programmeSpinner);

        notificationSwitch =
                findViewById(R.id.notificationSwitch);

        submitButton = findViewById(R.id.submitButton);

        viewStudentsButton =
                findViewById(R.id.viewStudentsButton);

        // Initialize database
        studentDatabase =
                StudentDatabase.getDatabase(getApplicationContext());

        setupData();

        setupCascadingDropdowns();

        // Submit button
        submitButton.setOnClickListener(v -> submitForm());

        // View registered students
        viewStudentsButton.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    StudentsActivity.class
            );

            startActivity(intent);
        });
    }

    // Setup school, department and programme data
    private void setupData() {

        departments.put("School of Computing", new ArrayList<>(Arrays.asList(
                "Computer Science",
                "Information Technology",
                "Software Engineering"
        )));

        departments.put("School of Business", new ArrayList<>(Arrays.asList(
                "Business Administration",
                "Accounting",
                "Economics"
        )));

        departments.put("School of Education", new ArrayList<>(Arrays.asList(
                "Educational Studies",
                "Curriculum Studies"
        )));

        programmes.put("Computer Science", new ArrayList<>(Arrays.asList(
                "BSc Computer Science",
                "Diploma in Computer Science"
        )));

        programmes.put("Information Technology", new ArrayList<>(Arrays.asList(
                "BSc Information Technology",
                "Diploma in Information Technology"
        )));

        programmes.put("Software Engineering", new ArrayList<>(Arrays.asList(
                "BSc Software Engineering"
        )));

        programmes.put("Business Administration", new ArrayList<>(Arrays.asList(
                "BSc Business Administration"
        )));

        programmes.put("Accounting", new ArrayList<>(Arrays.asList(
                "BSc Accounting"
        )));

        programmes.put("Economics", new ArrayList<>(Arrays.asList(
                "BSc Economics"
        )));

        programmes.put("Educational Studies", new ArrayList<>(Arrays.asList(
                "Bachelor of Education"
        )));

        programmes.put("Curriculum Studies", new ArrayList<>(Arrays.asList(
                "BSc Curriculum Studies"
        )));
    }

    // Setup cascading dropdowns
    private void setupCascadingDropdowns() {

        ArrayList<String> schools = new ArrayList<>();

        schools.add("Select School");

        schools.addAll(departments.keySet());

        ArrayAdapter<String> schoolAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                schools
        );

        schoolAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        schoolSpinner.setAdapter(schoolAdapter);

        setSpinner(
                departmentSpinner,
                new ArrayList<>(Arrays.asList("Select Department"))
        );

        setSpinner(
                programmeSpinner,
                new ArrayList<>(Arrays.asList("Select Programme"))
        );

        schoolSpinner.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        loadingDepartments = true;

                        ArrayList<String> departmentList =
                                new ArrayList<>();

                        departmentList.add("Select Department");

                        if (position > 0) {

                            String selectedSchool =
                                    schools.get(position);

                            departmentList.addAll(
                                    departments.get(selectedSchool)
                            );
                        }

                        setSpinner(departmentSpinner, departmentList);

                        setSpinner(
                                programmeSpinner,
                                new ArrayList<>(Arrays.asList("Select Programme"))
                        );

                        loadingDepartments = false;
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent) {
                    }
                }
        );

        departmentSpinner.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        if (loadingDepartments) {
                            return;
                        }

                        ArrayList<String> programmeList =
                                new ArrayList<>();

                        programmeList.add("Select Programme");

                        if (position > 0) {

                            String selectedDepartment =
                                    departmentSpinner
                                            .getSelectedItem()
                                            .toString();

                            if (programmes.containsKey(selectedDepartment)) {

                                programmeList.addAll(
                                        programmes.get(selectedDepartment)
                                );
                            }
                        }

                        setSpinner(programmeSpinner, programmeList);
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent) {
                    }
                }
        );
    }

    // Reusable spinner method
    private void setSpinner(
            Spinner spinner,
            ArrayList<String> items) {

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                items
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinner.setAdapter(adapter);
    }

    // Submit registration form
    private void submitForm() {

        String name = studentName.getText().toString().trim();

        String registration = regNumber.getText().toString().trim();

        String mail = email.getText().toString().trim();

        if (name.isEmpty()) {

            studentName.setError("Enter your full name");

            studentName.requestFocus();

            return;
        }

        if (registration.isEmpty()) {

            regNumber.setError("Enter your registration number");

            regNumber.requestFocus();

            return;
        }

        if (mail.isEmpty() ||
                !Patterns.EMAIL_ADDRESS.matcher(mail).matches()) {

            email.setError("Enter a valid email address");

            email.requestFocus();

            return;
        }

        if (genderGroup.getCheckedRadioButtonId() == -1) {

            Toast.makeText(
                    this,
                    "Please select gender",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (schoolSpinner.getSelectedItemPosition() == 0 ||
                departmentSpinner.getSelectedItemPosition() == 0 ||
                programmeSpinner.getSelectedItemPosition() == 0) {

            Toast.makeText(
                    this,
                    "Please complete academic selections",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (studyModeGroup.getCheckedRadioButtonId() == -1) {

            Toast.makeText(
                    this,
                    "Please select study mode",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        RadioButton selectedGender =
                findViewById(genderGroup.getCheckedRadioButtonId());

        String gender = selectedGender.getText().toString();

        RadioButton selectedStudyMode =
                findViewById(studyModeGroup.getCheckedRadioButtonId());

        String studyMode = selectedStudyMode.getText().toString();

        String school = schoolSpinner.getSelectedItem().toString();

        String department =
                departmentSpinner.getSelectedItem().toString();

        String programme =
                programmeSpinner.getSelectedItem().toString();

        boolean notificationsEnabled =
                notificationSwitch.isChecked();

        Student student = new Student(
                name,
                registration,
                mail,
                gender,
                school,
                department,
                programme,
                studyMode,
                notificationsEnabled
        );

        submitButton.setEnabled(false);

        databaseExecutor.execute(() -> {

            long result =
                    studentDatabase.studentDao().insertStudent(student);

            runOnUiThread(() -> {

                if (result > 0) {

                    ApiClient.registerStudent(
                            name,
                            registration,
                            mail,
                            (success, apiMessage) -> {

                                submitButton.setEnabled(true);

                                if (success) {

                                    Toast.makeText(
                                            MainActivity.this,
                                            "Student successfully saved and sent to webserver!",
                                            Toast.LENGTH_LONG
                                    ).show();

                                } else {

                                    Toast.makeText(
                                            MainActivity.this,
                                            "Saved locally, but server failed: "
                                                    + apiMessage,
                                            Toast.LENGTH_LONG
                                    ).show();
                                }
                            }
                    );

                } else {

                    submitButton.setEnabled(true);

                    Toast.makeText(
                            MainActivity.this,
                            "Registration could not be saved.",
                            Toast.LENGTH_LONG
                    ).show();
                }
            });
        });
    }

    @Override
    protected void onDestroy() {

        super.onDestroy();

        databaseExecutor.shutdown();
    }
}
