package com.danyal.bill;
import android.app.Activity; import android.content.*; import android.net.Uri; import android.os.*; import android.provider.MediaStore;
import android.util.Base64; import android.webkit.*; import android.widget.Toast; import java.io.OutputStream;
public class MainActivity extends Activity {
  WebView web; ValueCallback<Uri[]> picker;
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    web = new WebView(this); setContentView(web);
    web.getSettings().setJavaScriptEnabled(true);
    web.getSettings().setDomStorageEnabled(true);
    web.getSettings().setAllowFileAccess(true);
    web.setWebViewClient(new WebViewClient());
    web.setWebChromeClient(new WebChromeClient() {
      @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
        if (picker != null) picker.onReceiveValue(null);
        picker = cb; startActivityForResult(p.createIntent().setType("*/*").putExtra(Intent.EXTRA_MIME_TYPES, (String[]) null), 1); return true;
      }
    });
    web.addJavascriptInterface(this, "Android");
    web.loadUrl("file:///android_asset/index.html");
  }
  @JavascriptInterface public void save(String name, String data, String type, boolean share) {
    try {
      ContentValues v = new ContentValues();
      v.put(MediaStore.Downloads.DISPLAY_NAME, name); v.put(MediaStore.Downloads.MIME_TYPE, type);
      Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
      try (OutputStream out = getContentResolver().openOutputStream(uri)) { out.write(Base64.decode(data, Base64.DEFAULT)); }
      if (share) startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType(type)
        .putExtra(Intent.EXTRA_STREAM, uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION), "Send"));
    } catch (Exception e) { runOnUiThread(() -> Toast.makeText(this, "Could not save the file", Toast.LENGTH_LONG).show()); }
  }
  @Override protected void onActivityResult(int req, int res, Intent d) {
    if (picker != null) picker.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res, d));
    picker = null;
  }
  @Override public void onBackPressed() { if (web.canGoBack()) web.goBack(); else super.onBackPressed(); }
}
