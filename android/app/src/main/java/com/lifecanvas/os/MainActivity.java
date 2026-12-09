package com.lifecanvas.os;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.WindowInsets;
import android.webkit.CookieManager;
import android.webkit.SslErrorHandler;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

public final class MainActivity extends Activity {
    private WebView web;
    private TextView status;
    private ProgressBar progress;
    private String server;
    private boolean changingServer;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        server = OriginPolicy.server(getPreferences(MODE_PRIVATE).getString("server", ""), BuildConfig.DEBUG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            } else {
                view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            }
            return insets;
        });
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackgroundColor(Color.rgb(23,61,73));
        TextView title = new TextView(this);
        title.setText("LifeCanvas"); title.setTextColor(Color.WHITE); title.setTextSize(17);
        title.setPadding(dp(12),dp(12),0,dp(12));
        bar.addView(title, new LinearLayout.LayoutParams(0,-2,1));
        addButton(bar,"Home", () -> loadHome());
        addButton(bar,"Reload", () -> { if (server != null && !changingServer) {
            String current = web.getUrl();
            if (current != null && OriginPolicy.same(server,current)) { setStatus(""); web.reload(); }
            else loadHome();
        } });
        addButton(bar,"Server", () -> configure());
        root.addView(bar);
        progress = new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100); progress.setVisibility(View.GONE);
        root.addView(progress,new LinearLayout.LayoutParams(-1,dp(3)));
        status = new TextView(this);
        status.setTextColor(Color.rgb(23,61,73)); status.setPadding(dp(12),dp(12),dp(12),dp(12));
        status.setVisibility(View.GONE); root.addView(status);
        web = new WebView(this);
        root.addView(web,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);
        root.requestApplyInsets();

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false); s.setAllowContentAccess(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setJavaScriptCanOpenWindowsAutomatically(false);
        s.setSupportMultipleWindows(false);
        if (Build.VERSION.SDK_INT >= 26) s.setSafeBrowsingEnabled(true);
        WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG);
        CookieManager cookies = CookieManager.getInstance();
        cookies.setAcceptCookie(true); cookies.setAcceptThirdPartyCookies(web,false);
        web.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView v,int p) {
                progress.setProgress(p); progress.setVisibility(p < 100 ? View.VISIBLE : View.GONE);
            }
            @Override public void onPermissionRequest(android.webkit.PermissionRequest request) {
                // Existing server policy disables embedded camera and microphone.
                request.deny();
            }
            @Override public void onGeolocationPermissionsShowPrompt(String origin,
                    android.webkit.GeolocationPermissions.Callback callback) {
                callback.invoke(origin,false,false);
            }
        });
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest req) {
                String target = req.getUrl().toString();
                if (!changingServer && OriginPolicy.same(server == null ? "" : server,target)) return false;
                if (req.isForMainFrame() && req.hasGesture() && OriginPolicy.externalHttps(target)) {
                    new AlertDialog.Builder(MainActivity.this).setTitle("Open external website?")
                        .setMessage(req.getUrl().getHost())
                        .setNegativeButton("Cancel",null)
                        .setPositiveButton("Open",(d,w) -> openBrowser(target)).show();
                }
                return true;
            }
            @Override public void onReceivedSslError(WebView v, SslErrorHandler h, SslError e) {
                h.cancel();
                setStatus("Secure connection failed. Check the server certificate and try again.");
            }
            @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) setStatus("Could not reach LifeCanvas. Check your connection or server address, then reload.");
            }
            @Override public void onReceivedHttpError(WebView v, WebResourceRequest r, WebResourceResponse e) {
                if (r.isForMainFrame()) setStatus("Server returned HTTP " + e.getStatusCode() + ". Check the address and reload.");
            }
            @Override public void onPageStarted(WebView v, String url, android.graphics.Bitmap icon) {
                // Defense in depth for navigations that bypass shouldOverrideUrlLoading.
                if (!"about:blank".equals(url) && (changingServer || !OriginPolicy.same(server == null ? "" : server,url))) {
                    v.stopLoading(); setStatus("Navigation outside the selected server was blocked.");
                }
            }
        });
        if (server == null) {
            setStatus("Connect to your LifeCanvas server to get started.");
            configure();
        } else loadHome();
    }

    private int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }
    private void addButton(LinearLayout bar,String name,Runnable action) {
        Button b = new Button(this); b.setText(name); b.setAllCaps(false);
        b.setMinWidth(0); b.setMinimumWidth(0); b.setPadding(dp(8),0,dp(8),0);
        b.setOnClickListener(v -> action.run()); bar.addView(b,new LinearLayout.LayoutParams(-2,-2));
    }
    private void setStatus(String text) {
        status.setText(text); status.setVisibility(text.isEmpty() ? View.GONE : View.VISIBLE);
    }
    private void loadHome() {
        if (changingServer) return;
        if (server == null) { configure(); return; }
        setStatus(""); web.loadUrl(server);
    }
    private void openBrowser(String target) {
        try { startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(target))); }
        catch (Exception e) { Toast.makeText(this,"No browser available",Toast.LENGTH_SHORT).show(); }
    }
    private void configure() {
        if (changingServer) return;
        EditText field = new EditText(this);
        field.setSingleLine(true); field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        field.setHint(BuildConfig.DEBUG ? "http://10.0.2.2:8000" : "https://your-server.example");
        if (server != null) field.setText(server);
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle("LifeCanvas server")
            .setMessage("Enter the root URL of your trusted LifeCanvas deployment. Switching servers clears local browsing data and cookies.")
            .setView(field).setNegativeButton("Cancel",null).setPositiveButton("Connect",null).create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String next = OriginPolicy.server(field.getText().toString(),BuildConfig.DEBUG);
            if (next == null) { field.setError("Enter a valid HTTPS origin" + (BuildConfig.DEBUG ? " or emulator HTTP origin" : "")); return; }
            dialog.dismiss();
            if (server != null && OriginPolicy.same(server,next)) { loadHome(); return; }
            changingServer = true;
            web.stopLoading(); web.loadUrl("about:blank"); web.clearHistory(); web.clearCache(true);
            WebStorage.getInstance().deleteAllData();
            CookieManager.getInstance().removeAllCookies(ok -> {
                if (isFinishing() || isDestroyed()) return;
                CookieManager.getInstance().flush();
                server = next; getPreferences(MODE_PRIVATE).edit().putString("server",server).apply();
                changingServer = false; web.clearHistory(); loadHome();
            });
        }));
        dialog.show();
    }
    @Override public void onBackPressed() {
        if (!changingServer && web.canGoBack()) {
            android.webkit.WebBackForwardList history = web.copyBackForwardList();
            int previous = history.getCurrentIndex() - 1;
            if (previous >= 0 && server != null && OriginPolicy.same(server,history.getItemAtIndex(previous).getUrl())) {
                web.goBack(); return;
            }
        }
        super.onBackPressed();
    }
    @Override protected void onPause() { super.onPause(); web.onPause(); CookieManager.getInstance().flush(); }
    @Override protected void onResume() { super.onResume(); web.onResume(); }
    @Override protected void onDestroy() {
        if (web != null) { web.stopLoading(); ((android.view.ViewGroup)web.getParent()).removeView(web); web.destroy(); }
        super.onDestroy();
    }
}
