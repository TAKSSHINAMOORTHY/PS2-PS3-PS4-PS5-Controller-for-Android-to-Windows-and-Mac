package dev.tak.pulsepad;

import java.net.*;
import java.util.Locale;

final class LinkChoice {
    static final int WIFI=0,HOTSPOT=1,USB=2;
    static int rank(String name,int mode){
        String n=name.toLowerCase(Locale.ROOT);
        boolean ap=n.startsWith("ap")||n.startsWith("swlan")||n.contains("softap")||n.startsWith("wlan1");
        boolean wifi=n.startsWith("wlan")||n.startsWith("wifi");
        boolean usb=n.startsWith("usb")||n.startsWith("rndis")||n.startsWith("ncm");
        if(mode==USB)return usb?0:3;
        if(mode==HOTSPOT)return ap?0:wifi?1:usb?3:2;
        return wifi&&!ap?0:ap?1:usb?3:2;
    }
    static InetAddress parse(String value){
        String[] fields=value.trim().split("\\.",-1);
        if(fields.length!=4)return null;
        byte[] bytes=new byte[4];
        for(int i=0;i<4;i++){
            if(!fields[i].matches("[0-9]{1,3}"))return null;
            int v=Integer.parseInt(fields[i]);
            if(v>255)return null;
            bytes[i]=(byte)v;
        }
        try{
            InetAddress a=InetAddress.getByAddress(bytes);
            return a.isSiteLocalAddress()?a:null;
        }catch(UnknownHostException ignored){return null;}
    }
}
