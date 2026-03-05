package com.example.wakesense.ui;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.wakesense.R;
import java.util.Locale;

public class SensorDashboardActivity extends AppCompatActivity implements SensorEventListener {
    private SensorManager sm;
    private TextView accelText, lightText, sensitivityText;
    private android.widget.ProgressBar noiseMeter;
    private com.example.wakesense.util.PreferencesManager prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sensor_dashboard);
        accelText = findViewById(R.id.dashboard_accel);
        lightText = findViewById(R.id.dashboard_light);
        sensitivityText = findViewById(R.id.dashboard_sensitivity);
        noiseMeter = findViewById(R.id.accel_meter);
        sm = (SensorManager) getSystemService(SENSOR_SERVICE);
        prefs = new com.example.wakesense.util.PreferencesManager(this);
        
        if (prefs != null) {
            sensitivityText.setText(String.format(Locale.US, "System Sensitivity: %.2fg", prefs.getAccelSensitivity()));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        sm.registerListener(this, sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER), SensorManager.SENSOR_DELAY_UI);
        sm.registerListener(this, sm.getDefaultSensor(Sensor.TYPE_LIGHT), SensorManager.SENSOR_DELAY_UI);
    }

    @Override
    protected void onPause() {
        super.onPause();
        sm.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent e) {
        if (e.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float x = e.values[0];
            float y = e.values[1];
            float z = e.values[2];
            accelText.setText(String.format(Locale.US, "Accelerometer:\nX: %.2f\nY: %.2f\nZ: %.2f", x, y, z));
            
            float mag = (float) Math.abs(Math.sqrt(x*x + y*y + z*z) - SensorManager.GRAVITY_EARTH);
            int progress = (int) (mag * 25); // Scale it for visibility 
            if (noiseMeter != null) {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                    noiseMeter.setProgress(Math.min(100, progress), true);
                } else {
                    noiseMeter.setProgress(Math.min(100, progress));
                }
            }
        } else if (e.sensor.getType() == Sensor.TYPE_LIGHT) {
            lightText.setText(String.format(Locale.US, "Light Sensor:\n%.2f Lux", e.values[0]));
        }
    }

    @Override
    public void onAccuracyChanged(Sensor s, int a) {
    }
}
