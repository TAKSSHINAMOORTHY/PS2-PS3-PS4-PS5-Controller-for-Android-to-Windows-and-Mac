package dev.tak.pulsepad;

class Report {
    // Report ID 1: 11 buttons + 5 const pad bits, 4-bit hat (0..7, null 8) + 4 pad bits,
    // monotonic axes X, Y, Z(LT), Rx, Ry, Rz(RT) as 8-bit 0..255 with physical range reset.
    static final String HID="05010905a101850105091901290b150025017501950b810275019505810305010939150025073500463b016514750495018142650035004500750495018103093009310932093309340935150026ff00750895068102c0";
    static final int[] HID_AXIS_ORDER={0,1,4,2,3,5};
    static byte[] descriptor(){
        byte[] b=new byte[HID.length()/2];
        for(int i=0;i<b.length;i++) b[i]=(byte)Integer.parseInt(HID.substring(i*2,i*2+2),16);
        return b;
    }
    static byte[] hidBytes(byte[] s){
        byte[] b=new byte[9];
        int masked=((s[0]&255)|((s[1]&255)<<8))&0x07ff;
        b[0]=(byte)masked; b[1]=(byte)(masked>>8); b[2]=s[2];
        for(int i=0;i<6;i++) b[i+3]=s[3+HID_AXIS_ORDER[i]];
        return b;
    }
    int keys,hat=8;
    int[] axes={128,128,128,128,0,0};
    byte[] bytes(){
        byte[] b=new byte[9];
        b[0]=(byte)keys; b[1]=(byte)(keys>>8); b[2]=(byte)hat;
        for(int i=0;i<6;i++) b[i+3]=(byte)axes[i];
        return b;
    }
    byte[] hidBytes(){return hidBytes(bytes());}
    void stick(int n,float x,float y){
        double d=Math.hypot(x,y);
        double scale=d<.08?0:127*Math.min(1,(d-.08)/.92)/d;
        axes[n]=128+(int)Math.round(x*scale);
        axes[n+1]=128+(int)Math.round(y*scale);
    }
}
