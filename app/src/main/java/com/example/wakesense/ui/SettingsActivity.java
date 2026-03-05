package com.example.wakesense.ui;

import android.os.Bundle;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.wakesense.R;
import com.example.wakesense.util.PreferencesManager;
import java.util.Locale;

public class SettingsActivity extends AppCompatActivity {
    private PreferencesManager prefs;
    private TextView valueText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefs = new PreferencesManager(this);
        valueText = findViewById(R.id.accel_value_text);
        SeekBar bar = findViewById(R.id.accel_seek_bar);

        float cur = prefs.getAccelSensitivity();
        valueText.setText(String.format(Locale.US, "%.1f g", cur));
        bar.setProgress((int) (cur * 10));

        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int p, boolean f) {
                float v = p / 10f;
                valueText.setText(String.format(Locale.US, "%.1f g", v));
                prefs.setAccelSensitivity(v);
            }

            @Override
            public void onStartTrackingTouch(SeekBar sb) {}

            @Override
            public void onStopTrackingTouch(SeekBar sb) {}
        });

        android.widget.EditText whitelistEdit = findViewById(R.id.edit_whitelist);
        whitelistEdit.setText(prefs.getWhitelistPackages());
        whitelistEdit.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                prefs.setWhitelistPackages(s.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }
}
