package com.white.anita;
import java.nio.*;
import java.nio.file.*;
public final class WakeSegmentFixtures {
    static void yes(boolean v){if(!v)throw new AssertionError();}
    static short[] constant(int v){short[] a=new short[WakeSegment.FRAME];java.util.Arrays.fill(a,(short)v);return a;}
    public static void main(String[] args)throws Exception{
        yes(WakeSegment.exactName("aːnit̪a"));yes(WakeSegment.exactName("aanitaː"));
        for(String s:new String[]{"anitan","manita","anita yok","alita","anitɛn","anika","anita anita","","anıt"})yes(!WakeSegment.exactName(s));
        WakeSegment a=new WakeSegment();
        for(int i=0;i<100;i++)yes(a.accept(constant(30))==null);
        for(int i=0;i<28;i++)yes(a.accept(constant(1500))==null);
        float[] out=null;
        for(int i=0;i<12;i++){float[] x=a.accept(constant(30));if(x!=null)out=x;}yes(out!=null);
        for(int i=0;i<100;i++)yes(a.accept(constant(1500))==null);
        for(int i=0;i<20;i++)yes(a.accept(constant(30))==null);
        for(int i=0;i<4;i++)yes(a.accept(constant(1500))==null);
        for(int i=0;i<15;i++)yes(a.accept(constant(30))==null);
        System.out.println("WakeSegment: exact name, silence, long speech and short noise passed.");
        if(args.length==2){
            Path input=Paths.get(args[0]),output=Paths.get(args[1]);Files.createDirectories(output);
            try(DirectoryStream<Path> files=Files.newDirectoryStream(input,"*.pcm")){
                for(Path p:files){
                    byte[] raw=Files.readAllBytes(p);ByteBuffer b=ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN);
                    WakeSegment seg=new WakeSegment();
                    for(int i=0;i<12;i++)seg.accept(constant(0));
                    int count=0;
                    while(b.remaining()>0){
                        short[] f=new short[WakeSegment.FRAME];for(int i=0;i<f.length&&b.remaining()>=2;i++)f[i]=b.getShort();
                        float[] clip=seg.accept(f);if(clip!=null)save(output,p,count++,clip);
                    }
                    for(int i=0;i<15;i++){float[] clip=seg.accept(constant(0));if(clip!=null)save(output,p,count++,clip);}
                }
            }
        }
    }
    static void save(Path out,Path p,int n,float[] x)throws Exception{
        ByteBuffer b=ByteBuffer.allocate(x.length*4).order(ByteOrder.LITTLE_ENDIAN);
        for(float f:x)b.putFloat(f);Files.write(out.resolve(p.getFileName().toString()+"."+n+".f32"),b.array());
    }
}
