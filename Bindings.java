package dev.tak.pulsepad;

import java.util.*;

// Canonical DualShock 4 / PlayStation binding table matching Report.java, BluetoothLayout.java, Layout.java, SDL & PCSX2.
final class Bindings {
    static final class Entry {
        final String label, hid, sdl, pcsx2;
        final int layoutIndex, bit;
        Entry(String label,int layoutIndex,int bit,String hid,String sdl,String pcsx2){
            this.label=label;this.layoutIndex=layoutIndex;this.bit=bit;
            this.hid=hid;this.sdl=sdl;this.pcsx2=pcsx2;
        }
    }

    // Single DualShock 4 Report ID 0x01 mapping (14 buttons b0..b13, Hat 0, X/Y/Z/Rz sticks, Rx/Ry analog triggers).
    static final Entry[] ALL={
        new Entry("Cross (×)",0,1,"Button 2 (b1)","a","Cross = SDL-0/FaceSouth"),
        new Entry("Circle (○)",1,2,"Button 3 (b2)","b","Circle = SDL-0/FaceEast"),
        new Entry("Square (□)",2,0,"Button 1 (b0)","x","Square = SDL-0/FaceWest"),
        new Entry("Triangle (△)",3,3,"Button 4 (b3)","y","Triangle = SDL-0/FaceNorth"),
        new Entry("L1",4,4,"Button 5 (b4)","leftshoulder","L1 = SDL-0/LeftShoulder"),
        new Entry("R1",5,5,"Button 6 (b5)","rightshoulder","R1 = SDL-0/RightShoulder"),
        new Entry("SELECT (Share)",6,8,"Button 9 (b8)","back","Select = SDL-0/Back"),
        new Entry("START (Options)",7,9,"Button 10 (b9)","start","Start = SDL-0/Start"),
        new Entry("L3",8,10,"Button 11 (b10)","leftstick","L3 = SDL-0/LeftStick"),
        new Entry("R3",9,11,"Button 12 (b11)","rightstick","R3 = SDL-0/RightStick"),
        new Entry("HOME (PS)",10,12,"Button 13 (b12)","guide","Analog = SDL-0/Guide"),
        new Entry("L2 (analog)",11,6,"b6 + Rx (a3)","lefttrigger","L2 = SDL-0/+LeftTrigger"),
        new Entry("R2 (analog)",12,7,"b7 + Ry (a4)","righttrigger","R2 = SDL-0/+RightTrigger"),
        new Entry("Left Stick",13,-1,"X/Y (a0/a1)","leftx/lefty","LUp/Down/Left/Right = SDL-0/-+LeftY/X"),
        new Entry("Right Stick",14,-1,"Z/Rz (a2/a5)","rightx/righty","RUp/Down/Left/Right = SDL-0/-+RightY/X"),
        new Entry("D-Pad",15,-1,"Hat 0 (h0)","dpup/right/down/left","Up/Right/Down/Left = SDL-0/DPad*")
    };

    // DualShock 4 axis order: X=a0(LX), Y=a1(LY), Z=a2(RX), Rx=a3(LT), Ry=a4(RT), Rz=a5(RY).
    static final int[] DS4_SDL_AXES={0,1,2,5,3,4};

    static final String[] PCSX2_PAD_LINES={
        "[Pad1]",
        "Type = DualShock2",
        "Up = SDL-0/DPadUp",
        "Right = SDL-0/DPadRight",
        "Down = SDL-0/DPadDown",
        "Left = SDL-0/DPadLeft",
        "Triangle = SDL-0/FaceNorth",
        "Circle = SDL-0/FaceEast",
        "Cross = SDL-0/FaceSouth",
        "Square = SDL-0/FaceWest",
        "Select = SDL-0/Back",
        "Start = SDL-0/Start",
        "L1 = SDL-0/LeftShoulder",
        "L2 = SDL-0/+LeftTrigger",
        "R1 = SDL-0/RightShoulder",
        "R2 = SDL-0/+RightTrigger",
        "L3 = SDL-0/LeftStick",
        "R3 = SDL-0/RightStick",
        "LUp = SDL-0/-LeftY",
        "LRight = SDL-0/+LeftX",
        "LDown = SDL-0/+LeftY",
        "LLeft = SDL-0/-LeftX",
        "RUp = SDL-0/-RightY",
        "RRight = SDL-0/+RightX",
        "RDown = SDL-0/+RightY",
        "RLeft = SDL-0/-RightX",
        "Analog = SDL-0/Guide"
    };

    static String sdlMapping(String guid,String platform){
        String g=guid==null?"":guid.trim().toLowerCase(Locale.ROOT);
        if(!g.matches("[0-9a-f]{32}"))return null;
        StringBuilder sb=new StringBuilder();
        sb.append(g).append(",OmniPad DS4,");
        for(int i=0;i<11;i++){
            sb.append(ALL[i].sdl).append(":b").append(ALL[i].bit).append(',');
        }
        String[] stickAxes={"leftx","lefty","rightx","righty","lefttrigger","righttrigger"};
        for(int i=0;i<6;i++){
            sb.append(stickAxes[i]).append(":a").append(DS4_SDL_AXES[i]).append(',');
        }
        sb.append("dpup:h0.1,dpright:h0.2,dpdown:h0.4,dpleft:h0.8,");
        if(platform!=null && !platform.trim().isEmpty()){
            sb.append("platform:").append(platform.trim()).append(',');
        }
        return sb.toString();
    }

    static String pcsx2PadBlock(){
        StringBuilder sb=new StringBuilder();
        for(int i=0;i<PCSX2_PAD_LINES.length;i++){
            if(i>0)sb.append('\n');
            sb.append(PCSX2_PAD_LINES[i]);
        }
        return sb.toString();
    }

    static String summary(){
        StringBuilder sb=new StringBuilder();
        sb.append("DualShock 4 / PlayStation layout (single mode, no keyboard)\n");
        sb.append("Report ID 1: 14 buttons (b0–b13) · Hat 0 · X(a0) Y(a1) Z/RX(a2) Rx/L2(a3) Ry/R2(a4) Rz/RY(a5)\n\n");
        for(Entry e:ALL){
            sb.append(e.label).append("  →  ").append(e.hid).append("  ·  ").append(e.sdl).append('\n');
        }
        sb.append("\nWhy PCSX2 Automatic Mapping needs your phone's GUID once:\n");
        sb.append("Android BluetoothHidDevice cannot set Sony's VID/PID (054C:09CC). Add your phone's 32-char SDL GUID with our DS4 line to game_controller_db.txt, and Automatic Mapping binds all DualShock 4 controls automatically.");
        return sb.toString();
    }
}
