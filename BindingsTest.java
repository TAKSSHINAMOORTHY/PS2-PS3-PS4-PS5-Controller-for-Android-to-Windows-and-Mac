package dev.tak.pulsepad;

public class BindingsTest {
    public static void main(String[] args){
        assert Bindings.ALL.length==16;
        Layout layout=new Layout();
        assert layout.visible(6) && layout.visible(7);
        int seenDs4=0;
        for(int i=0;i<16;i++){
            Bindings.Entry e=Bindings.ALL[i];
            assert e.layoutIndex==i;
            Report r=new Report();
            if(i<11){
                layout.apply(r,i,0,0);
                assert r.keys==(1<<i);
                assert (seenDs4&(1<<e.bit))==0;
                seenDs4|=1<<e.bit;
                byte[] ds4=BluetoothLayout.encode(r.bytes());
                int ds4Keys=((ds4[4]&255)>>4)|((ds4[5]&255)<<4)|((ds4[6]&255)<<12);
                assert ds4Keys==(1<<e.bit);
            }else if(i==11 || i==12){
                layout.apply(r,i,0,0);
                byte[] ds4=BluetoothLayout.encode(r.bytes());
                assert (ds4[i==11?7:8]&255)==255 && (ds4[i==11?8:7]&255)==0;
                int ds4Keys=((ds4[4]&255)>>4)|((ds4[5]&255)<<4)|((ds4[6]&255)<<12);
                assert ds4Keys==(1<<e.bit);
                seenDs4|=1<<e.bit;
            }else if(i==13 || i==14){
                layout.apply(r,i,72,0);
                byte[] ds4=BluetoothLayout.encode(r.bytes());
                assert (ds4[i==13?0:2]&255)==255 && (ds4[i==13?2:0]&255)==128;
            }else{
                layout.apply(r,i,0,-50);
                assert (BluetoothLayout.encode(r.bytes())[4]&15)==0;
            }
        }
        // All 13 active DualShock 4 buttons (b0..b12); b13 touchpad click stays 0.
        assert seenDs4==0x1fff;
        assert Bindings.ALL[6].label.startsWith("SELECT") && Bindings.ALL[6].sdl.equals("back") && Bindings.ALL[6].bit==8;
        assert Bindings.ALL[7].label.startsWith("START") && Bindings.ALL[7].sdl.equals("start") && Bindings.ALL[7].bit==9;
        assert Bindings.ALL[10].label.startsWith("HOME") && Bindings.ALL[10].sdl.equals("guide") && Bindings.ALL[10].bit==12;

        String guid="050000004c050000cc09000000010000";
        String ds4Map=Bindings.sdlMapping(guid,"Mac OS X");
        assert ds4Map!=null && ds4Map.startsWith(guid+",OmniPad DS4,");
        for(String token:new String[]{
            "x:b0,","a:b1,","b:b2,","y:b3,","leftshoulder:b4,","rightshoulder:b5,",
            "back:b8,","start:b9,","leftstick:b10,","rightstick:b11,","guide:b12,",
            "leftx:a0,","lefty:a1,","rightx:a2,","righty:a5,","lefttrigger:a3,","righttrigger:a4,",
            "dpup:h0.1,","dpright:h0.2,","dpdown:h0.4,","dpleft:h0.8,","platform:Mac OS X,"
        }){
            assert ds4Map.contains(token) : "Missing "+token+" in "+ds4Map;
        }
        assert Bindings.sdlMapping("bad-guid","Mac OS X")==null;

        String padBlock=Bindings.pcsx2PadBlock();
        assert !padBlock.contains("Keyboard/");
        for(String req:new String[]{
            "Cross = SDL-0/FaceSouth","Circle = SDL-0/FaceEast","Square = SDL-0/FaceWest","Triangle = SDL-0/FaceNorth",
            "Select = SDL-0/Back","Start = SDL-0/Start","L1 = SDL-0/LeftShoulder","L2 = SDL-0/+LeftTrigger",
            "R1 = SDL-0/RightShoulder","R2 = SDL-0/+RightTrigger","L3 = SDL-0/LeftStick","R3 = SDL-0/RightStick",
            "Up = SDL-0/DPadUp","Down = SDL-0/DPadDown","Left = SDL-0/DPadLeft","Right = SDL-0/DPadRight",
            "LUp = SDL-0/-LeftY","LDown = SDL-0/+LeftY","LLeft = SDL-0/-LeftX","LRight = SDL-0/+LeftX",
            "RUp = SDL-0/-RightY","RDown = SDL-0/+RightY","RLeft = SDL-0/-RightX","RRight = SDL-0/+RightX",
            "Analog = SDL-0/Guide"
        }){
            assert padBlock.contains(req) : "Missing PCSX2 binding: "+req;
        }
        System.out.println("DualShock 4 bindings tests passed (all 16 controls & 13 DS4 buttons verified)");
    }
}
