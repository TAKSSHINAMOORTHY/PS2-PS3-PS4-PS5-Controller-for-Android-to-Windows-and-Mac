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

    public static void main(String[] args){
        byte[] desc=BluetoothLayout.descriptor();
        assert bits(desc)==72 : "Expected 72-bit DS4 Report ID 1 payload, got "+bits(desc);
        assert desc[0]==0x05 && desc[1]==0x01 && desc[2]==0x09 && desc[3]==0x05;
        assert desc[desc.length-1]==(byte)0xc0;

        Report r=new Report();
        assert Arrays.equals(BluetoothLayout.encode(r.bytes()),new byte[]{-128,-128,-128,-128,8,0,0,0,0});

        // Exhaustively verify all 2,048 button combinations x 9 hat states = 18,432 DS4 packets.
        int[] source={2,0,1,3,4,5,-1,-1,6,7,8,9,10};
        for(int k=0;k<2048;k++)for(int h=0;h<=8;h++){
            r.keys=k;r.hat=h;
            r.axes=new int[]{0,255,255,0,255,255};
            byte[] ds4=BluetoothLayout.encode(r.bytes());
            assert ds4.length==9;
            assert (ds4[4]&15)==h;
            int packed=((ds4[4]&255)>>4)|((ds4[5]&255)<<4)|((ds4[6]&255)<<12);
            int expect=(1<<6)|(1<<7); // digital L2/R2 active when analog triggers > 30
            for(int b=0;b<13;b++)if(source[b]>=0&&(k&(1<<source[b]))!=0)expect|=1<<b;
            assert packed==expect : "Mismatch for k="+k+" h="+h+": got "+packed+" expected "+expect;
            assert ds4[0]==0 && ds4[1]==-1 && ds4[2]==-1 && ds4[3]==0 && ds4[7]==-1 && ds4[8]==-1;
        }
        // Verify digital L2/R2 clear below threshold (30).
        r.keys=0;r.hat=8;r.axes=new int[]{128,128,128,128,30,30};
        byte[] low=BluetoothLayout.encode(r.bytes());
        assert low[5]==0 && low[7]==30 && low[8]==30;
        r.axes[4]=31;r.axes[5]=31;
        byte[] high=BluetoothLayout.encode(r.bytes());
        assert (high[5]&0x0c)==0x0c && high[7]==31 && high[8]==31;

        System.out.println("DualShock 4 HID descriptor, thresholds and 18432 report combinations passed");
    }
}
