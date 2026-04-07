package com.example.medianotesapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.work.*;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    // UI
    private EditText etTitle, etDescription;
    private Spinner  spinnerPriority;
    private ImageView ivPreview;
    private Button   btnCapture, btnGallery, btnSave, btnViewNotes;

    // DB
    private DatabaseHelper dbHelper;

    // Image
    private String currentImagePath = "";
    private Uri    cameraImageUri;

    // Sensor
    private SensorManager sensorManager;
    private Sensor        accelerometer;
    private long          lastShakeTime = 0;
    private static final float SHAKE_THRESHOLD = 12.0f;

    // ── Activity Result Launchers ────────────────────────────────────────────

    private final ActivityResultLauncher<Uri> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (success && cameraImageUri != null) {
                    currentImagePath = cameraImageUri.toString();
                    ivPreview.setImageURI(cameraImageUri);
                    Toast.makeText(this, "Image captured!", Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<String> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    currentImagePath = uri.toString();
                    ivPreview.setImageURI(uri);
                    Toast.makeText(this, "Image selected!", Toast.LENGTH_SHORT).show();
                }
            });

    // ── Lifecycle ────────────────────────────────────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        NotificationHelper.createNotificationChannel(this);
        setContentView(R.layout.activity_main);

        initViews();
        setupSpinner();
        setupDatabase();
        setupSensor();
        requestPermissions();
        scheduleNotificationWorker();

        // Button listeners
        btnCapture.setOnClickListener(v -> openCamera());
        btnGallery.setOnClickListener(v -> galleryLauncher.launch("image/*"));
        btnSave.setOnClickListener(v -> saveNote());
        btnViewNotes.setOnClickListener(v ->
                startActivity(new Intent(this, ViewNotesActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (accelerometer != null)
            sensorManager.registerListener(this, accelerometer,
                    SensorManager.SENSOR_DELAY_NORMAL);
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    // ── Init ─────────────────────────────────────────────────────────────────

    private void initViews() {
        etTitle         = findViewById(R.id.etTitle);
        etDescription   = findViewById(R.id.etDescription);
        spinnerPriority = findViewById(R.id.spinnerPriority);
        ivPreview       = findViewById(R.id.ivPreview);
        btnCapture      = findViewById(R.id.btnCapture);
        btnGallery      = findViewById(R.id.btnGallery);
        btnSave         = findViewById(R.id.btnSave);
        btnViewNotes    = findViewById(R.id.btnViewNotes);
    }

    private void setupSpinner() {
        String[] priorities = {"Low", "Medium", "High", "Critical"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, priorities);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(adapter);
    }

    private void setupDatabase() {
        dbHelper = new DatabaseHelper(this);
    }

    private void setupSensor() {
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null)
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
    }

    // ── Permissions ──────────────────────────────────────────────────────────

    private void requestPermissions() {
        // Camera permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA}, 101);
        }
        // Notification permission (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS}, 102);
            }
        }
        // Storage permission (Android 12 and below)
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 103);
            }
        }
    }

    // ── Camera ───────────────────────────────────────────────────────────────

    private void openCamera() {
        try {
            File photoFile = createImageFile();
            cameraImageUri = FileProvider.getUriForFile(
                    this,
                    "com.example.medianotesapp.fileprovider",
                    photoFile
            );
            cameraLauncher.launch(cameraImageUri);
        } catch (IOException e) {
            Toast.makeText(this, "Error creating image file", Toast.LENGTH_SHORT).show();
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                .format(new Date());
        String imageFileName = "NOTE_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(imageFileName, ".jpg", storageDir);
        currentImagePath = image.getAbsolutePath();
        return image;
    }

    // ── Save Note ────────────────────────────────────────────────────────────

    private void saveNote() {
        String title    = etTitle.getText().toString().trim();
        String desc     = etDescription.getText().toString().trim();
        String priority = spinnerPriority.getSelectedItem().toString();
        String date     = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",
                Locale.getDefault()).format(new Date());

        if (title.isEmpty()) {
            etTitle.setError("Title is required");
            etTitle.requestFocus();
            return;
        }

        long result = dbHelper.insertNote(title, desc, currentImagePath, date, priority);

        if (result != -1) {
            Toast.makeText(this, "✅ Note saved successfully!", Toast.LENGTH_SHORT).show();
            clearFields();
        } else {
            Toast.makeText(this, "❌ Failed to save note", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearFields() {
        etTitle.setText("");
        etDescription.setText("");
        spinnerPriority.setSelection(0);
        ivPreview.setImageDrawable(null);
        currentImagePath = "";
    }

    // ── WorkManager Notification Scheduler ───────────────────────────────────

    private void scheduleNotificationWorker() {
        PeriodicWorkRequest workRequest =
                new PeriodicWorkRequest.Builder(
                        NotesWorker.class,
                        15, TimeUnit.MINUTES   // minimum interval allowed by WorkManager
                )
                        .build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "NotesReminderWork",
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
        );
    }

    // ── Accelerometer / Shake ────────────────────────────────────────────────

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_ACCELEROMETER) return;

        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];

        double acceleration = Math.sqrt(x * x + y * y + z * z)
                - SensorManager.GRAVITY_EARTH;

        if (acceleration > SHAKE_THRESHOLD) {
            long now = System.currentTimeMillis();
            if (now - lastShakeTime > 1500) {   // debounce 1.5 seconds
                lastShakeTime = now;
                Toast.makeText(this,
                        "📳 Device motion detected! Go to View Notes to refresh.",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Not needed
    }
}