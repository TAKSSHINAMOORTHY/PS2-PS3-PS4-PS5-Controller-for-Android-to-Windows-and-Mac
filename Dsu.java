package dev.tak.pulsepad;

import java.net.*;
import java.nio.*;
import java.util.*;
import java.util.zip.CRC32;

class Dsu extends Thread {
    static final int VERSION=0x100000, INFO=VERSION+1, DATA=VERSION+2;
    static final byte[] MAC={2,80,65,68,0,1};
    final InetAddress local;
    final int id=new Random().nextInt();
    volatile boolean running=true, online;
    volatile byte[] input=new Report().bytes();
    int sequence;
    interface Listener { void changed(Dsu source,String message); }
    final Listener listener;
    Dsu(InetAddress local,Listener listener){this.local=local;this.listener=listener;}

    static int crc(byte[] b){
        CRC32 c=new CRC32();
        c.update(b);
        return (int)c.getValue();
    }
    static int request(byte[] b){
        if(b.length<20)return -1;
        ByteBuffer p=ByteBuffer.wrap(b).order(ByteOrder.LITTLE_ENDIAN);
        if(p.getInt()!=0x43555344 || p.getShort()!=1001 || p.getShort()!=b.length-16)return -1;
        int checksum=p.getInt();
        p.putInt(8,0);
        if(crc(b)!=checksum)return -1;
        int type=p.getInt(16);
        if(type==VERSION)return type;
        if(type==INFO && b.length>=25){
            int n=p.getInt(20);
            if(n<1||n>4||24+n>b.length)return -1;
            for(int i=0;i<n;i++)if(b[24+i]==0)return INFO;
        }
        if(type==DATA && b.length==28 && (b[20]&252)==0){
            if((b[20]&1)!=0 && b[21]!=0)return -1;
            if((b[20]&2)!=0 && !Arrays.equals(MAC,Arrays.copyOfRange(b,22,28)))return -1;
            return DATA;
        }
        return -1;
    }
    byte[] response(int type,byte[] s){
        byte[] b=new byte[type==DATA?100:type==INFO?32:22];
        ByteBuffer p=ByteBuffer.wrap(b).order(ByteOrder.LITTLE_ENDIAN);
        p.putInt(0x53555344).putShort((short)1001).putShort((short)(b.length-16))
            .putInt(0).putInt(id).putInt(type);
        if(type==VERSION)p.putShort((short)1001);
        else{
            p.put(new byte[]{0,2,1,0}).put(MAC).put((byte)0);
            if(type==DATA){
                p.put((byte)1).putInt(++sequence);
                int k=(s[0]&255)|(s[1]<<8);
                int a=new int[]{16,48,32,96,64,192,128,144,0}[s[2]];
                int[] masks={32,64,16,128,4,8,1,8,2,4};
                int f=(s[7]!=0?1:0)|(s[8]!=0?2:0);
                for(int i=0;i<10;i++)if((k&(1<<i))!=0){
                    if(i<6)f|=masks[i];else a|=masks[i];
                }
                p.put((byte)a).put((byte)f).put((byte)((k>>10)&1)).put((byte)0);
                p.put(s[3]).put((byte)-s[4]).put(s[5]).put((byte)-s[6]);
                for(int i=0;i<10;i++)p.put((byte)(((i<4?a:f)&(128>>(i<4?i:i-4)))!=0?255:0));
                p.put(s[8]).put(s[7]);
            }
        }
        p.putInt(8,crc(b));
        return b;
    }
    void send(DatagramSocket socket,SocketAddress peer,int type,byte[] s)throws Exception{
        byte[] b=response(type,s);
        socket.send(new DatagramPacket(b,b.length,peer));
    }
    public void run(){
        try(DatagramSocket socket=new DatagramSocket(26760,local)){
            SocketAddress peer=null;
            long expiry=0,next=0;
            byte[] buf=new byte[128];
            listener.changed(this,local.getHostAddress());
            while(running){
                long now=System.nanoTime();
                if(peer!=null && now>=expiry){
                    peer=null; online=false; listener.changed(this,local.getHostAddress());
                }
                if(peer!=null && now>=next){
                    send(socket,peer,DATA,input);
                    next=now+8000000L;
                }
                socket.setSoTimeout(peer==null?80:Math.max(1,(int)((next-now)/1000000)));
                DatagramPacket packet=new DatagramPacket(buf,buf.length);
                try{socket.receive(packet);}catch(SocketTimeoutException e){continue;}
                if(!running || !packet.getAddress().isSiteLocalAddress())continue;
                int type=request(Arrays.copyOf(buf,packet.getLength()));
                if(type==DATA){
                    if(peer!=null && !peer.equals(packet.getSocketAddress()))continue;
                    peer=packet.getSocketAddress();
                    expiry=System.nanoTime()+5000000000L;
                    if(!online){online=true; listener.changed(this,"DSU ONLINE");}
                }else if(type==INFO || type==VERSION)send(socket,packet.getSocketAddress(),type,input);
            }
            if(peer!=null)send(socket,peer,DATA,new Report().bytes());
        }catch(Exception e){listener.changed(this,null);}
    }
}
