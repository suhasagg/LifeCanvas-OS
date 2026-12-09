package com.lifecanvas.android;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.*;
import android.widget.*;
import java.net.URI;
import java.util.Locale;

public final class MainActivity extends Activity {
    private static final int PICK_MEDIA = 41;
    private FrameLayout root;
    private LinearLayout shell;
    private WebView web;
    private ProgressBar progress;
    private TextView status;
    private SharedPreferences prefs;
    private URI workspace;
    private ValueCallback<Uri[]> pendingFiles;
    private String pendingSection;
    private View fullscreen;
    private WebChromeClient.CustomViewCallback fullscreenCallback;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("workspace", MODE_PRIVATE);
        root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(16,17,31));
        shell = new LinearLayout(this);
        shell.setOrientation(LinearLayout.VERTICAL);
        root.addView(shell, new FrameLayout.LayoutParams(-1,-1));
        setContentView(root);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(android.view.WindowInsets.Type.systemBars() | android.view.WindowInsets.Type.displayCutout());
                view.setPadding(bars.left,bars.top,bars.right,bars.bottom);
            } else {
                view.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());
            }
            return insets;
        });
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(12),dp(4),dp(4),dp(4));
        TextView brand = new TextView(this);
        brand.setText("◈  LIFECANVAS");
        brand.setTextColor(Color.rgb(212,194,255));
        brand.setTextSize(17);
        brand.setTypeface(null, android.graphics.Typeface.BOLD);
        bar.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        Button refresh = new Button(this); refresh.setText("Reload");
        refresh.setOnClickListener(v -> { if(workspace != null) web.reload(); else configure(); });
        bar.addView(refresh);
        Button screens = new Button(this); screens.setText("Screens");
        screens.setOnClickListener(v -> startActivityForResult(new Intent(this,ScreenCatalogActivity.class),42));
        bar.addView(screens);
        Button settings = new Button(this); settings.setText("Connect");
        settings.setOnClickListener(v -> configure());
        bar.addView(settings);
        shell.addView(bar,new LinearLayout.LayoutParams(-1,-2));
        progress = new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100); progress.setVisibility(View.GONE);
        shell.addView(progress,new LinearLayout.LayoutParams(-1,dp(3)));
        status = new TextView(this);
        status.setPadding(dp(12),dp(8),dp(12),dp(8)); status.setTextColor(Color.WHITE);
        status.setVisibility(View.GONE); shell.addView(status);
        web = new WebView(this); web.setId(View.generateViewId());
        web.setBackgroundColor(Color.rgb(16,17,31));
        shell.addView(web,new LinearLayout.LayoutParams(-1,0,1));
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setAllowFileAccessFromFileURLs(false);
        s.setAllowUniversalAccessFromFileURLs(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setJavaScriptCanOpenWindowsAutomatically(false);
        s.setSupportMultipleWindows(false);
        s.setMediaPlaybackRequiresUserGesture(true);
        s.setSafeBrowsingEnabled(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web,false);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest req) {
                Uri url = req.getUrl();
                if (sameOrigin(url)) return false;
                if (req.isForMainFrame() && req.hasGesture() && ("https".equals(url.getScheme()) || "http".equals(url.getScheme()))) {
                    offerExternal(url);
                }
                return true;
            }
            @Override public void onPageStarted(WebView v,String url,android.graphics.Bitmap icon) {
                if (!sameOrigin(Uri.parse(url))) { v.stopLoading(); return; }
                status.setVisibility(View.GONE);
                progress.setVisibility(View.VISIBLE);
            }
            @Override public void onPageFinished(WebView v,String url) { progress.setVisibility(View.GONE); if(pendingSection!=null) openSection(); }
            @Override public void onReceivedError(WebView v,WebResourceRequest req,WebResourceError error) {
                if(req.isForMainFrame()) showStatus("Cannot reach the workspace. Check your private network and tap Reload.");
            }
            @Override public void onReceivedHttpError(WebView v,WebResourceRequest req,WebResourceResponse response) {
                if(req.isForMainFrame()) showStatus("Workspace returned HTTP " + response.getStatusCode() + ".");
            }
            @Override public void onReceivedSslError(WebView v,SslErrorHandler handler,android.net.http.SslError error) {
                handler.cancel(); showStatus("TLS certificate could not be verified. Connection blocked.");
            }
            @Override public void onReceivedHttpAuthRequest(WebView v,HttpAuthHandler handler,String host,String realm) { handler.cancel(); showStatus("Sign in using the LifeCanvas workspace login."); }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView v,int value) { progress.setProgress(value); }
            @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams params) {
                if (!sameOrigin(Uri.parse(v.getUrl()==null?"":v.getUrl()))) return false;
                if(pendingFiles!=null) pendingFiles.onReceiveValue(null);
                pendingFiles=cb;
                Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
                pick.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"image/jpeg","image/png","image/webp","video/mp4","video/webm"});
                pick.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,params.getMode()==FileChooserParams.MODE_OPEN_MULTIPLE);
                try { startActivityForResult(pick,PICK_MEDIA); }
                catch(ActivityNotFoundException e) { pendingFiles.onReceiveValue(null); pendingFiles=null; showStatus("No document picker available."); }
                return true;
            }
            @Override public void onPermissionRequest(PermissionRequest request) { request.deny(); }
            @Override public void onShowCustomView(View view,CustomViewCallback cb) {
                if(fullscreen!=null) { cb.onCustomViewHidden(); return; }
                fullscreen=view; fullscreenCallback=cb; shell.setVisibility(View.GONE);
                root.addView(view,new FrameLayout.LayoutParams(-1,-1));
            }
            @Override public void onHideCustomView() { exitFullscreen(); }
        });
        String initial=prefs.getString("url","");
        if(BuildConfig.DEBUG && getIntent().hasExtra("test_workspace")) initial=getIntent().getStringExtra("test_workspace");
        if(!initial.isEmpty()) {
            try { connect(initial); } catch(IllegalArgumentException e) { configure(); }
        } else startActivityForResult(new Intent(this,ScreenCatalogActivity.class),42);
    }
    private int dp(int n) { return (int)(n*getResources().getDisplayMetrics().density+0.5f); }
    private void showStatus(String message) { status.setText(message); status.setVisibility(View.VISIBLE); progress.setVisibility(View.GONE); }
    private URI validate(String raw) {
        try {
            URI u=new URI(raw.trim());
            String scheme=u.getScheme(), host=u.getHost();
            boolean debugLocal=BuildConfig.DEBUG && "http".equalsIgnoreCase(scheme) && ("10.0.2.2".equals(host)||"127.0.0.1".equals(host)||"localhost".equals(host));
            if(host==null || (!"https".equalsIgnoreCase(scheme)&&!debugLocal) || u.getUserInfo()!=null || u.getQuery()!=null || u.getFragment()!=null || (u.getPath()!=null && !u.getPath().isEmpty() && !"/".equals(u.getPath())) || u.getPort()>65535 || u.getPort()==0) throw new Exception();
            return new URI(scheme.toLowerCase(Locale.ROOT),null,host.toLowerCase(Locale.ROOT),u.getPort(),"/",null,null);
        } catch(Exception e) { throw new IllegalArgumentException("Enter a trusted HTTPS workspace origin (no path, credentials or query)."); }
    }
    private int port(String scheme,int p) { return p>=0?p:("https".equalsIgnoreCase(scheme)?443:80); }
    private boolean sameOrigin(Uri u) {
        if(workspace==null || u.getHost()==null || u.getScheme()==null || u.getUserInfo()!=null) return false;
        return workspace.getScheme().equalsIgnoreCase(u.getScheme()) && workspace.getHost().equalsIgnoreCase(u.getHost()) && port(workspace.getScheme(),workspace.getPort())==port(u.getScheme(),u.getPort());
    }
    private void connect(String raw) {
        URI next=validate(raw);
        boolean changed=workspace!=null && !workspace.equals(next);
        workspace=next; prefs.edit().putString("url",next.toString()).apply();
        if(changed) { web.stopLoading(); web.clearHistory(); web.clearCache(true); web.clearFormData(); web.clearSslPreferences(); WebViewDatabase.getInstance(this).clearHttpAuthUsernamePassword(); }
        status.setVisibility(View.GONE);
        web.loadUrl(next.toString());
    }
    private void configure() {
        EditText field=new EditText(this); field.setSingleLine(true);
        field.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_URI);
        field.setHint("https://lifecanvas.example");
        field.setText(prefs.getString("url",""));
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Connect to LifeCanvas")
            .setMessage("Enter your own trusted workspace URL. The Android app uses the original LifeCanvas server; no public server is bundled.")
            .setView(field).setPositiveButton("Connect",null).setNegativeButton("Cancel",null).create();
        dialog.setOnShowListener(d->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            try { connect(field.getText().toString()); dialog.dismiss(); }
            catch(IllegalArgumentException e){ field.setError(e.getMessage()); }
        })); dialog.show();
    }
    private void offerExternal(Uri uri) {
        new AlertDialog.Builder(this).setTitle("Open outside LifeCanvas?")
            .setMessage(uri.toString()).setNegativeButton("Cancel",null)
            .setPositiveButton("Open",(d,w)->{
                try { startActivity(new Intent(Intent.ACTION_VIEW,uri).addCategory(Intent.CATEGORY_BROWSABLE)); }
                catch(ActivityNotFoundException e) { showStatus("No browser available."); }
            }).show();
    }
    private void exitFullscreen() {
        if(fullscreen==null)return;
        root.removeView(fullscreen); fullscreen=null; shell.setVisibility(View.VISIBLE);
        WebChromeClient.CustomViewCallback cb=fullscreenCallback; fullscreenCallback=null; if(cb!=null)cb.onCustomViewHidden();
    }
    private void openSection() {
        if(pendingSection==null || workspace==null || web.getUrl()==null || !sameOrigin(Uri.parse(web.getUrl())))return;
        String section=pendingSection; pendingSection=null;
        String script="(function(){const el=document.querySelector('nav [data-page="+section+"]');if(!el||!el.getClientRects().length)return false;el.click();return true;})()";
        web.evaluateJavascript(script,value->{if(!"true".equals(value))showStatus("Sign in or finish loading, then select the workspace section: "+section);});
    }
    @Override protected void onActivityResult(int request,int result,Intent data) {
        super.onActivityResult(request,result,data);
        if(request==42){if(result==RESULT_OK && data!=null){
            String chosen=data.getStringExtra("workspace_section");
            for(String[] row:ScreenCatalogActivity.SCREENS)if(row[2].equals(chosen)){pendingSection=chosen;break;}
            if(workspace==null)configure();else openSection();
        }return;}
        if(request!=PICK_MEDIA || pendingFiles==null)return;
        ValueCallback<Uri[]> cb=pendingFiles; pendingFiles=null;
        if(result!=RESULT_OK || data==null) { cb.onReceiveValue(null); return; }
        java.util.ArrayList<Uri> files=new java.util.ArrayList<>();
        if(data.getClipData()!=null) for(int i=0;i<data.getClipData().getItemCount();i++) files.add(data.getClipData().getItemAt(i).getUri());
        else if(data.getData()!=null)files.add(data.getData());
        files.removeIf(u->u==null || !"content".equals(u.getScheme()));
        cb.onReceiveValue(files.isEmpty()?null:files.toArray(new Uri[0]));
    }
    @Override public void onBackPressed() {
        if(fullscreen!=null){exitFullscreen();return;}
        if(web.canGoBack()){web.goBack();return;}
        super.onBackPressed();
    }
    @Override protected void onPause(){ super.onPause(); if(web!=null)web.onPause(); }
    @Override protected void onResume(){ super.onResume(); if(web!=null)web.onResume(); }
    @Override protected void onDestroy(){
        exitFullscreen();
        if(pendingFiles!=null){pendingFiles.onReceiveValue(null);pendingFiles=null;}
        if(web!=null){web.stopLoading();((ViewGroup)web.getParent()).removeView(web);web.destroy();}
        super.onDestroy();
    }
    WebView workspaceViewForTest(){return web;}
}
