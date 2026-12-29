package store.hb.apk;
import java.io.*;
import java.util.*;
import java.util.zip.*;
import java.security.MessageDigest;

final class Archive {
 static final long LIMIT=1536L*1024*1024;
 static void require(boolean ok,String message)throws IOException{if(!ok)throw new IOException(message);}
 static long copy(InputStream src,OutputStream dest,long remaining,MessageDigest md)throws IOException{
  byte[] b=new byte[65536];long total=0;
  for(int n;(n=src.read(b))!=-1;){
   total+=n; require(total<=remaining,"The package exceeds the 1.5 GiB limit.");
   if(md!=null)md.update(b,0,n);dest.write(b,0,n);
  }
  return total;
 }
 static List<File> unpack(File source, File dir)throws IOException{
  List<File> files=new ArrayList<>();
  try(ZipFile z=new ZipFile(source)){
   if(z.getEntry("AndroidManifest.xml")!=null){files.add(source);return files;}
   long room=LIMIT;
   Set<String> seen=new HashSet<>();
   Enumeration<? extends ZipEntry> entries=z.entries();
   while(entries.hasMoreElements()){
    ZipEntry entry=entries.nextElement();
    String name=entry.getName().toLowerCase(Locale.ROOT);
    require(!name.contains("..")&&!name.startsWith("/")&&!name.contains("\\")&&seen.add(name)&&seen.size()<=512,"Invalid or duplicate archive entry.");
    require(!name.endsWith(".obb")&&!name.startsWith("android/obb/"),"Expansion data is unsupported. Use the publisher installer.");
    if(entry.isDirectory()||!name.endsWith(".apk"))continue;
    require(files.size()<96&&entry.getSize()>0&&entry.getSize()<=room,"Invalid or oversized split APK.");
    File dest=new File(dir,"part"+files.size()+".apk");
    try(InputStream in=z.getInputStream(entry);FileOutputStream out=new FileOutputStream(dest)){
     long size=copy(in,out,room,null);
     require(size==entry.getSize(),"Truncated split APK.");room-=size;
    }
    files.add(dest);
   }
  }
  require(!files.isEmpty(),"Select an APK or a compatible XAPK file.");
  return files;
 }
}
