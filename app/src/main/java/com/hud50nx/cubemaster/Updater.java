package com.hud50nx.cubemaster;
import android.app.*;import android.content.*;import android.content.pm.*;import android.net.Uri;import android.os.*;import android.provider.Settings;import android.widget.Toast;
import java.io.*;import java.net.*;import java.security.*;import java.util.*;import org.json.*;
final class Updater {
 final Activity a; boolean checking,downloading; File pending; static final String BASE="https://github.com/HUD50NX/CubeMaster/releases/download/";
 Updater(Activity a){this.a=a;}
 void msg(String s){a.runOnUiThread(()->Toast.makeText(a,s,Toast.LENGTH_LONG).show());}
 boolean alive(){return !a.isFinishing()&&!a.isDestroyed();}
 void check(boolean manual){if(checking||downloading)return;checking=true;new Thread(()->{try{
 JSONObject j=new JSONObject(new String(fetch("https://api.github.com/repos/HUD50NX/CubeMaster/releases/latest",1024*1024),java.nio.charset.StandardCharsets.UTF_8));String tag=j.getString("tag_name");
 String local=a.getPackageManager().getPackageInfo(a.getPackageName(),0).versionName;
 if(!newer(tag,local)){if(manual)msg("Você já está na versão mais recente.");return;}
 String url=null,digest=null;JSONArray assets=j.getJSONArray("assets");for(int i=0;i<assets.length();i++){JSONObject x=assets.getJSONObject(i);if("CubeMaster.apk".equals(x.optString("name"))){url=x.getString("browser_download_url");digest=x.optString("digest");}}
 if(url==null||!url.startsWith(BASE)||digest==null||!digest.matches("sha256:[0-9a-fA-F]{64}"))throw new IOException("APK oficial sem hash verificável");
 final String u=url,h=digest.substring(7);
 a.runOnUiThread(()->{if(alive())new AlertDialog.Builder(a).setTitle("CubeMaster "+tag).setMessage("Nova versão disponível. Baixe e confirme a instalação pelo Android. Seus dados serão preservados se a assinatura for a mesma.").setNegativeButton("Agora não",null).setPositiveButton("Atualizar",(d,w)->download(u,h)).show();});
 }catch(Exception e){if(manual)msg("Não foi possível verificar: "+e.getMessage());}finally{checking=false;}}).start();}
 static boolean newer(String x,String y){String[] p=x.replaceFirst("^v","").split("\\."),q=y.split("\\.");for(int i=0;i<Math.max(p.length,q.length);i++){int m=i<p.length?Integer.parseInt(p[i]):0,n=i<q.length?Integer.parseInt(q[i]):0;if(m!=n)return m>n;}return false;}
 static InputStream stream(String u)throws Exception{HttpURLConnection c=(HttpURLConnection)new URL(u).openConnection();c.setConnectTimeout(10000);c.setReadTimeout(30000);c.setRequestProperty("Accept","application/json");c.setRequestProperty("User-Agent","CubeMaster-Android");return c.getInputStream();}
 static byte[] fetch(String u,int lim)throws Exception{try(InputStream in=stream(u);ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){if(out.size()+n>lim)throw new IOException("Limite de tamanho");out.write(b,0,n);}return out.toByteArray();}}
 void download(String url,String hash){if(downloading)return;downloading=true;ProgressDialog p=new ProgressDialog(a);p.setMessage("Baixando e verificando APK…");p.setCancelable(false);p.show();new Thread(()->{try{
 File f=new File(a.getCacheDir(),"update.apk");MessageDigest md=MessageDigest.getInstance("SHA-256");try(InputStream in=stream(url);FileOutputStream o=new FileOutputStream(f)){byte[] b=new byte[16384];int n,total=0;while((n=in.read(b))!=-1){total+=n;if(total>60*1024*1024)throw new IOException("APK grande demais");md.update(b,0,n);o.write(b,0,n);}}
 if(!Protocol.hex(md.digest()).equalsIgnoreCase(hash))throw new IOException("Hash do APK incorreto");
 PackageManager pm=a.getPackageManager();PackageInfo old=pm.getPackageInfo(a.getPackageName(),PackageManager.GET_SIGNATURES),next=pm.getPackageArchiveInfo(f.getPath(),PackageManager.GET_SIGNATURES);
 if(next==null||!a.getPackageName().equals(next.packageName)||!Arrays.equals(old.signatures,next.signatures)||next.versionCode<=old.versionCode)throw new IOException("APK incompatível com a assinatura ou versão instalada. Exporte seus backups antes de migrar da versão de testes.");
 a.runOnUiThread(()->{if(alive()){p.dismiss();pending=f;resumeInstall();}});
 }catch(Exception e){a.runOnUiThread(()->{if(alive())p.dismiss();msg(e.getMessage());});}finally{downloading=false;}}).start();}
 void resumeInstall(){if(pending==null||!alive())return;try{if(Build.VERSION.SDK_INT>=26&&!a.getPackageManager().canRequestPackageInstalls()){a.startActivityForResult(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+a.getPackageName())),801);return;}
 File f=pending;pending=null;PackageInstaller pi=a.getPackageManager().getPackageInstaller();PackageInstaller.SessionParams p=new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);p.setAppPackageName(a.getPackageName());if(Build.VERSION.SDK_INT>=31)p.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_REQUIRED);
 int id=pi.createSession(p);try(PackageInstaller.Session s=pi.openSession(id);InputStream in=new FileInputStream(f)){try(OutputStream out=s.openWrite("base.apk",0,f.length())){byte[] b=new byte[16384];int n;while((n=in.read(b))!=-1)out.write(b,0,n);s.fsync(out);}PendingIntent reply=PendingIntent.getBroadcast(a,id,new Intent(a,UpdateReceiver.class),PendingIntent.FLAG_UPDATE_CURRENT|(Build.VERSION.SDK_INT>=31?PendingIntent.FLAG_MUTABLE:0));s.commit(reply.getIntentSender());}
 }catch(Exception e){msg("Instalação: "+e.getMessage());}}
}