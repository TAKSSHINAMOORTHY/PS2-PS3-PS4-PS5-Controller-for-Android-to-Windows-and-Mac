package dev.tak.pulsepad;

import java.util.*;

// Canonical real-controller binding table matching Report.java, BluetoothLayout.java, Layout.java, and SDL/PCSX2.
final class Bindings {
    static final class Entry {
        final String label, hid, psHid, sdl;
        final int layoutIndex, bit, psBit;
        Entry(String label,int layoutIndex,int bit,int psBit,String hid,String psHid,String sdl){
            this.label=label;this.layoutIndex=layoutIndex;this.bit=bit;this.psBit=psBit;
            this.hid=hid;this.psHid=psHid;this.sdl=sdl;
        }
    }

    static final Entry[] ALL={
        new Entry("Cross (×)",0,0,1,"b0","b1","a"),
        new Entry("Circle (○)",1,1,2,"b1","b2","b"),
        new Entry("Square (□)",2,2,0,"b2","b0","x"),
        new Entry("Triangle (△)",3,3,3,"b3","b3","y"),
        new Entry("L1",4,4,4,"b4","b4","leftshoulder"),
        new Entry("R1",5,5,5,"b5","b5","rightshoulder"),
        new Entry("SELECT",6,6,8,"b6","b8","back"),
        new Entry("START",7,7,9,"b7","b9","start"),
        new Entry("L3",8,8,10,"b8","b10","leftstick"),
        new Entry("R3",9,9,11,"b9","b11","rightstick"),
        new Entry("HOME",10,10,12,"b10","b12","guide"),
        new Entry("L2 (analog)",11,-1,6,"Z (a2)","b6 + Rx (a3)","lefttrigger"),
        new Entry("R2 (analog)",12,-1,7,"Rz (a5)","b7 + Ry (a4)","righttrigger"),
        new Entry("Left Stick",13,-1,-1,"X/Y (a0/a1)","X/Y (a0/a1)","leftx/lefty"),
        new Entry("Right Stick",14,-1,-1,"Rx/Ry (a3/a4)","Z/Rz (a2/a5)","rightx/righty"),
        new Entry("D-Pad",15,-1,-1,"Hat 0 (h0)","Hat 0 (h0)","dpup/right/down/left")
    };

    static final int[] GAMEPAD_SDL_AXES={0,1,3,4,2,5}; // LX LY RX RY LT RT matching Report.HID_AXIS_ORDER
    static final int[] PS_SDL_AXES={0,1,2,5,3,4};      // LX LY RX(Z) RY(Rz) LT(Rx) RT(Ry)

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
        return sdlMapping(guid,platform,false);
    }

    static String sdlMapping(String guid,String platform,boolean psLayout){
        String g=guid==null?"":guid.trim().toLowerCase(Locale.ROOT);
        if(!g.matches("[0-9a-f]{32}"))return null;
        StringBuilder sb=new StringBuilder();
        sb.append(g).append(psLayout?",OmniPad PS,":",OmniPad,");
        for(int i=0;i<11;i++){
            int btn=psLayout?ALL[i].psBit:ALL[i].bit;
            sb.append(ALL[i].sdl).append(":b").append(btn).append(',');
        }
        int[] axes=psLayout?PS_SDL_AXES:GAMEPAD_SDL_AXES;
        String[] stickAxes={"leftx","lefty","rightx","righty","lefttrigger","righttrigger"};
        for(int i=0;i<6;i++){
            sb.append(stickAxes[i]).append(":a").append(axes[i]).append(',');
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
        sb.append("Real gamepad bindings (never keyboard keys)\n");
        sb.append("Standard HID: 11 buttons · Hat 0 · X(a0) Y(a1) Z/L2(a2) Rx(a3) Ry(a4) Rz/R2(a5)\n");
        sb.append("PS layout: 13 buttons · Hat 0 · X(a0) Y(a1) Z/RX(a2) Rx/L2(a3) Ry/R2(a4) Rz/RY(a5)\n\n");
        for(Entry e:ALL){
            sb.append(e.label).append("  →  ").append(e.hid).append(" / PS ").append(e.psHid).append("  ·  ").append(e.sdl).append('\n');
        }
        sb.append("\nWhy PCSX2 may say \"No generic bindings were generated\":\n");
        sb.append("Android BluetoothHidDevice cannot set a Sony/Microsoft VID/PID, so SDL sees a generic joystick until you add your phone's 32-char GUID to PCSX2's game_controller_db.txt (or bind each control once manually).");
        return sb.toString();
    }
}
