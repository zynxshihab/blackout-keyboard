package com.blackout.keyboard;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;

import androidx.core.content.FileProvider;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UpdateChecker {

    public interface UpdateCallback {
        void onStatus(String statusText);
    }

    private static final String VERSION_URL =
        "https://raw.githubusercontent.com/zynxshihab/blackout-keyboard/main/version.json";

    private final Activity activity;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public UpdateChecker(Activity activity) {
        this.activity = activity;
    }

    public void checkForUpdate(final UpdateCallback callback) {
        callback.onStatus("Checking online update...");
        executor.execute(new Runnable() {
            @Override public void run() {
                try {
                    URL url = new URL(VERSION_URL);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setConnectTimeout(6000);
                    conn.setReadTimeout(6000);

                    BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) {
                        sb.append(line);
                    }
                    br.close();

                    JSONObject json = new JSONObject(sb.toString());
                    final int remoteCode = json.optInt("versionCode", 1);
                    final String remoteName = json.optString("versionName", "1.0.0");
                    final String changelog = json.optString("changelog", "New update available");
                    final String apkUrl = json.optString("apkUrl", "");

                    int currentCode = 1;
                    try {
                        PackageInfo pInfo = activity.getPackageManager()
                            .getPackageInfo(activity.getPackageName(), 0);
                        currentCode = pInfo.versionCode;
                    } catch (Exception ignored) {}

                    final int localCode = currentCode;
                    mainHandler.post(new Runnable() {
                        @Override public void run() {
                            if (remoteCode > localCode && !apkUrl.isEmpty()) {
                                callback.onStatus("Update found: v" + remoteName);
                                showUpdateDialog(remoteName, changelog, apkUrl, callback);
                            } else {
                                callback.onStatus("App is up to date (Code " + localCode + ")");
                            }
                        }
                    });
                } catch (Exception e) {
                    mainHandler.post(new Runnable() {
                        @Override public void run() {
                            callback.onStatus("Update check failed (check internet or repo visibility)");
                        }
                    });
                }
            }
        });
    }

    private void showUpdateDialog(final String versionName, String changelog, final String apkUrl, final UpdateCallback callback) {
        new AlertDialog.Builder(activity)
            .setTitle("BLACKOUT† Update v" + versionName)
            .setMessage(changelog)
            .setPositiveButton("Download & Install", new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface dialog, int which) {
                    downloadAndInstallApk(apkUrl, callback);
                }
            })
            .setNegativeButton("Later", null)
            .show();
    }

    private void downloadAndInstallApk(final String apkUrl, final UpdateCallback callback) {
        callback.onStatus("Downloading APK update...");
        executor.execute(new Runnable() {
            @Override public void run() {
                try {
                    File outDir = activity.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                    if (outDir != null && !outDir.exists()) outDir.mkdirs();
                    final File apkFile = new File(outDir, "blackout-update.apk");

                    URL url = new URL(apkUrl);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setInstanceFollowRedirects(true);
                    conn.setConnectTimeout(10000);
                    conn.setReadTimeout(15000);

                    InputStream in = conn.getInputStream();
                    FileOutputStream out = new FileOutputStream(apkFile);
                    byte[] buf = new byte[4096];
                    int len;
                    while ((len = in.read(buf)) != -1) {
                        out.write(buf, 0, len);
                    }
                    out.flush();
                    out.close();
                    in.close();

                    mainHandler.post(new Runnable() {
                        @Override public void run() {
                            callback.onStatus("Download complete. Opening installer...");
                            triggerInstall(apkFile);
                        }
                    });
                } catch (Exception e) {
                    mainHandler.post(new Runnable() {
                        @Override public void run() {
                            callback.onStatus("APK download failed");
                        }
                    });
                }
            }
        });
    }

    private void triggerInstall(File apkFile) {
        Uri apkUri = FileProvider.getUriForFile(
            activity,
            activity.getPackageName() + ".fileprovider",
            apkFile
        );
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(apkUri, "application/vnd.android.package-archive");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        activity.startActivity(intent);
    }
          }
