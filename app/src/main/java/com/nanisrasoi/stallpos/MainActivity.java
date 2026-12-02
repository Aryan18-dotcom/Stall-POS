package com.nanisrasoi.stallpos;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.webkit.WebViewAssetLoader;

import java.io.File;
import java.io.FileOutputStream;

public class MainActivity extends AppCompatActivity {
    private WebView webView;
    private WebViewAssetLoader assetLoader;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        webView = new WebView(this);
        setContentView(webView);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setDatabaseEnabled(true);
        webView.getSettings().setAllowFileAccess(false);
        webView.getSettings().setAllowContentAccess(true);
        webView.setWebChromeClient(new WebChromeClient());
        assetLoader = new WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
                .build();
        webView.setWebViewClient(new WebViewClient() {
            @Override public android.webkit.WebResourceResponse shouldInterceptRequest(WebView view, android.webkit.WebResourceRequest request) {
                return assetLoader.shouldInterceptRequest(request.getUrl());
            }
            @Override public boolean shouldOverrideUrlLoading(WebView view, android.webkit.WebResourceRequest request) {
                Uri uri = request.getUrl();
                if ("appassets.androidplatform.net".equals(uri.getHost())) return false;
                if ("https".equals(uri.getScheme()) || "mailto".equals(uri.getScheme()) || "tel".equals(uri.getScheme())) {
                    try { startActivity(new Intent(Intent.ACTION_VIEW, uri)); } catch (ActivityNotFoundException ignored) {}
                    return true;
                }
                return true;
            }
        });
        webView.addJavascriptInterface(new AndroidBridge(), "AndroidBridge");
        if (savedInstanceState != null) webView.restoreState(savedInstanceState);
        else webView.loadUrl("https://appassets.androidplatform.net/assets/www/index.html");
    }

    public class AndroidBridge {
        private Uri savePdf(String filename, String base64) throws Exception {
            byte[] bytes = Base64.decode(base64, Base64.DEFAULT);
            File dir = new File(getCacheDir(), "shared-pdfs");
            if (!dir.exists() && !dir.mkdirs()) throw new Exception("Cannot create PDF cache");
            String safeName = filename.replaceAll("[^A-Za-z0-9._-]", "_");
            File pdf = new File(dir, safeName);
            try (FileOutputStream out = new FileOutputStream(pdf)) { out.write(bytes); }
            return FileProvider.getUriForFile(MainActivity.this, getPackageName() + ".fileprovider", pdf);
        }

        private Intent pdfShareIntent(Uri uri, String message) {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("application/pdf");
            send.putExtra(Intent.EXTRA_STREAM, uri);
            if (message != null && !message.trim().isEmpty()) send.putExtra(Intent.EXTRA_TEXT, message);
            send.putExtra(Intent.EXTRA_SUBJECT, "Nani's Rasoi bill");
            send.setClipData(ClipData.newUri(getContentResolver(), "PDF bill", uri));
            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            return send;
        }

        private String whatsAppJid(String phone) {
            String digits = phone == null ? "" : phone.replaceAll("\\D", "");
            if (digits.length() == 10) digits = "91" + digits;
            else if (digits.length() == 11 && digits.startsWith("0")) digits = "91" + digits.substring(1);
            if (digits.length() < 10 || digits.length() > 15) throw new IllegalArgumentException("Invalid WhatsApp number");
            return digits + "@s.whatsapp.net";
        }

        @JavascriptInterface public void sharePdf(String filename, String base64, String message) {
            runOnUiThread(() -> {
                try {
                    Uri uri = savePdf(filename, base64);
                    Intent send = pdfShareIntent(uri, message);
                    String chooserTitle = message == null || message.trim().isEmpty()
                            ? "Share bill PDF"
                            : "Share bill PDF and message";
                    startActivity(Intent.createChooser(send, chooserTitle));
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Could not share PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        }

        @JavascriptInterface public void sharePdfToWhatsApp(String filename, String base64, String message, String phone) {
            runOnUiThread(() -> {
                try {
                    Uri uri = savePdf(filename, base64);
                    Intent send = pdfShareIntent(uri, message);
                    send.setPackage("com.whatsapp");
                    send.putExtra("jid", whatsAppJid(phone));
                    try {
                        startActivity(send);
                    } catch (ActivityNotFoundException e) {
                        if (message != null && !message.trim().isEmpty()) {
                            Toast.makeText(MainActivity.this, "PDF direct sharing is unavailable; opening the text order chat instead.", Toast.LENGTH_LONG).show();
                            openWhatsApp(phone, message);
                        } else {
                            startActivity(Intent.createChooser(pdfShareIntent(uri, message), "Share bill PDF"));
                        }
                    }
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Could not share PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        }

        @JavascriptInterface public void openWhatsApp(String phone, String message) {
            runOnUiThread(() -> {
                Uri uri = Uri.parse("https://wa.me/" + Uri.encode(phone) + "?text=" + Uri.encode(message));
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                    intent.setPackage("com.whatsapp");
                    startActivity(intent);
                } catch (ActivityNotFoundException e) {
                    try { startActivity(new Intent(Intent.ACTION_VIEW, uri)); }
                    catch (Exception ignored) { Toast.makeText(MainActivity.this, "WhatsApp could not be opened.", Toast.LENGTH_SHORT).show(); }
                }
            });
        }
    }

    @Override protected void onSaveInstanceState(Bundle outState) { webView.saveState(outState); super.onSaveInstanceState(outState); }
    @Override public void onBackPressed() { if (webView != null && webView.canGoBack()) webView.goBack(); else super.onBackPressed(); }
}
