package com.hud50nx.cubemaster;
import java.util.Arrays;
import java.io.ByteArrayOutputStream;
final class Protocol {
 static int u(byte b){return b&255;}
 static void put(byte[] b,int o,long n,int k){for(int i=0;i<k;i++)b[o+i]=(byte)(n>>>(8*i));}
 static long get(byte[] b,int o,int k){long n=0;for(int i=0;i<k;i++)n|=(long)u(b[o+i])<<(8*i);return n;}
 static byte[] frame(int type,byte[] c){byte[] p=new byte[c.length+7];p[1]=89;p[2]=(byte)type;put(p,3,c.length,3);System.arraycopy(c,0,p,6,c.length);int sum=0;for(byte v:c)sum+=u(v);p[p.length-1]=(byte)~sum;ByteArrayOutputStream o=new ByteArrayOutputStream();o.write(240);int a=0,n=0;for(byte v:p){a|=u(v)<<n;n+=8;while(n>=7){o.write(a&127);a>>>=7;n-=7;}}if(n>0)o.write(a&127);o.write(247);return o.toByteArray();}
 static byte[] decode(byte[] f){if(f.length<3||u(f[0])!=240||u(f[f.length-1])!=247)throw new IllegalArgumentException("SysEx");ByteArrayOutputStream o=new ByteArrayOutputStream();int a=0,n=0;for(int i=1;i<f.length-1;i++){if(u(f[i])>127)throw new IllegalArgumentException("septeto");a|=u(f[i])<<n;n+=7;if(n>=8){o.write(a&255);a>>>=8;n-=8;}}byte[] p=o.toByteArray();if(p.length<7||p[0]!=0||p[1]!=89)throw new IllegalArgumentException("header");int len=(int)get(p,3,3);if(p.length!=len+7)throw new IllegalArgumentException("length");int sum=0;for(int i=6;i<p.length;i++)sum+=u(p[i]);if((sum&255)!=255)throw new IllegalArgumentException("checksum");return p;}
 static byte[] read(int m,long a,int n){byte[] b=new byte[8];b[0]=(byte)m;put(b,1,a,4);put(b,5,n,3);return frame(35,b);}
 static byte[] write(int m,long a,byte[] d){byte[] b=new byte[8+d.length];b[0]=(byte)m;put(b,1,a,4);put(b,5,d.length,3);System.arraycopy(d,0,b,8,d.length);return frame(34,b);}
 static byte[] erase8(){byte[] b=new byte[5];put(b,1,0x70000,4);return frame(33,b);}
 static byte[] data(byte[] p,int m,long a,int n){if(u(p[2])!=35||p.length!=15+n||u(p[6])!=m||get(p,7,4)!=a||get(p,11,3)!=n)throw new IllegalArgumentException("Resposta diferente da solicitada");return Arrays.copyOfRange(p,14,14+n);}
 static byte[] hex(String s){byte[] b=new byte[s.length()/2];for(int i=0;i<b.length;i++)b[i]=(byte)Integer.parseInt(s.substring(i*2,i*2+2),16);return b;}
 static String hex(byte[] b){StringBuilder s=new StringBuilder();for(byte v:b)s.append(String.format("%02x",u(v)));return s.toString();}
 public static void main(String[] args){byte[] f=hex("f00032455801004029491c0d7a5465503a624a090a262c1e10204000011260040a152c5c40114307f7");byte[] p=decode(f);if(!Arrays.equals(f,frame(17,Arrays.copyOfRange(p,6,p.length-1))))throw new AssertionError("identity fixture");byte[] d=new byte[128];for(int i=0;i<128;i++)d[i]=(byte)(i*3);byte[] w=write(5,0x80000000L,d);if(!Arrays.equals(d,Arrays.copyOfRange(decode(w),14,142)))throw new AssertionError("roundtrip");System.out.println("Protocol fixtures OK");}
}