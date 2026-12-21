package tr.white.hologram.mimic;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.*;
import android.webkit.*;
import java.io.*;
import java.util.Arrays;

public final class Lab extends Activity {
 private static final String HOME="https://appassets.androidplatform.net/";
 private static final String MIC=android.Manifest.permission.RECORD_AUDIO;
 private WebView page;
 private PermissionRequest mic;
 private ValueCallback<Uri[]> files;
 private boolean requesting;
 @Override public void onCreate(Bundle b){
  super.onCreate(b);
  page=new WebView(this);
  page.setBackgroundColor(0xff050a15);
  android.widget.FrameLayout root=new android.widget.FrameLayout(this);root.addView(page);
  if(android.os.Build.VERSION.SDK_INT>=35){
   getWindow().setDecorFitsSystemWindows(false);
   root.setOnApplyWindowInsetsListener((v,insets)->{
    android.graphics.Insets i=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
    v.setPadding(i.left,i.top,i.right,i.bottom);
    return WindowInsets.CONSUMED;
   });
  }
  WebSettings s=page.getSettings();
  s.setJavaScriptEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);
  s.setBlockNetworkLoads(true);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
  page.setWebViewClient(new WebViewClient(){
   @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}
   @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){
    String url=r.getUrl().toString();
    try{
     if(url.equals(HOME+"index.html"))return new WebResourceResponse("text/html","UTF-8",getAssets().open("index.html"));
     if(url.equals(HOME+"concept.png"))return new WebResourceResponse("image/png",null,getAssets().open("concept.png"));
    }catch(IOException ignored){}
    return new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0]));
   }
  });
  page.setWebChromeClient(new WebChromeClient(){
   @Override public void onPermissionRequest(PermissionRequest r){
    if(!HOME.equals(r.getOrigin().toString())||requesting||!Arrays.asList(r.getResources()).contains(PermissionRequest.RESOURCE_AUDIO_CAPTURE)){r.deny();return;}
    if(checkSelfPermission(MIC)==PackageManager.PERMISSION_GRANTED)r.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});
    else{mic=r;requesting=true;requestPermissions(new String[]{MIC},10);}
   }
   @Override public void onPermissionRequestCanceled(PermissionRequest r){if(r==mic)mic=null;}
   @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){
    if(files!=null)files.onReceiveValue(null);
    files=cb;
    Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE);
    pick.setType(Arrays.asList(p.getAcceptTypes()).contains("audio/*")?"audio/*":"*/*");
    try{startActivityForResult(pick,11);}catch(android.content.ActivityNotFoundException e){files=null;cb.onReceiveValue(null);}
    return true;
   }
  });
  setContentView(root);page.loadUrl(HOME+"index.html");
 }
 @Override public void onRequestPermissionsResult(int code,String[] names,int[] result){
  if(code!=10)return;
  requesting=false;PermissionRequest r=mic;mic=null;
  if(r==null)return;
  if(result.length>0&&result[0]==PackageManager.PERMISSION_GRANTED)r.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});else r.deny();
 }
 @Override protected void onActivityResult(int code,int status,Intent data){
  if(code!=11||files==null)return;
  Uri u=status==RESULT_OK&&data!=null?data.getData():null;
  ValueCallback<Uri[]> cb=files;files=null;
  cb.onReceiveValue(u!=null&&"content".equals(u.getScheme())?new Uri[]{u}:null);
 }
 @Override public void onBackPressed(){
  page.evaluateJavascript("(function(){if(typeof stop!=='function'||typeof panel==='undefined')return false;if(dlg.open)dlg.close();else if(mode)stop();else if(!document.getElementById('resetview').hidden)document.getElementById('resetview').click();else if(panel.classList.contains('focus'))document.getElementById('expand').click();else if(mini)restore();else if(panel.classList.contains('float'))document.getElementById('float').click();else return false;return true})()",value->{if(!"true".equals(value))finish();});
 }
 @Override protected void onStop(){page.evaluateJavascript("if(typeof mode!=='undefined')stop()",null);page.onPause();super.onStop();}
 @Override protected void onStart(){super.onStart();page.onResume();}
 @Override protected void onDestroy(){
  if(mic!=null)mic.deny();if(files!=null)files.onReceiveValue(null);
  if(page.getParent() instanceof ViewGroup)((ViewGroup)page.getParent()).removeView(page);page.destroy();super.onDestroy();
 }
}
