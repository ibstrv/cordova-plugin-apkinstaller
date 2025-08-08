package com.bstrv.apkinstaller;

import android.content.Intent;
import android.content.Context;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;

import androidx.core.content.FileProvider;

import org.apache.cordova.CallbackContext;
import org.apache.cordova.CordovaInterface;
import org.apache.cordova.CordovaPlugin;
import org.apache.cordova.CordovaWebView;
import org.json.JSONArray;
import org.json.JSONException;

import java.io.File;

public class ApkInstaller extends CordovaPlugin {

    private static final String TAG = "ApkInstaller";

    @Override
    public void initialize(CordovaInterface cordova, CordovaWebView webView) {
        super.initialize(cordova, webView);
        Log.d(TAG, "Initialized");
    }

    @Override
    public boolean execute(String action, JSONArray args, final CallbackContext callbackContext) throws JSONException {
        if ("install".equals(action)) {
            final String path = args.getString(0);
            cordova.getThreadPool().execute(new Runnable() {
                @Override
                public void run() {
                    installInternal(path, callbackContext);
                }
            });
            return true;
        } else if ("canRequestPackageInstalls".equals(action)) {
            boolean can = canRequestPackageInstalls(cordova.getActivity().getApplicationContext());
            callbackContext.success(can ? 1 : 0);
            return true;
        } else if ("openUnknownSourcesSettings".equals(action)) {
            openUnknownSourcesSettings();
            callbackContext.success();
            return true;
        }
        return false;
    }

    private void installInternal(String rawPath, CallbackContext cb) {
        try {
            Context ctx = cordova.getActivity().getApplicationContext();
            if (rawPath == null || rawPath.trim().isEmpty()) {
                cb.error("Empty path");
                return;
            }

            // Normalize: strip leading "file://"
            String filePath = rawPath.replaceFirst("^file:\/+", "");
            File apkFile = new File(filePath);
            if (!apkFile.exists() || !apkFile.isFile()) {
                cb.error("APK not found at: " + filePath);
                return;
            }

            // Check permission on Android O+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (!canRequestPackageInstalls(ctx)) {
                    cb.error("INSTALL_UNKNOWN_APPS_NOT_ALLOWED");
                    return;
                }
            }

            Uri apkUri = FileProvider.getUriForFile(
                    ctx,
                    ctx.getPackageName() + ".cdv.core.file.provider",
                    apkFile
            );

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(apkUri, "application/vnd.android.package-archive");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            ctx.startActivity(intent);
            cb.success("INSTALL_INTENT_SENT");
        } catch (Throwable t) {
            Log.e(TAG, "Install failed", t);
            cb.error("Install failed: " + t.getMessage());
        }
    }

    private boolean canRequestPackageInstalls(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return context.getPackageManager().canRequestPackageInstalls();
        }
        return true;
    }

    private void openUnknownSourcesSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent i = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES)
                    .setData(Uri.parse("package:" + cordova.getActivity().getPackageName()));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            cordova.getActivity().startActivity(i);
        } else {
            Intent i = new Intent(Settings.ACTION_SECURITY_SETTINGS);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            cordova.getActivity().startActivity(i);
        }
    }
}
