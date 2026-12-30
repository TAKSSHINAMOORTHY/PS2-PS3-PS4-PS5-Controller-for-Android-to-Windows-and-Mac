package dev.tak.pulsepad;

public class BindingsTest {
    public static void main(String[] args){
        assert Bindings.ALL.length==16;
        Layout layout=new Layout();
        assert layout.visible(6) && layout.visible(7);
        int seenStd=0, seenPs=0;
        for(int i=0;i<16;i++){
            Bindings.Entry e=Bindings.ALL[i];
            assert e.layoutIndex==i;
            Report r=new Report();
            if(i<11){
                layout.apply(r,i,0,0);
                assert e.bit==i && r.keys==(1<<i);
                assert (seenStd&(1<<e.bit))==0 && (seenPs&(1<<e.psBit))==0;
                seenStd|=1<<e.bit;
                seenPs|=1<<e.psBit;
                byte[] hid=BluetoothLayout.GAMEPAD.encode(r.bytes());
                int hidKeys=(hid[0]&255)|((hid[1]&255)<<8);
                assert hidKeys==(1<<i);
                byte[] ps=BluetoothLayout.PS.encode(r.bytes());
                int psKeys=((ps[4]&255)>>4)|((ps[5]&255)<<4)|((ps[6]&255)<<12);
                assert psKeys==(1<<e.psBit);
            }else if(i==11 || i==12){
                layout.apply(r,i,0,0);
                byte[] hid=BluetoothLayout.GAMEPAD.encode(r.bytes());
                assert (hid[i==11?5:8]&255)==255 && (hid[i==11?8:5]&255)==0;
                byte[] ps=BluetoothLayout.PS.encode(r.bytes());
                assert (ps[i==11?7:8]&255)==255 && (ps[i==11?8:7]&255)==0;
                int psKeys=((ps[4]&255)>>4)|((ps[5]&255)<<4)|((ps[6]&255)<<12);
                assert psKeys==(1<<e.psBit);
            }else if(i==13 || i==14){
                layout.apply(r,i,72,0);
                byte[] hid=BluetoothLayout.GAMEPAD.encode(r.bytes());
                assert (hid[i==13?3:6]&255)==255 && (hid[i==13?6:3]&255)==128;
                byte[] ps=BluetoothLayout.PS.encode(r.bytes());
                assert (ps[i==13?0:2]&255)==255 && (ps[i==13?2:0]&255)==128;
            }else{
                layout.apply(r,i,0,-50);
                assert BluetoothLayout.GAMEPAD.encode(r.bytes())[2]==0;
                assert (BluetoothLayout.PS.encode(r.bytes())[4]&15)==0;
            }
        }
        assert seenStd==0x07ff && seenPs==0x1f3f;
        assert Bindings.ALL[6].label.equals("SELECT") && Bindings.ALL[6].sdl.equals("back");
        assert Bindings.ALL[7].label.equals("START") && Bindings.ALL[7].sdl.equals("start");
        String guid="050000004c050000cc09000000010000";
        String std=Bindings.sdlMapping(guid,"Mac OS X",false);
        assert std!=null && std.startsWith(guid+",OmniPad,");
        assert std.contains("back:b6,") && std.contains("start:b7,") && std.contains("guide:b10,");
        assert std.contains("leftx:a0,lefty:a1,rightx:a3,righty:a4,lefttrigger:a2,righttrigger:a5,");
        assert std.contains("dpup:h0.1,dpright:h0.2,dpdown:h0.4,dpleft:h0.8,platform:Mac OS X,");
        String ps=Bindings.sdlMapping(guid,"Mac OS X",true);
        assert ps!=null && ps.startsWith(guid+",OmniPad PS,");
        assert ps.contains("x:b0,") && ps.contains("a:b1,") && ps.contains("b:b2,") && ps.contains("y:b3,");
        assert ps.contains("back:b8,") && ps.contains("start:b9,") && ps.contains("guide:b12,");
        assert ps.contains("leftx:a0,lefty:a1,rightx:a2,righty:a5,lefttrigger:a3,righttrigger:a4,");
        assert Bindings.sdlMapping("bad-guid","Mac OS X",false)==null;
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
        System.out.println("Bindings tests passed (all 16 controls verified across standard HID & PS layouts)");
    }
}
