package com.example.medianotesapp;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ViewNotesActivity extends AppCompatActivity
        implements SensorEventListener {

    // UI
    private RecyclerView recyclerView;
    private TextView     tvNoteCount, tvEmpty;

    // Data
    private NotesAdapter  adapter;
    private DatabaseHelper dbHelper;
    private List<Note>    noteList;

    // Sensor
    private SensorManager sensorManager;
    private Sensor        accelerometer;
    private long          lastShakeTime = 0;
    private static final float SHAKE_THRESHOLD = 12.0f;

    // ── Lifecycle ────────────────────────────────────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_notes);

        // Back button in action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("My Notes");
        }

        initViews();
        setupDatabase();
        setupRecyclerView();
        setupSensor();
        loadNotes();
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

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    // ── Init ─────────────────────────────────────────────────────────────────

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        tvNoteCount  = findViewById(R.id.tvNoteCount);
        tvEmpty      = findViewById(R.id.tvEmpty);
    }

    private void setupDatabase() {
        dbHelper = new DatabaseHelper(this);
    }

    private void setupRecyclerView() {
        noteList = dbHelper.getAllNotes();
        adapter  = new NotesAdapter(this, noteList, this::onDeleteNote);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void setupSensor() {
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null)
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
    }

    // ── Load / Refresh Notes ─────────────────────────────────────────────────

    private void loadNotes() {
        noteList = dbHelper.getAllNotes();
        adapter.updateList(noteList);

        int count = noteList.size();
        tvNoteCount.setText(count + (count == 1 ? " note" : " notes"));

        if (count == 0) {
            tvEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    // ── Delete Note ──────────────────────────────────────────────────────────

    private void onDeleteNote(Note note, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Note")
                .setMessage("Are you sure you want to delete \"" + note.getTitle() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean deleted = dbHelper.deleteNote(note.getId());
                    if (deleted) {
                        Toast.makeText(this, "🗑 Note deleted", Toast.LENGTH_SHORT).show();
                        loadNotes();
                    } else {
                        Toast.makeText(this, "Failed to delete note", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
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
            if (now - lastShakeTime > 1500) {
                lastShakeTime = now;
                Toast.makeText(this,
                        "📳 Device motion detected! Refreshing notes...",
                        Toast.LENGTH_SHORT).show();
                loadNotes();  // refresh the list on shake
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Not needed
    }
}