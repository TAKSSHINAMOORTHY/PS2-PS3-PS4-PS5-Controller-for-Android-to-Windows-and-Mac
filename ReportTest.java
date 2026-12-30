package dev.tak.pulsepad;
import java.util.Arrays;
public class ReportTest {
    public static void main(String[] args){
        Report r=new Report();
        assert Arrays.equals(r.bytes(),new byte[]{0,0,8,-128,-128,-128,-128,0,0});
        assert Arrays.equals(r.hidBytes(),new byte[]{0,0,8,-128,-128,0,-128,-128,0});
        r.stick(0,.03f,.03f);
        assert r.axes[0]==128 && r.axes[1]==128;
        r.stick(0,2,0);
        r.stick(2,0,-1);
        r.keys=0xf800|1025; // high unused bits must be masked in hidBytes()
        r.hat=7;
        r.axes[4]=255;
        r.axes[5]=120;
        assert Arrays.equals(r.bytes(),new byte[]{1,(byte)0xfc,7,-1,-128,-128,1,-1,120});
        assert Arrays.equals(r.hidBytes(),new byte[]{1,4,7,-1,-128,-1,-128,1,120});
        byte[] d=Report.descriptor();
        assert d[0]==0x05 && d[1]==0x01 && d[2]==0x09 && d[3]==0x05;
        assert d[d.length-1]==(byte)0xc0;
        // Verify total input bits after Report ID 1 equals 72 bits (9 bytes) and axes are monotonic 0x30..0x35.
        int bits=0, size=0, count=0;
        int[] usages=new int[6];
        int ui=0;
        for(int i=0;i<d.length;){
            int prefix=d[i]&255;
            int len=prefix&3;
            int val=0;
            for(int k=0;k<len;k++)val|=(d[i+1+k]&255)<<(8*k);
            int tag=prefix&0xfc;
            if(tag==0x74)size=val;
            else if(tag==0x94)count=val;
            else if(tag==0x80)bits+=size*count;
            else if(tag==0x08 && val>=0x30 && val<=0x35)usages[ui++]=val;
            i+=1+len;
        }
        assert bits==72 : "Expected 72 input bits, got "+bits;
        assert ui==6 && Arrays.equals(usages,new int[]{0x30,0x31,0x32,0x33,0x34,0x35});
        System.out.println("Report tests passed");
    }
}
