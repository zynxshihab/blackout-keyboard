package com.blackout.keyboard;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private static final String PREFS_NAME = "blackout_kb_prefs";
    private static final String[] THEMES = {
        "Theme: BLACKOUT Crimson (#FF0040)",
        "Theme: Blood Red (#FF1744)",
        "Theme: Cyber Violet (#D500F9)"
    };

    private BanglaEngine engine;
    private UpdateChecker updateChecker;
    private int themeIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        engine = new BanglaEngine(this);
        updateChecker = new UpdateChecker(this);
        final SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        Button btnEnable = (Button) findViewById(R.id.btn_enable_ime);
        Button btnSwitch = (Button) findViewById(R.id.btn_switch_ime);
        Button btnUpdate = (Button) findViewById(R.id.btn_check_update);
        final TextView tvUpdateStatus = (TextView) findViewById(R.id.tv_update_status);

        Switch swVib = (Switch) findViewById(R.id.sw_vibration);
        Switch swSnd = (Switch) findViewById(R.id.sw_sound);
        final Button btnTheme = (Button) findViewById(R.id.btn_theme_cycle);
        final EditText etEn = (EditText) findViewById(R.id.et_dict_en);
        final EditText etBn = (EditText) findViewById(R.id.et_dict_bn);
        Button btnAdd = (Button) findViewById(R.id.btn_dict_add);
        final TextView tvCount = (TextView) findViewById(R.id.tv_dict_count);

        swVib.setChecked(prefs.getBoolean("vib_enabled", true));
        swSnd.setChecked(prefs.getBoolean("sound_enabled", true));
        themeIndex = prefs.getInt("theme_index", 0) % THEMES.length;
        btnTheme.setText(THEMES[themeIndex]);
        tvCount.setText("Custom words saved: " + engine.getCustomWordCount());

        btnEnable.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));
            }
        });

        btnSwitch.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.showInputMethodPicker();
            }
        });

        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                updateChecker.checkForUpdate(new UpdateChecker.UpdateCallback() {
                    @Override public void onStatus(String statusText) {
                        tvUpdateStatus.setText(statusText);
                    }
                });
            }
        });

        swVib.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                prefs.edit().putBoolean("vib_enabled", isChecked).apply();
            }
        });

        swSnd.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                prefs.edit().putBoolean("sound_enabled", isChecked).apply();
            }
        });

        btnTheme.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                themeIndex = (themeIndex + 1) % THEMES.length;
                prefs.edit().putInt("theme_index", themeIndex).apply();
                btnTheme.setText(THEMES[themeIndex]);
            }
        });

        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String en = etEn.getText().toString().trim();
                String bn = etBn.getText().toString().trim();
                if (en.isEmpty() || bn.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Enter both Banglish and Bangla", Toast.LENGTH_SHORT).show();
                    return;
                }
                engine.addCustomWord(en, bn);
                etEn.setText("");
                etBn.setText("");
                tvCount.setText("Custom words saved: " + engine.getCustomWordCount());
                Toast.makeText(MainActivity.this, "Saved: " + en + " → " + bn, Toast.LENGTH_SHORT).show();
            }
        });
    }
                    }
