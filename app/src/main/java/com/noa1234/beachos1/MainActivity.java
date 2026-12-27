package com.noa1234.beachos1;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.util.List;

public class MainActivity extends Activity {
    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);

        webView = new WebView(this);
        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.addJavascriptInterface(new AndroidBridge(), "AndroidBridge");
        setContentView(webView);
        webView.loadUrl("file:///android_asset/index.html");
    }

    @Override
    public void onBackPressed() {
        webView.evaluateJavascript(
                "if(document.getElementById('block-modal').classList.contains('open')){" +
                        "closeBlockBlast();" +
                        "}else if(document.getElementById('settings-modal').classList.contains('open')){" +
                        "closeSettings();" +
                        "}else{document.getElementById('lockscreen').classList.remove('unlocked');}",
                null);
    }

    private final class AndroidBridge {
        @JavascriptInterface
        public String getInstalledApps() {
            JSONArray apps = new JSONArray();
            Intent launcherIntent = new Intent(Intent.ACTION_MAIN);
            launcherIntent.addCategory(Intent.CATEGORY_LAUNCHER);
            List<android.content.pm.ResolveInfo> activities =
                    getPackageManager().queryIntentActivities(launcherIntent, 0);

            for (android.content.pm.ResolveInfo activity : activities) {
                try {
                    JSONObject app = new JSONObject();
                    app.put("name", activity.loadLabel(getPackageManager()).toString());
                    app.put("packageName", activity.activityInfo.packageName);
                    app.put("icon", encodeIcon(activity.loadIcon(getPackageManager())));
                    apps.put(app);
                } catch (Exception e) {
                    android.util.Log.w("BeachOS1", "Could not read an installed app", e);
                }
            }
            return apps.toString();
        }

        @JavascriptInterface
        public void launchApp(String packageOrAction) {
            runOnUiThread(() -> {
                try {
                    Intent intent;
                    if (packageOrAction.startsWith("android.")) {
                        intent = new Intent(packageOrAction);
                    } else {
                        intent = getPackageManager().getLaunchIntentForPackage(packageOrAction);
                        if (intent == null) {
                            throw new ActivityNotFoundException(packageOrAction);
                        }
                    }
                    startActivity(intent);
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(MainActivity.this, "Uygulama açılamadı", Toast.LENGTH_SHORT).show();
                }
            });
        }

        private String encodeIcon(Drawable drawable) {
            int width = Math.max(1, drawable.getIntrinsicWidth());
            int height = Math.max(1, drawable.getIntrinsicHeight());
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
            drawable.draw(canvas);

            ByteArrayOutputStream output = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, output);
            bitmap.recycle();
            return Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP);
        }
    }
}
