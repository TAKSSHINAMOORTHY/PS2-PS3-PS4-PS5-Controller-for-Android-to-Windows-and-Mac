package dev.tak.pulsepad;

public class LinkChoiceTest {
    public static void main(String[] args){
        assert LinkChoice.rank("wlan0",0)<LinkChoice.rank("ap0",0);
        assert LinkChoice.rank("ap0",1)<LinkChoice.rank("wlan0",1);
        assert LinkChoice.rank("swlan0",1)<LinkChoice.rank("rndis0",1);
        assert LinkChoice.rank("rndis0",2)<LinkChoice.rank("wlan0",2);
        for(String ip:new String[]{"192.168.43.1","10.42.0.1","172.31.7.9"})
            assert LinkChoice.parse(ip).getHostAddress().equals(ip);
        for(String ip:new String[]{"8.8.8.8","0.0.0.0","192.168.1.999","localhost","127.0.0.1","172.32.0.1","10.1.2."})
            assert LinkChoice.parse(ip)==null;
        System.out.println("Network selection tests passed");
    }
}
