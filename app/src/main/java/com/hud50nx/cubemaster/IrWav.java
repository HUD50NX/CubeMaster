package com.hud50nx.cubemaster;
import java.nio.*;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
final class IrWav {
 static final int SAMPLES=512, RATE=48000;
 final byte[] sector; final int rate,channels,bits,frames,format; final float peak;
 IrWav(byte[] s,int rate,int ch,int bits,int frames,int fmt,float peak){sector=s;this.rate=rate;channels=ch;this.bits=bits;this.frames=frames;format=fmt;this.peak=peak;}
 static String tag(byte[] d,int o){return new String(d,o,4,StandardCharsets.US_ASCII);}
 static IrWav parse(byte[] d)throws IOException{
 if(d.length<44||!tag(d,0).equals("RIFF")||!tag(d,8).equals("WAVE"))throw new IOException("Selecione um IR de gabinete WAV (RIFF).");
 ByteBuffer b=ByteBuffer.wrap(d).order(ByteOrder.LITTLE_ENDIAN);int fmt=-1,fs=0,dat=-1,len=0;
 for(int p=12;p+8<=d.length;){int n=b.getInt(p+4);if(n<0||n>d.length-p-8)throw new IOException("WAV truncado");String t=tag(d,p);if(t.equals("fmt ")&&n>=16){fmt=p+8;fs=n;}if(t.equals("data")){dat=p+8;len=n;}p+=8+n+(n&1);}
 if(fmt<0||dat<0)throw new IOException("WAV sem dados");int format=b.getShort(fmt)&65535,ch=b.getShort(fmt+2)&65535,rate=b.getInt(fmt+4),align=b.getShort(fmt+12)&65535,bits=b.getShort(fmt+14)&65535;
 if(format==65534){if(fs<40)throw new IOException("WAV extensível inválido");int valid=b.getShort(fmt+18)&65535;if(valid!=bits)throw new IOException("WAV com bits válidos diferentes do contêiner");byte[] guid={0,0,0,0,16,0,(byte)128,0,0,(byte)170,0,56,(byte)155,113};for(int i=0;i<14;i++)if(d[fmt+26+i]!=guid[i])throw new IOException("Subformato WAV não suportado");format=b.getShort(fmt+24)&65535;}
 if(!((format==1&&(bits==16||bits==24||bits==32))||(format==3&&bits==32))||ch<1||ch>8||rate<8000||rate>192000||align!=ch*(bits/8))throw new IOException("Use WAV PCM 16/24/32 bits ou float32, 8–192 kHz.");
 int frames=len/align;if(frames<1)throw new IOException("WAV vazio");ByteBuffer out=ByteBuffer.allocate(4096).order(ByteOrder.LITTLE_ENDIAN);out.putInt(0);out.putFloat(.5f);float peak=0;
 for(int j=0;j<SAMPLES;j++){double src=j*rate/(double)RATE;int k=(int)src;float v=0;if(k<frames){int next=Math.min(k+1,frames-1);for(int c=0;c<ch;c++){float a=sample(b,dat+k*align+c*(bits/8),bits,format),z=sample(b,dat+next*align+c*(bits/8),bits,format);v+=(float)((a+(z-a)*(src-k))/ch);}}if(!Float.isFinite(v))throw new IOException("Amostra inválida");v=Math.max(-1,Math.min(1,v));peak=Math.max(peak,Math.abs(v));out.putFloat(v);}
 if(peak<0.000001f)throw new IOException("IR silencioso no trecho utilizado");return new IrWav(out.array(),rate,ch,bits,frames,format,peak);
 }
 static float sample(ByteBuffer b,int p,int bits,int fmt)throws IOException{float v;if(fmt==3)v=b.getFloat(p);else if(bits==16)v=b.getShort(p)/32768f;else if(bits==24){int n=(b.get(p)&255)|((b.get(p+1)&255)<<8)|(b.get(p+2)<<16);v=n/8388608f;}else v=(float)(b.getInt(p)/2147483648.0);if(!Float.isFinite(v))throw new IOException("WAV contém NaN/Inf");return v;}
 String description(){return rate+" Hz • "+bits+" bits"+(format==3?" float":" PCM")+" • "+channels+" canal(is)\n"+frames+" amostras de origem → 512 mono / 48 kHz (10,67 ms)\n"+(frames*48000.0/rate>512?"O restante da cauda será cortado.":"Preenchimento com zeros se necessário.");}
 static byte[] fixture(int bits,int format){int n=bits/8;ByteBuffer b=ByteBuffer.allocate(44+2*n).order(ByteOrder.LITTLE_ENDIAN);b.put("RIFF".getBytes(StandardCharsets.US_ASCII)).putInt(36+2*n).put("WAVEfmt ".getBytes(StandardCharsets.US_ASCII)).putInt(16).putShort((short)format).putShort((short)1).putInt(48000).putInt(48000*n).putShort((short)n).putShort((short)bits).put("data".getBytes(StandardCharsets.US_ASCII)).putInt(2*n);if(format==3)b.putFloat(.5f).putFloat(0);else if(bits==16)b.putShort((short)16384).putShort((short)0);else if(bits==24)b.put(new byte[]{0,0,64,0,0,0});else b.putInt(1073741824).putInt(0);return b.array();}
 public static void main(String[] args)throws Exception{for(int[] f:new int[][]{{16,1},{24,1},{32,1},{32,3}}){IrWav w=parse(fixture(f[0],f[1]));if(w.sector.length!=4096||ByteBuffer.wrap(w.sector).order(ByteOrder.LITTLE_ENDIAN).getFloat(8)!=.5f)throw new AssertionError("IR conversion");}try{parse(new byte[44]);throw new AssertionError("invalid accepted");}catch(IOException ok){}System.out.println("IR WAV fixtures OK");}
}