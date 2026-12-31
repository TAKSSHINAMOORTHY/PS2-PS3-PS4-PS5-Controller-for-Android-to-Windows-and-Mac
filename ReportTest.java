package dev.tak.pulsepad;
import java.util.Arrays;
public class ReportTest {
    public static void main(String[] args){
        Report r=new Report();
        assert Arrays.equals(r.bytes(),new byte[]{0,0,8,-128,-128,-128,-128,0,0});
        r.stick(0,.03f,.03f);
        assert r.axes[0]==128 && r.axes[1]==128;
        r.stick(0,2,0);
        r.stick(2,0,-1);
        r.keys=1025;
        r.hat=7;
        r.axes[4]=255;
        r.axes[5]=120;
        assert Arrays.equals(r.bytes(),new byte[]{1,4,7,-1,-128,-128,1,-1,120});
        byte[] d=Report.descriptor();
        assert d[3]==5 && d[d.length-1]==(byte)192;
        // Reset physical maximum after the D-pad, before the six analog axes.
        assert Report.HID.contains("8142650046ff007504950181030930");
        byte[] neutral=new Report().bytes();
        assert Arrays.equals(Report.wire(neutral,true),new byte[]{-128,-128,-128,-128,8,0,0,0,0});
        assert Report.wire(neutral,false)==neutral;
        int[] expected={0x20,0x40,0x10,0x80,0x100,0x200,0x1000,0x2000,0x4000,0x8000,0x10000};
        for(int i=0;i<11;i++){
            Report one=new Report();one.keys=1<<i;
            byte[] out=Report.wire(one.bytes(),true);
            assert ((out[4]&255)|((out[5]&255)<<8)|((out[6]&255)<<16))==(expected[i]|8);
        }
        assert Arrays.equals(Report.wire(r.bytes(),true),new byte[]{-1,-128,-128,1,39,12,1,-1,120});
        java.util.Set<String> signals=new java.util.HashSet<>();
        for(int i=0;i<Report.BINDINGS.length;i++){
            byte[] signal=Report.wire(Report.binding(i).bytes(),true);
            assert !Arrays.equals(signal,Report.wire(neutral,true));
            assert signals.add(Arrays.toString(signal));
        }
        assert signals.size()==25;
        assert Report.binding(16).axes[1]==1 && Report.binding(21).axes[2]==255;
        System.out.println("Report tests passed");
    }
}
