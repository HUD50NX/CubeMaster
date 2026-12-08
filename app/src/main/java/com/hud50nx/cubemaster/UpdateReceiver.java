package com.hud50nx.cubemaster;
import android.content.*;import android.content.pm.PackageInstaller;import android.widget.Toast;
public class UpdateReceiver extends BroadcastReceiver{
 public void onReceive(Context c,Intent i){int s=i.getIntExtra(PackageInstaller.EXTRA_STATUS,PackageInstaller.STATUS_FAILURE);
 if(s==PackageInstaller.STATUS_PENDING_USER_ACTION){Intent a=i.getParcelableExtra(Intent.EXTRA_INTENT);if(a!=null){a.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);c.startActivity(a);}}
 else if(s!=PackageInstaller.STATUS_SUCCESS)Toast.makeText(c,"Instalação não concluída: "+i.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE),Toast.LENGTH_LONG).show();
 }
}