package com.company.pos;
import android.Manifest;import android.app.Activity;import android.app.DownloadManager;import android.content.Intent;import android.graphics.Color;import android.net.Uri;import android.os.Build;import android.os.Bundle;import android.os.Environment;import android.view.*;import android.widget.LinearLayout;import android.webkit.*;import androidx.webkit.WebViewAssetLoader;
public class MainActivity extends Activity{
 static final String START="https://appassets.androidplatform.net/index.html";
 static final String UA="";
 static final String BG="#ffffff",TH="#0052d4",NV="#ffffff";
 static final boolean FULL=false;
 static final boolean EXT=true,ZOOM=false,DESKTOP=false,JS=true,KEEP=false,OFFLINE=true,DL=true,UPL=true,CAM=false,MIC=false,LOC=false;
 static final String[] PERMS=new String[]{};
 WebView w;ValueCallback<Uri[]> fcb;
 @Override protected void onCreate(Bundle b){super.onCreate(b);
  if(KEEP)getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(Color.parseColor(BG));
  final View tb=new View(this),nb=new View(this);tb.setBackgroundColor(Color.parseColor(TH));nb.setBackgroundColor(Color.parseColor(NV));
  w=new WebView(this);w.setBackgroundColor(Color.parseColor(BG));
  root.addView(tb,new LinearLayout.LayoutParams(-1,0));root.addView(w,new LinearLayout.LayoutParams(-1,0,1f));root.addView(nb,new LinearLayout.LayoutParams(-1,0));
  setContentView(root);
  root.setOnApplyWindowInsetsListener((v,in)->{int t=0,m=0;if(!FULL){if(Build.VERSION.SDK_INT>=30){android.graphics.Insets s=in.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());t=s.top;m=Math.max(s.bottom,in.getInsets(WindowInsets.Type.ime()).bottom);}else{t=in.getSystemWindowInsetTop();m=in.getSystemWindowInsetBottom();}}
   tb.getLayoutParams().height=t;nb.getLayoutParams().height=m;tb.requestLayout();nb.requestLayout();return in;});
  if(FULL&&Build.VERSION.SDK_INT>=30){WindowInsetsController c=getWindow().getInsetsController();if(c!=null){c.hide(WindowInsets.Type.systemBars());c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);}}
  if(Build.VERSION.SDK_INT>=33){getOnBackInvokedDispatcher().registerOnBackInvokedCallback(0,()->{if(w.canGoBack())w.goBack();else finish();});}
  if(PERMS.length>0&&Build.VERSION.SDK_INT>=23)requestPermissions(PERMS,1);
  WebSettings s=w.getSettings();s.setJavaScriptEnabled(JS);s.setDomStorageEnabled(true);s.setMediaPlaybackRequiresUserGesture(false);
  s.setSupportZoom(ZOOM);s.setBuiltInZoomControls(ZOOM);s.setDisplayZoomControls(false);s.setGeolocationEnabled(LOC);
  if(DESKTOP){s.setUseWideViewPort(true);s.setLoadWithOverviewMode(true);}
  if(!UA.isEmpty())s.setUserAgentString(UA);
  final WebViewAssetLoader L=new WebViewAssetLoader.Builder().addPathHandler("/",path->{try{String p=(path.isEmpty()||path.endsWith("/"))?path+"index.html":path;String e=MimeTypeMap.getFileExtensionFromUrl(p);String m=MimeTypeMap.getSingleton().getMimeTypeFromExtension(e);if("mjs".equals(e))m="text/javascript";if(m==null)m="text/html";return new WebResourceResponse(m,"UTF-8",getAssets().open("www/"+p));}catch(Exception x){return null;}}).build();
  w.setWebViewClient(new WebViewClient(){
   @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){return L.shouldInterceptRequest(r.getUrl());}
   @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){Uri u=r.getUrl();String sc=u.getScheme();
    if(!"http".equals(sc)&&!"https".equals(sc)){try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception x){}return true;}
    String h=u.getHost();if(!EXT||(h!=null&&h.equals(Uri.parse(START).getHost())))return false;
    try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception x){}return true;}
   @Override public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){
    if(OFFLINE&&r.isForMainFrame())v.loadData("<meta name='viewport' content='width=device-width'><body style='font-family:sans-serif;text-align:center;padding:48px 16px'><h3>No connection</h3><p><a href='"+START+"'>Retry</a></p></body>","text/html","UTF-8");}
  });
  w.setWebChromeClient(new WebChromeClient(){
   @Override public void onPermissionRequest(final PermissionRequest r){runOnUiThread(new Runnable(){public void run(){if(CAM||MIC)r.grant(r.getResources());else r.deny();}});}
   @Override public void onGeolocationPermissionsShowPrompt(String o,GeolocationPermissions.Callback c){c.invoke(o,LOC,false);}
   @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){
    if(!UPL)return false;if(fcb!=null)fcb.onReceiveValue(null);fcb=cb;
    try{startActivityForResult(p.createIntent(),7);}catch(Exception e){fcb=null;return false;}return true;}
  });
  if(DL)w.setDownloadListener(new DownloadListener(){public void onDownloadStart(String u,String ua,String cd,String mt,long l){
   try{DownloadManager.Request q=new DownloadManager.Request(Uri.parse(u));q.setMimeType(mt);q.addRequestHeader("User-Agent",ua);q.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);q.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,URLUtil.guessFileName(u,cd,mt));((DownloadManager)getSystemService(DOWNLOAD_SERVICE)).enqueue(q);}
   catch(Exception e){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(u)));}catch(Exception x){}}}});
  w.loadUrl(START);}
 @Override protected void onActivityResult(int q,int c,Intent d){if(q==7){if(fcb!=null){fcb.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(c,d));fcb=null;}}else super.onActivityResult(q,c,d);}
 @Override public void onBackPressed(){if(w.canGoBack())w.goBack();else super.onBackPressed();}
}
