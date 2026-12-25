package com.forgotchat.app;
import android.Manifest;
import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.webkit.*;
import java.io.*;
import java.net.*;
public class MainActivity extends Activity {
  WebView wv; ValueCallback<Uri[]> fc; String u="";
  protected void onCreate(Bundle b) {
    super.onCreate(b);
    requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO, "android.permission.POST_NOTIFICATIONS"}, 1);
    if (Build.VERSION.SDK_INT >= 26) ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(new NotificationChannel("fc", "FC", 4));
    wv = new WebView(this); WebSettings s = wv.getSettings();
    s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(true);
    s.setMediaPlaybackRequiresUserGesture(false);
    wv.addJavascriptInterface(new Object(){ @JavascriptInterface public void setUser(String x){ if(x!=null&&!x.equals(u)){u=x;go(x);} } }, "AndroidBridge");
    wv.setWebViewClient(new WebViewClient());
    wv.setWebChromeClient(new WebChromeClient() {
      public void onPermissionRequest(PermissionRequest r) { r.grant(r.getResources()); }
      public boolean onShowFileChooser(WebView w, ValueCallback<Uri[]> cb, FileChooserParams p) { fc = cb; startActivityForResult(p.createIntent(), 100); return true; }
    });
    wv.loadUrl("http://82.41.102.110"); setContentView(wv);
  }
  void go(String x) { new Thread(() -> { while(x.equals(u)) { try {
    BufferedReader r = new BufferedReader(new InputStreamReader(new URL("http://82.41.102.110:8085/fc_" + x + "").openStream()));
    String l; while((l=r.readLine())!=null && x.equals(u)) if(!l.trim().isEmpty()) push(l);Thread.sleep(2000);
  } catch(Exception e) { try{Thread.sleep(4000);}catch(Exception i){} } } }).start(); }
  void push(String t) {
    Notification.Builder nb = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, "fc") : new Notification.Builder(this);
    nb.setSmallIcon(R.drawable.ic_launcher).setContentTitle("ForgotChat").setContentText(t).setAutoCancel(true);
    ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).notify((int)System.currentTimeMillis(), nb.build());
  }
  protected void onActivityResult(int q, int r, Intent d) { if(q==100&&fc!=null){fc.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(r,d));fc=null;} }
  public void onBackPressed() { if(wv.canGoBack()) wv.goBack(); else super.onBackPressed(); }
}
