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
    private TextView accelText, lightText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sensor_dashboard);
        accelText = findViewById(R.id.dashboard_accel);
        lightText = findViewById(R.id.dashboard_light);
        sm = (SensorManager) getSystemService(SENSOR_SERVICE);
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
            accelText.setText(String.format(Locale.US, "Accelerometer:\nX: %.2f\nY: %.2f\nZ: %.2f", e.values[0],
                    e.values[1], e.values[2]));
        } else if (e.sensor.getType() == Sensor.TYPE_LIGHT) {
            lightText.setText(String.format(Locale.US, "Light Sensor:\n%.2f Lux", e.values[0]));
        }
    }

    @Override
    public void onAccuracyChanged(Sensor s, int a) {
    }
}
