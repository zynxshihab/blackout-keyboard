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
        try {
            setContentView(R.layout.activity_main);

            try {
                engine = new BanglaEngine(this);
            } catch (Exception e) {
                Toast.makeText(this, "Engine warning: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }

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

            if (swVib != null) swVib.setChecked(prefs.getBoolean("vib_enabled", true));
            if (swSnd != null) swSnd.setChecked(prefs.getBoolean("sound_enabled", true));
            themeIndex = prefs.getInt("theme_index", 0) % THEMES.length;
            if (btnTheme != null) btnTheme.setText(THEMES[themeIndex]);
            if (tvCount != null) {
                int count = (engine != null) ? engine.getCustomWordCount() : 0;
                tvCount.setText("Custom words saved: " + count);
            }

            if (btnEnable != null) {
                btnEnable.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));
                    }
                });
            }

            if (btnSwitch != null) {
                btnSwitch.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                        if (imm != null) imm.showInputMethodPicker();
                    }
                });
            }

            if (btnUpdate != null && tvUpdateStatus != null) {
                btnUpdate.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        updateChecker.checkForUpdate(new UpdateChecker.UpdateCallback() {
                            @Override public void onStatus(String statusText) {
                                tvUpdateStatus.setText(statusText);
                            }
                        });
                    }
                });
            }

            if (swVib != null) {
                swVib.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        prefs.edit().putBoolean("vib_enabled", isChecked).apply();
                    }
                });
            }

            if (swSnd != null) {
                swSnd.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                    @Override public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        prefs.edit().putBoolean("sound_enabled", isChecked).apply();
                    }
                });
            }

            if (btnTheme != null) {
                btnTheme.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        themeIndex = (themeIndex + 1) % THEMES.length;
                        prefs.edit().putInt("theme_index", themeIndex).apply();
                        btnTheme.setText(THEMES[themeIndex]);
                    }
                });
            }

            if (btnAdd != null && etEn != null && etBn != null && tvCount != null) {
                btnAdd.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        String en = etEn.getText().toString().trim();
                        String bn = etBn.getText().toString().trim();
                        if (en.isEmpty() || bn.isEmpty()) {
                            Toast.makeText(MainActivity.this, "Enter both Banglish and Bangla", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (engine != null) {
                            engine.addCustomWord(en, bn);
                            tvCount.setText("Custom words saved: " + engine.getCustomWordCount());
                        }
                        etEn.setText("");
                        etBn.setText("");
                        Toast.makeText(MainActivity.this, "Saved: " + en + " → " + bn, Toast.LENGTH_SHORT).show();
                    }
                });
            }
        } catch (Exception e) {
            Toast.makeText(this, "Startup error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
                          }
