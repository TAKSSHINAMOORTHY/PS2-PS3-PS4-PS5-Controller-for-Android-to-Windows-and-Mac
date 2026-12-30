package dev.tak.pulsepad;

class Report {
    static final String HID="05010905a10185010509190129101500250175019510810205010939150025073500463b016514750495018142650046ff00750495018103093009310933093409320935150026ff00750895068102c0";
    static byte[] descriptor(){
        byte[] b=new byte[HID.length()/2];
        for(int i=0;i<b.length;i++) b[i]=(byte)Integer.parseInt(HID.substring(i*2,i*2+2),16);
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
    void stick(int n,float x,float y){
        double d=Math.hypot(x,y);
        double scale=d<.08?0:127*Math.min(1,(d-.08)/.92)/d;
        axes[n]=128+(int)Math.round(x*scale);
        axes[n+1]=128+(int)Math.round(y*scale);
    }
}
