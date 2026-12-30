package dev.tak.pulsepad;

/** Single DualShock 4 compatible Report ID 0x01 Bluetooth HID layout. */
final class BluetoothLayout {
    static final String TITLE="DualShock 4 · PlayStation layout";
    // Official-style 9-byte Report ID 0x01 descriptor:
    // X(LX), Y(LY), Z(RX), Rz(RY) [4x8b], Hat [4b], 14 buttons (b0..b13) [14b],
    // 6-bit vendor counter [6b], Rx(L2 analog), Ry(R2 analog) [2x8b] = 72 bits (9 bytes).
    static final String DS4_HID=
        "05010905a1018501" +
        "0930093109320935150026ff00750895048102" +
        "0939150025073500463b0165147504950181426500" +
        "05091901290e15002501350045017501950e8102" +
        "0600ff0920750695011500253f8102" +
        "050109330934150026ff00350046ff00750895028102c0";

    // Internal Report bits 0..10 -> DualShock 4 button bits:
    // Cross->b1, Circle->b2, Square->b0, Triangle->b3, L1->b4, R1->b5,
    // SELECT(Share)->b8, START(Options)->b9, L3->b10, R3->b11, HOME(PS)->b12.
    // Analog L2/R2 also assert digital L2->b6 and R2->b7 when > 30. Touchpad (b13) stays 0.
    static final int[] DS4_BITS={1,2,0,3,4,5,8,9,10,11,12};

    static byte[] descriptor(){
        byte[] d=new byte[DS4_HID.length()/2];
        for(int i=0;i<d.length;i++)d[i]=(byte)Integer.parseInt(DS4_HID.substring(2*i,2*i+2),16);
        return d;
    }

    static byte[] encode(byte[] s){
        int keys=(s[0]&255)|((s[1]&255)<<8);
        int bits=0;
        for(int i=0;i<DS4_BITS.length;i++)if((keys&(1<<i))!=0)bits|=1<<DS4_BITS[i];
        if((s[7]&255)>30)bits|=1<<6; // digital L2
        if((s[8]&255)>30)bits|=1<<7; // digital R2
        int hat=s[2]&0x0f;
        int packed=(bits<<4)|hat;
        return new byte[]{
            s[3], s[4], s[5], s[6],
            (byte)packed, (byte)(packed>>8), (byte)(packed>>16),
            s[7], s[8]
        };
    }
}
