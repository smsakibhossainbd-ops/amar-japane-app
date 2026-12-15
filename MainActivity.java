package com.amarjapane.app;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.view.View;
import android.graphics.Color;
import android.widget.Toast;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import java.util.concurrent.Executor;

public class MainActivity extends Activity {
    private WebView webView;
    private static final String APP_URL = "https://amar-japane-app.vercel.app/";
    private android.content.SharedPreferences prefs;
    private boolean pageStarted = false;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("secure_app", MODE_PRIVATE);
        getWindow().setStatusBarColor(Color.WHITE);
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        if (prefs.getBoolean("biometric_enabled", false)) {
            showBiometricPrompt(true);
        } else {
            openWebsite();
        }
    }

    private void openWebsite() {
        if (pageStarted) return;
        pageStarted = true;
        webView = new WebView(this);
        setContentView(webView);
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setLoadsImagesAutomatically(true);
        s.setJavaScriptCanOpenWindowsAutomatically(true);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        webView.addJavascriptInterface(new FingerprintBridge(), "AndroidFingerprint");
        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());
        webView.loadUrl(APP_URL);
    }

    private boolean canUseBiometric() {
        int result = BiometricManager.from(this).canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG);
        return result == BiometricManager.BIOMETRIC_SUCCESS;
    }

    private void showBiometricPrompt(boolean unlockOnSuccess) {
        if (!canUseBiometric()) {
            Toast.makeText(this, "এই ফোনে Fingerprint সেটআপ/সমর্থন পাওয়া যায়নি।", Toast.LENGTH_LONG).show();
            if (unlockOnSuccess) {
                prefs.edit().putBoolean("biometric_enabled", false).apply();
                openWebsite();
            }
            return;
        }
        Executor executor = ContextCompat.getMainExecutor(this);
        BiometricPrompt prompt = new BiometricPrompt(this, executor,
            new BiometricPrompt.AuthenticationCallback() {
                @Override public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                    if (unlockOnSuccess) openWebsite();
                    else {
                        prefs.edit().putBoolean("biometric_enabled", true).apply();
                        Toast.makeText(MainActivity.this, "Fingerprint Login চালু হয়েছে।", Toast.LENGTH_LONG).show();
                        if (webView != null) webView.evaluateJavascript(
                            "window.dispatchEvent(new CustomEvent('androidBiometricEnabled'))", null);
                    }
                }
                @Override public void onAuthenticationError(int errorCode, CharSequence errString) {
                    if (unlockOnSuccess) {
                        Toast.makeText(MainActivity.this, "Fingerprint যাচাই হয়নি। অ্যাপ বন্ধ করে আবার চেষ্টা করুন।", Toast.LENGTH_LONG).show();
                        finish();
                    }
                }
                @Override public void onAuthenticationFailed() {
                    Toast.makeText(MainActivity.this, "Fingerprint মেলেনি, আবার চেষ্টা করুন।", Toast.LENGTH_SHORT).show();
                }
            });

        BiometricPrompt.PromptInfo info = new BiometricPrompt.PromptInfo.Builder()
            .setTitle(unlockOnSuccess ? "আমার জাপানের প্রতিদিন" : "Fingerprint চালু করুন")
            .setSubtitle(unlockOnSuccess ? "অ্যাপে প্রবেশ করতে Fingerprint দিন" : "এই ফোনে Fingerprint দিয়ে অ্যাপ আনলক করতে নিশ্চিত করুন")
            .setNegativeButtonText("বাতিল")
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
            .build();
        prompt.authenticate(info);
    }

    private class FingerprintBridge {
        @JavascriptInterface public boolean isAvailable() { return canUseBiometric(); }
        @JavascriptInterface public boolean isEnabled() {
            return prefs.getBoolean("biometric_enabled", false);
        }
        @JavascriptInterface public void enable() {
            runOnUiThread(() -> showBiometricPrompt(false));
        }
        @JavascriptInterface public void disable() {
            prefs.edit().putBoolean("biometric_enabled", false).apply();
            runOnUiThread(() -> Toast.makeText(MainActivity.this, "Fingerprint Login বন্ধ হয়েছে।", Toast.LENGTH_SHORT).show());
        }
    }

    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }
    @Override protected void onDestroy() {
        if (webView != null) { webView.destroy(); webView = null; }
        super.onDestroy();
    }
}
