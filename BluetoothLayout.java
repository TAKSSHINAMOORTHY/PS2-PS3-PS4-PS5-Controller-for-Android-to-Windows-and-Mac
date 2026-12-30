package dev.tak.pulsepad;

/** Translate the internal report only at the Bluetooth boundary. */
enum BluetoothLayout {
    GAMEPAD("Gamepad · standard HID", Report.HID),
    PS("PlayStation layout · analog",
       "05010905a1018501" +
       // X/Y left, Z/Rz right. Reset the physical range before the hat.
       "0930093109320935150026ff00750895048102" +
       "0939150025073500463b0165147504950181426500" +
       // 13 buttons, then seven padding bits.
       "05091901290d15002501350045017501950d810295078103" +
       "050109330934150026ff00350046ff00750895028102c0"),
    KEYS("Keyboard fallback · digital",
       "05010906a1018501050719e029e715002501750195088102" +
       "7508950181031900296515002565750895068100c0");

    final String title;
    private final String hex;
    BluetoothLayout(String title,String hex){this.title=title;this.hex=hex;}
    byte[] descriptor(){
        byte[] d=new byte[hex.length()/2];
        for(int i=0;i<d.length;i++)d[i]=(byte)Integer.parseInt(hex.substring(2*i,2*i+2),16);
        return d;
    }
    // Cross, circle, square, triangle, L1, R1, select, start, L3, R3, home
    static final int[] PS_BITS={1,2,0,3,4,5,8,9,10,11,12};
    // PCSX2 keyboard bindings: K L J I Q E Backspace Return 2 4.
    // Home is intentionally unbound. No system shortcuts or text macros.
    static final int[] KEYS_BY_BUTTON={14,15,13,12,20,8,42,40,31,33};
    static final int[] DIRECTIONS={1,3,2,6,4,12,8,9,0};
    byte[] encode(byte[] s){
        if(this==GAMEPAD)return Report.hidBytes(s);
        int keys=(s[0]&255)|((s[1]&255)<<8);
        if(this==PS){
            int bits=0;
            for(int i=0;i<PS_BITS.length;i++)if((keys&(1<<i))!=0)bits|=1<<PS_BITS[i];
            if((s[7]&255)>30)bits|=64;
            if((s[8]&255)>30)bits|=128;
            int packed=(bits<<4)|s[2];
            return new byte[]{s[3],s[4],s[5],s[6],(byte)packed,(byte)(packed>>8),
                              (byte)(packed>>16),s[7],s[8]};
        }
        byte[] out=new byte[8];
        int n=2;
        for(int i=0;i<KEYS_BY_BUTTON.length;i++)if((keys&(1<<i))!=0 && n<8)out[n++]=(byte)KEYS_BY_BUTTON[i];
        if((s[7]&255)>30 && n<8)out[n++]=30; // 1
        if((s[8]&255)>30 && n<8)out[n++]=32; // 3
        int hat=DIRECTIONS[s[2]];
        for(int i=0;i<4;i++)if((hat&(1<<i))!=0 && n<8)out[n++]=(byte)ARROWS[i];
        for(int i=0;i<4 && n<8;i++){
            int v=(s[i+3]&255)-128;
            if(Math.abs(v)>=40)out[n++]=(byte)(v<0?NEG[i]:POS[i]);
        }
        return out;
    }
    static final int[] ARROWS={82,79,81,80};
    static final int[] NEG={4,26,9,23}; // A W F T
    static final int[] POS={7,22,11,10}; // D S H G
}
