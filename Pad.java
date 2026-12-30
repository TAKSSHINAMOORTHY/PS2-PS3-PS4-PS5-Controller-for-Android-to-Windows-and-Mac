package dev.tak.pulsepad;

import android.util.SparseIntArray;
import android.app.*;
import android.bluetooth.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.content.SharedPreferences;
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
        pad.preview=false;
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
            .setItems(new String[]{"Bluetooth HID","Wi-Fi · DSU","USB tethering · DSU","L / R touch zones","Layout & sensitivity","Test controls offline"},
                (dialog,i)->{if(i==0)bluetooth();
                    else if(i==1)wifiMenu();
                    else if(i==2)addresses(LinkChoice.USB);
                    else if(i==3)pad.zoneMenu();
                    else if(i==4)pad.edit();
                    else {pad.preview=true;label("TEST · EXIT");}}).show();
    }
    void wifiMenu(){
        new AlertDialog.Builder(this).setTitle("Wi-Fi connection")
            .setItems(new String[]{"Same Wi-Fi · both devices on one router",
                "Phone hotspot · computer joins this phone"},
                (d,i)->addresses(i)).setNegativeButton("Cancel",null).show();
    }
    void addresses(int mode){
        boolean hotspot=mode==LinkChoice.HOTSPOT;
        ArrayList<NetworkInterface> interfaces=new ArrayList<>();
        ArrayList<InetAddress> ips=new ArrayList<>();
        ArrayList<String> names=new ArrayList<>();
        try{
            Enumeration<NetworkInterface> all=NetworkInterface.getNetworkInterfaces();
            if(all!=null)interfaces.addAll(Collections.list(all));
            interfaces.sort(Comparator.comparingInt(n->LinkChoice.rank(n.getName(),mode)));
            for(NetworkInterface nic:interfaces){
                for(InetAddress a:Collections.list(nic.getInetAddresses())){
                    if(a instanceof Inet4Address && a.isSiteLocalAddress() && !ips.contains(a)){
                        ips.add(a);
                        names.add(a.getHostAddress()+"   ·   "+nic.getName());
                    }
                }
            }
        }catch(SocketException | SecurityException ignored){
            // Some Android builds hide tethering interfaces. Offer numeric entry below.
        }
        String help=hotspot?"Join this phone’s hotspot on the computer. Match its gateway below."
            :mode==LinkChoice.USB?"Enable USB tethering. Choose the phone’s USB address."
            :"Join the same Wi-Fi on both devices. Choose the phone’s Wi-Fi address.";
        names.add(hotspot?"Enter hotspot gateway manually":"Enter phone IPv4 manually");
        new AlertDialog.Builder(this).setTitle(help)
            .setItems(names.toArray(new String[0]),(d,i)->{
                if(i<ips.size())confirmNetwork(ips.get(i));
                else manualAddress(hotspot);
            }).setNegativeButton("Cancel",null).show();
    }
    void manualAddress(boolean hotspot){
        EditText field=new EditText(this);
        field.setSingleLine();
        field.setHint("IPv4 address without port");
        field.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
        new AlertDialog.Builder(this).setTitle(hotspot?"Hotspot gateway":"Phone address")
            .setMessage(hotspot?"Use the Wi-Fi Default Gateway from Windows ipconfig or the Mac Wi-Fi Router address.":"Use this phone’s private IPv4 address.")
            .setView(field).setPositiveButton("Continue",(d,w)->{
                InetAddress addr=LinkChoice.parse(field.getText().toString());
                if(addr==null){pad.tip("Enter a private IPv4 address.");return;}
                confirmNetwork(addr);
            }).setNegativeButton("Cancel",null).show();
    }
    void confirmNetwork(InetAddress addr){
        new AlertDialog.Builder(this).setTitle(addr.getHostAddress()+":26760")
            .setMessage("Start here, then use this phone IP in the receiver or DSU client. Trust only private networks. The first subscriber can read your controls. Tap the status to stop.")
            .setPositiveButton("Start",(v,w)->{
                if(!resumed)return;
                net=new Dsu(addr,(source,msg)->runOnUiThread(()->{
                    if(source!=net)return;
                    if(msg==null){
                        stop("NETWORK ERROR");
                        pad.tip("Check the phone address and network, then retry.");
                        return;
                    }
                    if(!source.online)pad.reset();
                    label(msg);
                }));
                pad.setKeepScreenOn(true);
                net.start();
            }).setNegativeButton("Cancel",null).show();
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
        int[] colors={0xff80baff,0xffff818a,0xffff99d2,0xff61e6c4};
        SparseIntArray owners=new SparseIntArray();
        SharedPreferences prefs=getSharedPreferences("controls",MODE_PRIVATE);
        Layout layout=load();
        float scale=1,ox,oy,lastX,lastY;
        float[] anchorX=new float[2],anchorY=new float[2];
        boolean editing,preview,group,drag;
        SurfacePad(){super(Pad.this);brush.setTextAlign(Paint.Align.CENTER);brush.setFakeBoldText(true);}
        Layout load(){
            Layout l=new Layout();
            for(int i=0;i<16;i++){
                l.x[i]=prefs.getFloat("x"+i,l.x[i]);
                l.y[i]=prefs.getFloat("y"+i,l.y[i]);
                l.size[i]=prefs.getFloat("size"+i,1);
                l.gain[i]=prefs.getFloat("gain"+i,1);
            }
            for(int i=0;i<2;i++)l.zones[i]=prefs.getBoolean("zone"+i,false);
            return l.valid()?l:new Layout();
        }
        void save(){
            SharedPreferences.Editor e=prefs.edit();
            for(int i=0;i<16;i++){
                e.putFloat("x"+i,layout.x[i]).putFloat("y"+i,layout.y[i])
                    .putFloat("size"+i,layout.size[i]).putFloat("gain"+i,layout.gain[i]);
            }
            for(int i=0;i<2;i++)e.putBoolean("zone"+i,layout.zones[i]);
            e.apply();
        }
        void zoneMenu(){
            boolean[] zones=layout.zones.clone();
            new AlertDialog.Builder(Pad.this).setTitle("Floating analog sticks")
                .setMultiChoiceItems(new String[]{"L · drag anywhere on left","R · drag anywhere on right"},
                    zones,(d,i,on)->zones[i]=on)
                .setPositiveButton("Save",(d,w)->{
                    System.arraycopy(zones,0,layout.zones,0,2);save();invalidate();
                }).setNegativeButton("Cancel",null).show();
        }
        void tip(String msg){Toast.makeText(Pad.this,msg,Toast.LENGTH_LONG).show();}
        void edit(){
            editing=true;group=false;layout.selected=0;invalidate();
            tip("Drag a control. Tap the top centre for size, sensitivity, groups and save.");
        }
        void editMenu(){
            int n=Integer.bitCount(layout.selected);
            new AlertDialog.Builder(Pad.this).setTitle(n+" selected")
                .setItems(new String[]{"Size & sensitivity",group?"Switch to single":"Select a group",
                    "Clear selection","Save layout","Discard changes","Restore default layout"},
                    (d,i)->{
                        switch(i){
                        case 0: if(n>0)tune();else tip("Select a control first");break;
                        case 1: group=!group;layout.selected=0;
                            tip(group?"Tap controls to select them, then drag any selected control.":"Drag one control at a time.");break;
                        case 2: layout.selected=0;break;
                        case 3:
                            if(!layout.valid()){tip("Separate overlapping controls and clear the top menu.");break;}
                            save();editing=false;layout.selected=0;break;
                        case 4: layout=load();editing=false;break;
                        case 5:
                            Layout fresh=new Layout();
                            System.arraycopy(layout.zones,0,fresh.zones,0,2);
                            layout=fresh;break;
                        }
                        invalidate();
                    }).show();
        }
        void tune(){
            LinearLayout box=new LinearLayout(Pad.this);
            box.setOrientation(LinearLayout.VERTICAL);
            int margin=(int)(18*getResources().getDisplayMetrics().density);
            box.setPadding(margin,margin/2,margin,margin/2);
            float[] oldSize=layout.size.clone(),oldGain=layout.gain.clone();
            float[] oldX=layout.x.clone(),oldY=layout.y.clone();
            int first=Integer.numberOfTrailingZeros(layout.selected);
            for(int row=0;row<2;row++){
                final boolean resize=row==0;
                final float[] values=resize?layout.size:layout.gain;
                TextView text=new TextView(Pad.this);
                SeekBar bar=new SeekBar(Pad.this);
                bar.setMax(resize?125:150);
                bar.setProgress(Math.round(values[first]*100)-50);
                String name=resize?"Size":first<11?"Touch area":first<13?"Trigger response":first<15?"Stick sensitivity":"D-pad sensitivity";
                if(!resize && Integer.bitCount(layout.selected)>1)name="Sensitivity";
                final String caption=name+"   ";
                text.setText(caption+(bar.getProgress()+50)+"%");
                bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
                    public void onProgressChanged(SeekBar b,int v,boolean user){
                        text.setText(caption+(v+50)+"%");
                        for(int i=0;i<16;i++)if(layout.chosen(i))values[i]=(v+50)/100f;
                        layout.move(0,0);invalidate();
                    }
                    public void onStartTrackingTouch(SeekBar b){}
                    public void onStopTrackingTouch(SeekBar b){}
                });
                box.addView(text);box.addView(bar);
            }
            ScrollView scroll=new ScrollView(Pad.this);scroll.addView(box);
            new AlertDialog.Builder(Pad.this).setTitle("Tune selected controls").setView(scroll)
                .setPositiveButton("Apply",(d,w)->{if(!layout.valid())tip("Move controls apart before saving.");})
                .setNegativeButton("Cancel",(d,w)->{
                    System.arraycopy(oldX,0,layout.x,0,16);
                    System.arraycopy(oldY,0,layout.y,0,16);
                    System.arraycopy(oldSize,0,layout.size,0,16);
                    System.arraycopy(oldGain,0,layout.gain,0,16);invalidate();
                }).setCancelable(false).show();
        }
        void title(Canvas c,String t,float a,float b,float size,int color){
            brush.setTextSize(size);brush.setColor(color);
            c.drawText(t,a,b-(brush.ascent()+brush.descent())/2,brush);
        }
        protected void onDraw(Canvas c){
            c.drawColor(0xff090f19);
            scale=Math.min(getWidth()/1000f,getHeight()/480f);
            if(scale<=0)return;
            ox=(getWidth()-1000*scale)/2;oy=(getHeight()-480*scale)/2;
            c.translate(ox,oy);c.scale(scale,scale);
            byte[] s=state;
            for(int side=0;side<2;side++)if(!editing && layout.zones[side]){
                brush.setColor(side==0?0x112adcc4:0x114185ff);
                c.drawRect(side==0?-ox/scale:500,-oy/scale,side==0?500:1000+ox/scale,480+oy/scale,brush);
            }
            for(int k=0;k<16;k++){
                int i=k==0?13:k==1?14:k==15?15:k-2;
                float a=layout.x[i],b=layout.y[i];
                boolean down=owners.indexOfValue(i)>=0;
                boolean floating=!editing && layout.stick(i) && layout.zones[i-13];
                if(floating && down){a=anchorX[i-13];b=anchorY[i-13];}
                c.save();
                c.translate(a,b);c.scale(layout.size[i],layout.size[i]);
                if(editing && layout.chosen(i)){
                    brush.setColor(0xff64ffda);
                    if(i<4||i>=13)c.drawCircle(0,0,i<4?41:87,brush);
                    else c.drawRoundRect(-55,-33,55,33,21,21,brush);
                }
                brush.setColor(down?0xff356472:floating?0x60324d66:0xff1d2a3e);
                if(i<4||i>=13)c.drawCircle(0,0,i<4?37:83,brush);
                else c.drawRoundRect(-51,-29,51,29,19,19,brush);
                if(i==15){
                    for(int j=0;j<8;j+=2){
                        c.save();c.rotate(j*45);
                        title(c,"▲",0,-51,26,s[2]<8 && Math.min(Math.abs(s[2]-j),8-Math.abs(s[2]-j))<=1?0xff64ffda:0xffdae4fb);
                        c.restore();
                    }
                }else{
                    if(layout.stick(i)){
                        int n=3+2*(i-13);
                        c.translate(((s[n]&255)-128)*.32f,((s[n+1]&255)-128)*.32f);
                        brush.setColor(floating&&!down?0x55394e69:0xff394e69);c.drawCircle(0,0,43,brush);
                    }
                    if(i==11||i==12){
                        brush.setColor(0xff65ebd2);c.drawRect(-43,20,-43+86*(s[i-4]&255)/255f,23,brush);
                    }
                    title(c,titles[i],0,0,i<4?42:i==6||i==7?15:21,i<4?colors[i]:0xffe2edff);
                    if(floating&&!down)title(c,"FLOAT",0,25,10,0xff65ebd2);
                }
                c.restore();
            }
            brush.setColor(0xff122033);c.drawRoundRect(376,6,624,94,24,24,brush);
            title(c,editing?(group?"GROUP · "+Integer.bitCount(layout.selected):"EDIT LAYOUT"):"P U L S E P A D",500,33,16,0xffeef4ff);
            boolean invalid=editing&&!layout.valid();
            title(c,(editing?(invalid?"OVERLAP":"EDIT MENU"):status)+"  ▾",500,67,18,invalid?0xffff818a:0xff65ebd2);
        }
        void reset(){owners.clear();update(new Report());invalidate();}
        public boolean onTouchEvent(MotionEvent e){
            int action=e.getActionMasked(),idx=e.getActionIndex();
            float a=(e.getX(idx)-ox)/scale,b=(e.getY(idx)-oy)/scale;
            if(action==0 && Math.abs(a-500)<125 && b>=0 && b<96){
                drag=false;
                if(editing)editMenu();
                else if(preview){preview=false;reset();label("CONNECT");}
                else menu();
                return true;
            }
            if(editing){
                if(action==0){
                    int i=layout.hit(a,b,true);
                    drag=i>=0;
                    if(drag){
                        if(group)layout.selected|=1<<i;
                        else layout.selected=1<<i;
                    }
                    lastX=a;lastY=b;
                }else if(action==2 && drag && e.getPointerCount()==1){
                    float[] px=layout.x.clone(),py=layout.y.clone();
                    layout.move(a-lastX,b-lastY);
                    for(int i=0;i<16;i++)if(layout.chosen(i)&&Math.abs(layout.x[i]-500)<125 && layout.y[i]<96){
                        System.arraycopy(px,0,layout.x,0,16);
                        System.arraycopy(py,0,layout.y,0,16);
                        break;
                    }
                    lastX=a;lastY=b;
                }else drag=false;
                invalidate();return true;
            }
            if(action==3||action==1){reset();return true;}
            if(action==6)owners.delete(e.getPointerId(idx));
            if(action==0||action==5){
                if(!preview && (session==null || !session.online) && (net==null || !net.online))return true;
                if(Math.abs(a-500)<125 && b>=0 && b<96)return true;
                int i=layout.route(a,b);
                if(i>=0 && owners.indexOfValue(i)<0){
                    owners.put(e.getPointerId(idx),i);
                    if(layout.stick(i)){
                        anchorX[i-13]=layout.zones[i-13]?a:layout.x[i];
                        anchorY[i-13]=layout.zones[i-13]?b:layout.y[i];
                    }
                    if(!layout.stick(i))performHapticFeedback(1);
                }
            }
            Report r=new Report();
            for(int j=0;j<owners.size();j++){
                int p=e.findPointerIndex(owners.keyAt(j)),i=owners.valueAt(j);
                if(p<0)continue;
                float x=layout.stick(i)?anchorX[i-13]:layout.x[i];
                float y=layout.stick(i)?anchorY[i-13]:layout.y[i];
                layout.apply(r,i,(e.getX(p)-ox)/scale-x,(e.getY(p)-oy)/scale-y);
            }
            update(r);invalidate();return true;
        }
    }
}
