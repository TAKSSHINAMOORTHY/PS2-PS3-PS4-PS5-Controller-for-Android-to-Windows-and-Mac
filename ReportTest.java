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
        System.out.println("Report tests passed");
    }
}
