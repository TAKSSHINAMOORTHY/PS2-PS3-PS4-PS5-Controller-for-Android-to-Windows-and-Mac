package dev.tak.pulsepad;
import java.util.Arrays;
public class BluetoothLayoutTest {
    static int bits(byte[] d){
        int width=0,count=0,total=0;
        for(int i=0;i<d.length;){
            int tag=d[i++]&255,n=tag&3,value=0;
            if(n==3)n=4;
            for(int j=0;j<n;j++)value|=(d[i++]&255)<<(8*j);
            if(tag==0x75)width=value;
            if(tag==0x95)count=value;
            if(tag==0x85)assert value==1;
            if(tag==0x81)total+=width*count;
        }
        return total;
    }
    static void keys(Report r,int... expected){
        byte[] b=new byte[8];
        for(int i=0;i<expected.length;i++)b[i+2]=(byte)expected[i];
        assert Arrays.equals(b,BluetoothLayout.KEYS.encode(r.bytes()));
    }
    public static void main(String[] args){
        Report r=new Report();
        for(BluetoothLayout m:BluetoothLayout.values())
            assert bits(m.descriptor())==8*m.encode(r.bytes()).length;
        keys(r);
        int[] keyboard={14,15,13,12,20,8,42,40,31,33};
        for(int i=0;i<keyboard.length;i++){r.keys=1<<i;keys(r,keyboard[i]);}
        r.keys=1024;keys(r);
        r.keys=0;
        int[][] hats={{82},{82,79},{79},{79,81},{81},{81,80},{80},{82,80},{}};
        for(int i=0;i<9;i++){r.hat=i;keys(r,hats[i]);}
        for(int i=0;i<4;i++){
            r.axes[i]=0;keys(r,new int[]{4,26,9,23}[i]);
            r.axes[i]=255;keys(r,new int[]{7,22,11,10}[i]);
            r.axes[i]=128;keys(r);
        }
        r.axes=new int[]{0,255,255,0,255,255};keys(r,30,32,4,22,11,23);
        for(int k=0;k<2048;k++)for(int h=0;h<=8;h++){
            r.keys=k;r.hat=h;
            byte[] data=r.bytes(),ps=BluetoothLayout.PS.encode(data);
            assert Arrays.equals(Report.hidBytes(data),BluetoothLayout.GAMEPAD.encode(data));
            assert (ps[4]&15)==h;
            int packed=((ps[4]&255)>>4)|((ps[5]&255)<<4)|((ps[6]&255)<<12);
            int expect=192;
            int[] source={2,0,1,3,4,5,-1,-1,6,7,8,9,10};
            for(int b=0;b<13;b++)if(source[b]>=0&&(k&(1<<source[b]))!=0)expect|=1<<b;
            assert packed==expect;
            assert ps[0]==0&&ps[1]==-1&&ps[2]==-1&&ps[3]==0&&ps[7]==-1&&ps[8]==-1;
            assert BluetoothLayout.KEYS.encode(data).length==8;
        }
        keys(new Report());
        System.out.println("Bluetooth report sizes, keyboard bindings and 18432 layout combinations passed");
    }
}
