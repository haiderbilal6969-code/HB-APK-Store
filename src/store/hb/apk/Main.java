package store.hb.apk;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.content.pm.PackageInstaller.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;
import java.security.MessageDigest;
import java.net.*;
import org.json.*;

public final class Main extends Activity {
 static final int BG=0xff10171b,CARD=0xff1b282e,ACC=0xffa8e86e,FG=0xfff0f5f4,MUTE=0xffabbdbf;
 static final String HOST="https://hb-apk-store-v3.thq-hospital-5216.chatgpt.site/";
 LinearLayout root,bar; TextView count,progress; EditText search; ListView list;
 String filter="All"; JSONArray catalog; ArrayList<JSONArray> rows=new ArrayList<>();
 File dir; List<File> parts; boolean working; String summary;
 int dp(int d){return (int)(getResources().getDisplayMetrics().density*d+.5);}
 LinearLayout layout(boolean vertical){LinearLayout l=new LinearLayout(this);l.setOrientation(vertical?1:0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 void box(View v,int color){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(10));v.setBackground(g);v.setPadding(dp(14),dp(12),dp(14),dp(12));}
 TextView text(String s,int size,int color){TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);return v;}
 TextView button(String s,boolean active,View.OnClickListener click){TextView v=text(s,15,active?BG:FG);v.setTypeface(Typeface.DEFAULT_BOLD);v.setMinHeight(dp(48));v.setGravity(Gravity.CENTER);box(v,active?ACC:CARD);v.setOnClickListener(click);v.setFocusable(true);return v;}
 void gap(LinearLayout l,int n){l.addView(new Space(this),dp(n),dp(n));}
 void note(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 void open(String path){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(HOST+path)));}catch(Exception e){note("Install a browser to open the HB page.");}}
 public void onCreate(Bundle b){
  super.onCreate(b);
  root=layout(true);root.setGravity(Gravity.TOP);root.setBackgroundColor(BG);
  root.setPadding(dp(16),dp(12),dp(16),dp(10));
  if(Build.VERSION.SDK_INT>=35)root.setOnApplyWindowInsetsListener((v,w)->{
   android.graphics.Insets in=w.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
   v.setPadding(dp(16)+in.left,dp(12)+in.top,dp(16)+in.right,dp(10)+in.bottom);return w;});
  setContentView(root);
  LinearLayout h=layout(false);ImageView mark=new ImageView(this);mark.setImageResource(R.drawable.icon);h.addView(mark,dp(40),dp(40));gap(h,10);
  TextView title=text("HB APK Store",21,FG);title.setTypeface(Typeface.DEFAULT_BOLD);h.addView(title,new LinearLayout.LayoutParams(0,-2,1));
  h.addView(button("Privacy",false,v->open("android-privacy.html")));root.addView(h);gap(root,14);
  root.addView(button("Install APK or XAPK from files",true,v->choose()),-1,-2);
  progress=text("",14,MUTE);progress.setVisibility(8);root.addView(progress);gap(root,12);
  search=new EditText(this);search.setHint("Search apps and tools");search.setHintTextColor(MUTE);search.setTextColor(FG);search.setSingleLine();search.setTextSize(16);box(search,CARD);root.addView(search,-1,-2);gap(root,10);
  HorizontalScrollView chips=new HorizontalScrollView(this);bar=layout(false);chips.addView(bar);root.addView(chips,-1,-2);
  LinearLayout sub=layout(false);count=text("",14,MUTE);sub.addView(count,new LinearLayout.LayoutParams(0,-2,1));
  sub.addView(button("Refresh",false,v->refresh()));gap(root,8);root.addView(sub);gap(root,4);
  list=new ListView(this);list.setDivider(new android.graphics.drawable.ColorDrawable(BG));list.setDividerHeight(dp(7));root.addView(list,new LinearLayout.LayoutParams(-1,0,1));
  list.setAdapter(new BaseAdapter(){
   public int getCount(){return rows.size();} public Object getItem(int n){return rows.get(n);} public long getItemId(int n){return n;}
   public View getView(int pos,View old,ViewGroup parent){
    JSONArray row=rows.get(pos);LinearLayout v=layout(true);box(v,CARD);
    TextView name=text(row.optString(0),18,FG);name.setTypeface(Typeface.DEFAULT_BOLD);v.addView(name);
    gap(v,3);v.addView(text(row.optString(1)+"   ·   "+row.optString(4),14,ACC));gap(v,5);
    TextView desc=text(row.optString(2),15,MUTE);desc.setMaxLines(2);desc.setEllipsize(TextUtils.TruncateAt.END);v.addView(desc);return v;
   }});
  list.setOnItemClickListener((p,v,n,id)->{JSONArray row=rows.get(n);new AlertDialog.Builder(this).setTitle(row.optString(0)).setMessage(row.optString(2)+"\n\n"+row.optString(4)+"\n\nOpen the HB listing in your browser to review screenshots and download options. Choose the downloaded file here to install.").setPositiveButton("Open listing",(d,i)->open(row.optString(3))).setNegativeButton("Close",null).show();});
  search.addTextChangedListener(new TextWatcher(){public void afterTextChanged(Editable s){show();}public void beforeTextChanged(CharSequence s,int a,int b,int c){}public void onTextChanged(CharSequence s,int a,int b,int c){}});
  try{catalog=parse(getAssets().open("apps.json"));}catch(Exception e){catalog=new JSONArray();}
  filters();show();root.setFocusableInTouchMode(true);root.requestFocus();
  getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN|WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
 }
 JSONArray parse(InputStream stream)throws Exception{
  try(InputStream in=stream){ByteArrayOutputStream out=new ByteArrayOutputStream();Archive.copy(in,out,4000000,null);
   JSONArray a=new JSONArray(out.toString("UTF-8"));Archive.require(a.length()>0&&a.length()<20000,"Invalid listing");
   for(int j=0;j<a.length();j++)Archive.require(a.getJSONArray(j).getString(3).matches("app-[a-zA-Z0-9_-]+[.]html"),"Unknown address");
   return a;}
 }
 void refresh(){new Thread(()->{
  try{HttpURLConnection c=(HttpURLConnection)new URL(HOST+"astra.json").openConnection();c.setInstanceFollowRedirects(false);c.setConnectTimeout(9000);c.setReadTimeout(15000);
   if(c.getResponseCode()!=200)throw new IOException();JSONArray a=parse(c.getInputStream());runOnUiThread(()->{catalog=a;show();note("Catalog refreshed");});}
  catch(Exception e){runOnUiThread(()->note("Refresh unavailable. Showing the current catalog."));}
 }).start();}
 void filters(){bar.removeAllViews();for(String s:new String[]{"All","AI assistants","AI tools","VPN","Messaging","Saved","Utilities","Games","Security","Photography","Media"}){
  bar.addView(button(s,filter.equals(s),v->{filter=s;filters();show();}));gap(bar,7);}}
 void show(){
  if(catalog==null)return;rows.clear();String q=search.getText().toString().toLowerCase(Locale.ROOT).trim();
  for(int n=0;n<catalog.length();n++){JSONArray a=catalog.optJSONArray(n);
   if(!filter.equals("All")&&!filter.equals(a.optString(1))&&!(filter.equals("Saved")&&getPreferences(0).getBoolean(a.optString(3),false)))continue;
   if((a.optString(0)+" "+a.optString(1)+" "+a.optString(2)+" "+a.optString(3)).toLowerCase(Locale.ROOT).contains(q))rows.add(a);}
  if(!q.isEmpty())rows.sort(Comparator.comparingInt(a->a.optString(0).toLowerCase(Locale.ROOT).startsWith(q)?0:1));
  count.setText(rows.size()+" apps  ·  Hold to save");((BaseAdapter)list.getAdapter()).notifyDataSetChanged();list.setSelection(0);
  list.setOnItemLongClickListener((p,v,n,id)->{String k=rows.get(n).optString(3);boolean saved=!getPreferences(0).getBoolean(k,false);getPreferences(0).edit().putBoolean(k,saved).apply();note(saved?"Saved":"Removed");show();return true;});
 }
 void choose(){
  if(working)return;
  Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
  try{startActivityForResult(i,7);}catch(Exception e){note("File picker unavailable");}
 }
 void busy(String message){progress.setText(message);progress.setVisibility(0);working=true;}
 void clear(){if(dir!=null){File[] fs=dir.listFiles();if(fs!=null)for(File f:fs)f.delete();dir.delete();dir=null;}parts=null;working=false;progress.setVisibility(8);}
 void error(String msg){clear();if(!isDestroyed())new AlertDialog.Builder(this).setTitle("Cannot install").setMessage(msg).setPositiveButton("Close",null).show();}
 protected void onActivityResult(int request,int status,Intent data){
  super.onActivityResult(request,status,data);
  if(request==8&&parts!=null){if(getPackageManager().canRequestPackageInstalls())review();else clear();return;}
  if(request!=7||status!=RESULT_OK||data==null||data.getData()==null||!"content".equals(data.getData().getScheme()))return;
  Uri uri=data.getData();busy("Reading the selected package…");
  new Thread(()->{try{
   dir=java.nio.file.Files.createTempDirectory(getCacheDir().toPath(),"pick").toFile();
   File f=new File(dir,"input.apk");MessageDigest md=MessageDigest.getInstance("SHA-256");
   long bytes;
   try(InputStream in=getContentResolver().openInputStream(uri);FileOutputStream out=new FileOutputStream(f)){bytes=Archive.copy(in,out,Archive.LIMIT,md);}
   parts=Archive.unpack(f,dir);PackageInfo info=null;
   for(File part:parts){
    PackageInfo pi=getPackageManager().getPackageArchiveInfo(part.getPath(),0);
    if(pi!=null){Archive.require(!getPackageName().equals(pi.packageName),"Self-updates are disabled.");if(info!=null)Archive.require(info.packageName.equals(pi.packageName),"Mixed packages are unsupported.");info=pi;}
   }
   Archive.require(info!=null,"A readable base APK is required.");
   StringBuilder digest=new StringBuilder();for(byte v:md.digest())digest.append(String.format(Locale.ROOT,"%02x",v&255));
   summary=info.packageName+"\nVersion "+(info.versionName==null?"unspecified":info.versionName)+"   ·   "+parts.size()+" APK file(s)\n"+String.format(Locale.ROOT,"%.1f MiB",bytes/1048576.0)+"\n\nFile SHA-256\n"+digest+"\n\nContinue only if you trust the source. Android checks the package and asks you to confirm.";
   runOnUiThread(this::review);
  }catch(Exception e){runOnUiThread(()->error(e instanceof IOException&&e.getMessage()!=null?e.getMessage():"This file could not be read."));}}).start();
 }
 void review(){
  if(isDestroyed()||isFinishing()){clear();return;}
  progress.setText("Waiting for your confirmation");boolean allowed=getPackageManager().canRequestPackageInstalls();
  new AlertDialog.Builder(this).setTitle("Review installation").setMessage(summary+(allowed?"":"\n\nAndroid needs permission to install from HB. You may turn it off again in Settings."))
   .setOnCancelListener(d->clear()).setNegativeButton("Cancel",(d,i)->clear()).setPositiveButton(allowed?"Continue":"Open settings",(d,i)->{
    if(allowed)install();else try{startActivityForResult(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+getPackageName())),8);}catch(Exception e){error("Installation is disabled on this device.");}
   }).show();
 }
 void install(){
  busy("Preparing Android confirmation…");
  new Thread(()->{
   PackageInstaller installer=getPackageManager().getPackageInstaller();int id=-1;
   try{
    SessionParams params=new SessionParams(SessionParams.MODE_FULL_INSTALL);
    if(Build.VERSION.SDK_INT>=31)params.setRequireUserAction(SessionParams.USER_ACTION_REQUIRED);
    id=installer.createSession(params);
    try(Session session=installer.openSession(id)){
     int n=0;for(File f:parts)try(InputStream in=new FileInputStream(f);OutputStream out=session.openWrite("pkg"+(n++)+".apk",0,f.length())){Archive.copy(in,out,Archive.LIMIT,null);session.fsync(out);}
     Intent callback=new Intent(this,Result.class).setAction(getPackageName()+".RESULT."+id);
     PendingIntent pi=PendingIntent.getActivity(this,id,callback,PendingIntent.FLAG_UPDATE_CURRENT|(Build.VERSION.SDK_INT>=31?PendingIntent.FLAG_MUTABLE:0));
     session.commit(pi.getIntentSender());
    }
    runOnUiThread(this::clear);
   }catch(Exception e){if(id>=0)try{installer.abandonSession(id);}catch(Exception ignore){}runOnUiThread(()->error("Android rejected the session. Check storage, format and device restrictions."));}
  }).start();
 }
}
