package dev.tak.pulsepad;

import android.util.SparseIntArray;
import android.app.*;
import android.bluetooth.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import java.util.*;
import java.net.*;

public class Pad extends Activity {
    SurfacePad pad;
    BluetoothAdapter adapter;
    Session session;
    Dsu net;
    byte[] state=new Report().bytes();
    String status="CONNECT";
    boolean resumed, permissionGranted;

    public void onCreate(Bundle b){
        super.onCreate(b);
        pad=new SurfacePad();
        setContentView(pad);
        BluetoothManager manager=getSystemService(BluetoothManager.class);
        if(manager!=null)adapter=manager.getAdapter();
    }
    protected void onResume(){
        super.onResume();
        resumed=true;
        if(permissionGranted){permissionGranted=false;bluetooth();}
    }
    protected void onPause(){
        resumed=false;
        stop("CONNECT");
        super.onPause();
    }
    public void onWindowFocusChanged(boolean focus){
        super.onWindowFocusChanged(focus);
        if(focus)getWindow().getDecorView().setSystemUiVisibility(5894);
        else if(session!=null || net!=null)stop("CONNECT");
    }
    void label(String value){status=value;pad.invalidate();}
    void update(Report r){
        byte[] data=r.bytes();
        if(Arrays.equals(data,state))return;
        state=data;
        if(net!=null)net.input=data;
        pad.invalidate();
        Session s=session;
        if(s==null || !s.online)return;
        try{
            if(s.hid.sendReport(s.target,1,data))return;
        }catch(RuntimeException ignored){}
        stop("SEND FAILED");
    }
    void stop(String message){
        Session s=session;
        session=null;
        if(net!=null){net.running=false;net=null;}
        pad.setKeepScreenOn(false);
        pad.reset();
        label(message);
        if(s==null)return;
        pad.removeCallbacks(s.timeout);
        if(s.hid==null)return;
        if(s.online){
            try{s.hid.sendReport(s.target,1,new Report().bytes());}catch(RuntimeException ignored){}
        }
        try{s.hid.disconnect(s.target);}catch(RuntimeException ignored){}
        try{s.hid.unregisterApp();}catch(RuntimeException ignored){}
        adapter.closeProfileProxy(BluetoothProfile.HID_DEVICE,s.hid);
    }
    public void onRequestPermissionsResult(int code,String[] p,int[] result){
        if(result.length==0 || result[0]!=0){label("BT DENIED");return;}
        if(resumed)bluetooth();else permissionGranted=true;
    }
    void menu(){
        if(session!=null || net!=null){stop("CONNECT");return;}
        new AlertDialog.Builder(this).setTitle("Connect controller")
            .setItems(new String[]{"Bluetooth HID","Wi-Fi · DSU","USB tethering · DSU"},
                (dialog,i)->{if(i==0)bluetooth();else addresses(i==2);}).show();
    }
    void addresses(boolean usb){
        ArrayList<InetAddress> ips=new ArrayList<>();
        ArrayList<String> names=new ArrayList<>();
        try{
            Enumeration<NetworkInterface> all=NetworkInterface.getNetworkInterfaces();
            while(all!=null && all.hasMoreElements()){
                NetworkInterface nic=all.nextElement();
                for(InetAddress a:Collections.list(nic.getInetAddresses())){
                    if(a instanceof Inet4Address && a.isSiteLocalAddress()){
                        ips.add(a); names.add(nic.getName()+"   "+a.getHostAddress());
                    }
                }
            }
        }catch(SocketException e){label("NETWORK ERROR");return;}
        String help=usb?"Enable USB tethering and choose its interface":"Join private Wi-Fi and choose its interface";
        AlertDialog.Builder d=new AlertDialog.Builder(this).setTitle(help);
        if(ips.isEmpty())d.setMessage("No private IPv4 address found. Connect first and retry.");
        else d.setItems(names.toArray(new String[0]),(dialog,i)->{
            InetAddress addr=ips.get(i);
            new AlertDialog.Builder(this).setTitle(addr.getHostAddress()+":26760")
                .setMessage("Enter this address in the DSU client or receiver. Use a trusted network only. The first subscriber can read controller input. Tap the status to stop.")
                .setPositiveButton("Start",(v,w)->{
                    if(!resumed)return;
                    net=new Dsu(addr,(source,msg)->runOnUiThread(()->{
                        if(source!=net)return;
                        if(msg==null){stop("NETWORK ERROR");return;}
                        if(!source.online)pad.reset();
                        label(msg);
                    }));
                    pad.setKeepScreenOn(true);
                    net.start();
                }).setNegativeButton("Cancel",null).show();
        });
        d.setNegativeButton("Cancel",null).show();
    }
    void bluetooth(){
        if(adapter==null){label("NO BLUETOOTH");return;}
        if(Build.VERSION.SDK_INT>=31 && checkSelfPermission("android.permission.BLUETOOTH_CONNECT")!=0){
            requestPermissions(new String[]{"android.permission.BLUETOOTH_CONNECT"},1);return;
        }
        try{
            if(!adapter.isEnabled()){label("ENABLE BT");return;}
            ArrayList<BluetoothDevice> list=new ArrayList<>(adapter.getBondedDevices());
            if(list.isEmpty()){
                new AlertDialog.Builder(this).setTitle("Pair a computer first")
                    .setMessage("Pair your Mac or PC in Bluetooth settings, then return and tap Connect.")
                    .setPositiveButton("OK",null).show();
                return;
            }
            String[] names=new String[list.size()];
            for(int i=0;i<names.length;i++)names[i]=list.get(i).getName()+"  "+list.get(i).getAddress();
            new AlertDialog.Builder(this).setTitle("Choose your Mac or PC")
                .setItems(names,(d,i)->new AlertDialog.Builder(this)
                    .setTitle("Connect to "+list.get(i).getName()+"?")
                    .setMessage("Bluetooth keyboards and mice paired to this phone may pause during controller mode. Tap the status or leave PulsePad to disconnect.")
                    .setNegativeButton("Cancel",null)
                    .setPositiveButton("Connect",(dialog,which)->{
                        if(resumed && session==null){
                            session=new Session(list.get(i));
                            session.start();
                        }
                    }).show()).show();
        }catch(SecurityException e){label("BT DENIED");}
    }
    final class Session extends BluetoothHidDevice.Callback implements BluetoothProfile.ServiceListener {
        final BluetoothDevice target;
        BluetoothHidDevice hid;
        boolean online;
        final Runnable timeout=()->{if(session==this && !online)stop("TRY AGAIN");};
        Session(BluetoothDevice device){target=device;}
        void start(){
            label("CONNECTING");
            pad.postDelayed(timeout,15000);
            try{
                if(adapter.getProfileProxy(Pad.this,this,BluetoothProfile.HID_DEVICE))return;
            }catch(RuntimeException ignored){}
            stop("NO HID");
        }
        public void onServiceDisconnected(int profile){
            if(session==this)stop("BT OFF");
        }
        public void onServiceConnected(int profile,BluetoothProfile proxy){
            if(session!=this){adapter.closeProfileProxy(profile,proxy);return;}
            hid=(BluetoothHidDevice)proxy;
            BluetoothHidDeviceAppSdpSettings info=new BluetoothHidDeviceAppSdpSettings(
                "PulsePad","Wireless gamepad","PulsePad",BluetoothHidDevice.SUBCLASS2_GAMEPAD,Report.descriptor());
            try{
                if(hid.registerApp(info,null,null,getMainExecutor(),this))return;
            }catch(RuntimeException ignored){}
            stop("HID FAILED");
        }
        public void onAppStatusChanged(BluetoothDevice device,boolean registered){
            if(session!=this)return;
            if(!registered){stop("HID OFF");return;}
            try{
                if(hid.getConnectionState(target)==BluetoothProfile.STATE_CONNECTED){
                    onConnectionStateChanged(target,BluetoothProfile.STATE_CONNECTED);
                    return;
                }
                if(hid.connect(target))return;
            }catch(RuntimeException ignored){}
            stop("BT FAILED");
        }
        public void onConnectionStateChanged(BluetoothDevice d,int value){
            if(session!=this)return;
            if(!target.equals(d)){
                if(value==BluetoothProfile.STATE_CONNECTED)stop("WRONG HOST");
                return;
            }
            if(value==BluetoothProfile.STATE_DISCONNECTED){stop("CONNECT");return;}
            if(value!=BluetoothProfile.STATE_CONNECTED)return;
            try{
                if(!hid.sendReport(d,1,new Report().bytes())){stop("SEND FAILED");return;}
                online=true;
                pad.setKeepScreenOn(true);
                pad.removeCallbacks(timeout);
                label("BT ONLINE");
            }catch(RuntimeException e){stop("BT FAILED");}
        }
        public void onGetReport(BluetoothDevice d,byte type,byte id,int size){
            if(session!=this || !target.equals(d))return;
            try{
                if(type==1 && id==1)hid.replyReport(d,type,id,state);
                else hid.reportError(d,(byte)2);
            }catch(RuntimeException e){stop("BT FAILED");}
        }
    }
    class SurfacePad extends View {
        Paint brush=new Paint(3);
        String[] titles={"×","○","□","△","L1","R1","SHARE","OPTIONS","L3","R3","HOME","L2","R2","L","R",""};
        int[] x={865,945,785,865,215,785,380,620,318,682,500,92,908,318,682,135};
        int[] y={338,258,258,178,65,65,130,130,435,435,375,65,65,292,292,258};
        int[] colors={0xff80baff,0xffff818a,0xffff99d2,0xff61e6c4};
        SparseIntArray owners=new SparseIntArray();
        float scale,ox,oy;
        SurfacePad(){super(Pad.this);brush.setTextAlign(Paint.Align.CENTER);brush.setFakeBoldText(true);}
        void title(Canvas c,String t,float a,float b,float size,int color){
            brush.setTextSize(size);brush.setColor(color);
            c.drawText(t,a,b-(brush.ascent()+brush.descent())/2,brush);
        }
        protected void onDraw(Canvas c){
            c.drawColor(0xff090f19);
            scale=Math.min(getWidth()/1000f,getHeight()/480f);
            ox=(getWidth()-1000*scale)/2;oy=(getHeight()-480*scale)/2;
            c.translate(ox,oy);c.scale(scale,scale);
            title(c,"P U L S E P A D",500,38,17,0xffeef4ff);
            title(c,status+"  ▾",500,76,18,0xff65ebd2);
            byte[] s=state;
            for(int i=0;i<x.length;i++){
                int a=x[i],b=y[i];
                boolean down=owners.indexOfValue(i)>=0;
                brush.setColor(down?0xff356472:0xff1d2a3e);
                if(i<4||i>=13)c.drawCircle(a,b,i<4?37:83,brush);
                else c.drawRoundRect(a-51,b-29,a+51,b+29,19,19,brush);
                if(i==15){
                    for(int j=0;j<8;j+=2){
                        c.save();c.rotate(j*45,a,b);
                        title(c,"▲",a,b-51,26,s[2]==j?0xff64ffda:0xffdae4fb);c.restore();
                    }
                }else{
                    if(i==13||i==14){
                        int k=3+2*(i-13);
                        a+=((s[k]&255)-128)*.32f;b+=((s[k+1]&255)-128)*.32f;
                        brush.setColor(0xff394e69);c.drawCircle(a,b,43,brush);
                    }
                    if(i==11||i==12){
                        brush.setColor(0xff65ebd2);c.drawRect(a-43,b+20,a-43+86*(s[i-4]&255)/255f,b+23,brush);
                    }
                    title(c,titles[i],a,b,i<4?42:i==6||i==7?15:21,i<4?colors[i]:0xffe2edff);
                }
            }
        }
        void reset(){owners.clear();update(new Report());invalidate();}
        public boolean onTouchEvent(MotionEvent e){
            int action=e.getActionMasked(),idx=e.getActionIndex();
            if(action==3||action==1){reset();return true;}
            if(action==6)owners.delete(e.getPointerId(idx));
            if(action==0||action==5){
                float a=(e.getX(idx)-ox)/scale,b=(e.getY(idx)-oy)/scale;
                if(action==0 && Math.abs(a-500)<130 && b<98){menu();return true;}
                if((session==null || !session.online) && (net==null || !net.online))return true;
                for(int i=0;i<x.length;i++){
                    float dx=a-x[i],dy=b-y[i];
                    if((i<4||i>=13?Math.hypot(dx,dy)<(i<4?50:92):Math.abs(dx)<55&&Math.abs(dy)<38)
                        && owners.indexOfValue(i)<0){
                        owners.put(e.getPointerId(idx),i);
                        performHapticFeedback(1);break;
                    }
                }
            }
            Report r=new Report();
            for(int j=0;j<owners.size();j++){
                int p=e.findPointerIndex(owners.keyAt(j)),i=owners.valueAt(j);
                if(p<0)continue;
                float dx=(e.getX(p)-ox)/scale-x[i],dy=(e.getY(p)-oy)/scale-y[i];
                if(i<11)r.keys|=1<<i;
                else if(i<13)r.axes[i-7]=(int)Math.max(0,Math.min(255,255-2*Math.max(0,dy-26)));
                else if(i<15)r.stick(2*(i-13),dx/72,dy/72);
                else if(Math.hypot(dx,dy)>14)r.hat=((int)Math.round(Math.atan2(dx,-dy)*4/Math.PI)+8)%8;
            }
            update(r);invalidate();return true;
        }
    }
}
