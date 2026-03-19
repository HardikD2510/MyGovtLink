package com.example.mygovtlink;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ComplaintActivity extends AppCompatActivity {
    private Spinner spinnerDepartment, spinnerAuthority;
    private TextInputEditText etComplaint;
    private MaterialButton btnSubmit, btnSelectImage, btnGetLocation;
    private ImageView ivSelectedImage;
    private TextView tvUploadHint, tvLocationDisplay;

    private Map<String, String[]> authorityMap;
    private Uri imageUri;
    private String currentPhotoPath;
    private String currentLocationStr = "Unknown Location";

    private FusedLocationProviderClient fusedLocationClient;

    private String[] departments = {"Electricity", "Roadways", "Water Pipeline", "Waste Mgmt", "Public Health", "Public Safety"};

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fineLocationGranted = result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                Boolean coarseLocationGranted = result.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false);
                if (fineLocationGranted != null && fineLocationGranted) {
                    getLastLocation();
                } else if (coarseLocationGranted != null && coarseLocationGranted) {
                    getLastLocation();
                } else {
                    Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<String> cameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    openCamera();
                } else {
                    Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<Intent> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    showImagePreview();
                }
            });

    private final ActivityResultLauncher<String> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    imageUri = uri;
                    showImagePreview();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complaint);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        spinnerDepartment = findViewById(R.id.spinnerDepartment);
        spinnerAuthority = findViewById(R.id.spinnerAuthority);
        etComplaint = findViewById(R.id.etComplaint);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        btnGetLocation = findViewById(R.id.btnGetLocation);
        ivSelectedImage = findViewById(R.id.ivSelectedImage);
        tvUploadHint = findViewById(R.id.tvUploadHint);
        tvLocationDisplay = findViewById(R.id.tvLocationDisplay);

        initAuthorityData();

        ArrayAdapter<String> deptAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, departments);
        spinnerDepartment.setAdapter(deptAdapter);

        spinnerDepartment.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateAuthoritySpinner(departments[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        String selectedDept = getIntent().getStringExtra("selected_dept");
        if (selectedDept != null) {
            for (int i = 0; i < departments.length; i++) {
                if (departments[i].equals(selectedDept)) {
                    spinnerDepartment.setSelection(i);
                    break;
                }
            }
        }

        String emergencyType = getIntent().getStringExtra("emergency_type");
        if (emergencyType != null) {
            etComplaint.setText(emergencyType + ": ");
            etComplaint.setSelection(etComplaint.getText().length());
        }

        // Automatic Detection
        etComplaint.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String text = s.toString();
                String detectedDept = detectDepartment(text);
                if (detectedDept != null) {
                    for (int i = 0; i < departments.length; i++) {
                        if (departments[i].equals(detectedDept)) {
                            spinnerDepartment.setSelection(i);
                            break;
                        }
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnSelectImage.setOnClickListener(v -> showImageOptions());
        btnGetLocation.setOnClickListener(v -> requestLocationPermission());
        btnSubmit.setOnClickListener(v -> submitComplaintLocally());

        requestLocationPermission();
    }

    private String detectDepartment(String text) {
        String input = text.toLowerCase();
        
        if (input.contains("street light") || input.contains("wire") || input.contains("power") || 
            input.contains("electricity") || input.contains("transformer") || input.contains("shock") ||
            input.contains("meter") || input.contains("fuse")) {
            return "Electricity";
        }
        
        if (input.contains("water pipe") || input.contains("leak") || input.contains("sewage") || 
            input.contains("drain") || input.contains("tap") || input.contains("pipeline") ||
            input.contains("water supply")) {
            return "Water Pipeline";
        }

        if (input.contains("pothole") || input.contains("road") || input.contains("pavement") || 
            input.contains("street") || input.contains("highway") || input.contains("asphalt") ||
            input.contains("speed breaker")) {
            return "Roadways";
        }

        if (input.contains("garbage") || input.contains("trash") || input.contains("waste") || 
            input.contains("dustbin") || input.contains("cleanliness") || input.contains("sweep") ||
            input.contains("litter") || input.contains("dump")) {
            return "Waste Mgmt";
        }

        if (input.contains("hospital") || input.contains("clinic") || input.contains("health") || 
            input.contains("medicine") || input.contains("doctor") || input.contains("disease") ||
            input.contains("fever") || input.contains("vaccination")) {
            return "Public Health";
        }

        if (input.contains("theft") || input.contains("police") || input.contains("safety") || 
            input.contains("crime") || input.contains("harassment") || input.contains("patrol") ||
            input.contains("emergency") || input.contains("robbery")) {
            return "Public Safety";
        }
        
        return null;
    }

    private String detectPriority(String text) {
        String input = text.toLowerCase();
        
        // Emergency/High Priority Keywords
        if (input.contains("fire") || input.contains("gas leak") || input.contains("electric spark") || 
            input.contains("accident") || input.contains("explosion") || input.contains("medical emergency")) {
            return "HIGH 🚨";
        }
        
        // Medium Priority Keywords
        if (input.contains("leak") || input.contains("overflow") || input.contains("block") || 
            input.contains("garbage pile") || input.contains("broken pipe")) {
            return "MEDIUM";
        }
        
        // Default / Low Priority
        return "LOW";
    }

    private void requestLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        } else {
            getLastLocation();
        }
    }

    @SuppressLint("MissingPermission")
    private void getLastLocation() {
        tvLocationDisplay.setText("Detecting location...");
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, new OnSuccessListener<Location>() {
                    @Override
                    public void onSuccess(Location location) {
                        if (location != null) {
                            currentLocationStr = "Lat: " + String.format(Locale.US, "%.4f", location.getLatitude()) +
                                    ", Long: " + String.format(Locale.US, "%.4f", location.getLongitude());
                            tvLocationDisplay.setText(currentLocationStr);
                        } else {
                            tvLocationDisplay.setText("Location not available. Ensure GPS is ON.");
                        }
                    }
                });
    }

    private void showImageOptions() {
        String[] options = {"Take Photo", "Choose from Gallery"};
        new AlertDialog.Builder(this)
                .setTitle("Select Image")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        checkCameraPermission();
                    } else {
                        galleryLauncher.launch("image/*");
                    }
                })
                .show();
    }

    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void openCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        File photoFile = null;
        try {
            photoFile = createImageFile();
        } catch (IOException ex) {
            Toast.makeText(this, "Error creating file", Toast.LENGTH_SHORT).show();
        }
        if (photoFile != null) {
            imageUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", photoFile);
            takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri);
            cameraLauncher.launch(takePictureIntent);
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(imageFileName, ".jpg", storageDir);
        currentPhotoPath = image.getAbsolutePath();
        return image;
    }

    private void showImagePreview() {
        ivSelectedImage.setVisibility(View.VISIBLE);
        ivSelectedImage.setImageURI(imageUri);
        tvUploadHint.setText("Image attached successfully");
    }

    private void submitComplaintLocally() {
        String description = etComplaint.getText().toString().trim();
        if (description.isEmpty()) {
            etComplaint.setError("Please describe your issue");
            return;
        }

        btnSubmit.setEnabled(false);
        btnSubmit.setText("Submitting...");

        new android.os.Handler().postDelayed(() -> {
            saveComplaintLocally(imageUri != null ? currentPhotoPath : null);
        }, 1500);
    }

    private void saveComplaintLocally(String imageUrl) {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String phone = prefs.getString("phone", "Unknown");

        String department = spinnerDepartment.getSelectedItem().toString();
        String description = etComplaint.getText().toString().trim();
        String status = "Pending";
        String priority = detectPriority(description);

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        long id = dbHelper.insertComplaint("User_"+phone, department, description, currentLocationStr, status, imageUrl, priority);

        if (id != -1) {
            if (priority.contains("HIGH")) {
                Toast.makeText(this, "Emergency! High priority complaint registered.", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Complaint submitted (" + priority + ") successfully!", Toast.LENGTH_LONG).show();
            }
        }
        
        finish();
    }

    private void initAuthorityData() {
        authorityMap = new HashMap<>();
        authorityMap.put("Electricity", new String[]{"Local Electrician 1 (9876543210)", "Sub-Divisional Officer (SDO)", "Executive Engineer (XEN)"});
        authorityMap.put("Roadways", new String[]{"Maintenance Staff 1 (9123456780)", "Assistant Engineer (AE)", "Executive Engineer (PWD)"});
        authorityMap.put("Water Pipeline", new String[]{"Local Plumber 1 (9988776655)", "Junior Engineer (JE)", "Executive Engineer (Water Works)"});
        authorityMap.put("Waste Mgmt", new String[]{"Sanitary Worker 1 (7766554433)", "Sanitary Inspector", "Municipal Commissioner"});
        authorityMap.put("Public Health", new String[]{"Health Volunteer 1 (9000011111)", "Medical Officer", "Chief Medical Officer (CMO)"});
        authorityMap.put("Public Safety", new String[]{"Patrol Officer 1 (9222233333)", "Inspector (SHO)", "Deputy Commissioner (DC)"});
    }

    private void updateAuthoritySpinner(String department) {
        String[] authorities = authorityMap.get(department);
        if (authorities == null) authorities = new String[]{"Select Department First"};
        ArrayAdapter<String> authAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, authorities);
        spinnerAuthority.setAdapter(authAdapter);
    }
}
