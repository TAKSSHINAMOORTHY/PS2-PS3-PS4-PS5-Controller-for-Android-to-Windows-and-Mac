package dev.tak.pulsepad;

class Report {
    static final String HID="05010905a10185010509190129101500250175019510810205010939150025073500463b016514750495018142650046ff00750495018103093009310933093409320935150026ff00750895068102c0";
    // Input report 1 from the connected 054c:09cc. Omit vendor feature and output reports.
    static final String DS4="05010905a10185010930093109320935150026ff0075089504810209391500250775049501814205091901290e150025017501950e8102750695018101050109330934150026ff00750895028102c0";
    static final int[] DS4_BITS={1,2,0,3,4,5,8,9,10,11,12};
    static byte[] wire(byte[] s,boolean ds4){
        if(!ds4)return s;
        int keys=(s[0]&255)|((s[1]&255)<<8),buttons=0;
        for(int i=0;i<DS4_BITS.length;i++)if((keys&(1<<i))!=0)buttons|=1<<DS4_BITS[i];
        if(s[7]!=0)buttons|=64;
        if(s[8]!=0)buttons|=128;
        int packed=(buttons<<4)|(s[2]&15);
        return new byte[]{s[3],s[4],s[5],s[6],(byte)packed,(byte)(packed>>8),(byte)(packed>>16),s[7],s[8]};
    }
    static byte[] descriptor(){return descriptor(false);}
    static byte[] descriptor(boolean ds4){
        String HID=ds4?DS4:Report.HID;
        byte[] b=new byte[HID.length()/2];
        for(int i=0;i<b.length;i++) b[i]=(byte)Integer.parseInt(HID.substring(i*2,i*2+2),16);
        return b;
    }
    static final String[] BINDINGS={"Cross","Circle","Square","Triangle","L1","R1","Select / Share","Start / Options","L3","R3","L2","R2","D-pad Up","D-pad Right","D-pad Down","D-pad Left","Left stick Up","Left stick Right","Left stick Down","Left stick Left","Right stick Up","Right stick Right","Right stick Down","Right stick Left","Home / PS"};
    static Report binding(int index){
        if(index<0 || index>=BINDINGS.length)throw new IllegalArgumentException();
        Report r=new Report();
        if(index<10 || index==24)r.keys=1<<(index==24?10:index);
        else if(index<12)r.axes[index-6]=255;
        else if(index<16)r.hat=2*(index-12);
        else{
            int direction=index%4;
            int axis=(index<20?0:2)+(direction%2==0?1:0);
            r.axes[axis]=(direction==0 || direction==3)?1:255;
        }
        return r;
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
