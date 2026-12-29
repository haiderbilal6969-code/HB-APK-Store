package store.hb.apk;
import android.app.*;
import android.content.*;
import android.content.pm.PackageInstaller;
import android.os.Bundle;
public final class Result extends Activity {
 public void onCreate(Bundle b){
  super.onCreate(b);
  Intent reply=getIntent();
  int status=reply.getIntExtra(PackageInstaller.EXTRA_STATUS,-99);
  if(status==PackageInstaller.STATUS_PENDING_USER_ACTION){
   Intent prompt=reply.getParcelableExtra(Intent.EXTRA_INTENT);
   if(prompt!=null){try{startActivity(prompt);finish();return;}catch(Exception ignored){}}
  }
  String message=status==0?"Installation complete":status==PackageInstaller.STATUS_FAILURE_ABORTED?"Installation cancelled":"Android could not install this package. Check compatibility, available storage and the signing certificate.";
  new AlertDialog.Builder(this).setMessage(message).setPositiveButton("Close",(d,i)->finish()).setOnCancelListener(d->finish()).show();
 }
}
