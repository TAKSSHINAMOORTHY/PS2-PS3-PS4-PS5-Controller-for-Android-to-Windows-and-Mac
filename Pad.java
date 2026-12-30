package dev.tak.pulsepad;

import android.util.SparseIntArray;
import android.app.*;
import android.bluetooth.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.content.ClipData;
import android.content.ClipboardManager;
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
        else pad.reset();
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
            if(s.hid.sendReport(s.target,1,s.output.encode(data)))return;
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
            try{s.hid.sendReport(s.target,1,s.output.encode(new Report().bytes()));}catch(RuntimeException ignored){}
        }
        try{s.hid.disconnect(s.target);}catch(RuntimeException ignored){}
        try{s.hid.unregisterApp();}catch(RuntimeException ignored){}
        if(adapter!=null)adapter.closeProfileProxy(BluetoothProfile.HID_DEVICE,s.hid);
    }
    public void onRequestPermissionsResult(int code,String[] p,int[] result){
        if(result.length==0 || result[0]!=0){label("BT DENIED");return;}
        if(resumed)bluetooth();else permissionGranted=true;
    }
    void menu(){
        boolean connected=session!=null || net!=null;
        Dialog card=new Dialog(this,android.R.style.Theme_Material_Dialog_NoActionBar);
        float dp=getResources().getDisplayMetrics().density;
        LinearLayout column=new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        int gap=(int)(16*dp);
        column.setPadding(gap,gap,gap,gap);
        String[] options={"Bluetooth HID","Wi-Fi & hotspot","USB tethering","Floating sticks","Move buttons","Sensitivity","Create button","Controller bindings","SDL / PCSX2 map",connected?"Disconnect":"Offline test"};
        String[] info={"Pair directly","Local DSU network","Data cable + DSU","Left and right zones","Drag and resize","Choose a control","Toggle Start / Select","HID, SELECT & START","Copy real-pad mapping",connected?"End session":"Try your controls"};
        TextView heading=new TextView(this);
        android.graphics.drawable.Drawable logo=getPackageManager().getApplicationIcon(getApplicationInfo());
        logo.setBounds(0,0,(int)(32*dp),(int)(32*dp));
        heading.setCompoundDrawables(logo,null,null,null);
        heading.setCompoundDrawablePadding(gap/2);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        String version="";
        try{version=getPackageManager().getPackageInfo(getPackageName(),0).versionName;}
        catch(android.content.pm.PackageManager.NameNotFoundException ignored){}
        heading.setText("OMNIPAD    /    "+version);
        heading.setTextSize(14);heading.setTextColor(0xff75e4ff);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        heading.setPadding(gap/2,0,0,gap/2);
        column.addView(heading);
        for(int row=0;row<5;row++){
            LinearLayout band=new LinearLayout(this);
            column.addView(band);
            for(int col=0;col<2;col++){
                final int i=row*2+col;
                LinearLayout item=new LinearLayout(this);
                item.setOrientation(LinearLayout.VERTICAL);
                item.setPadding(gap,gap*3/4,gap,gap*3/4);
                LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(0,-2,1);
                params.setMargins(gap/4,gap/4,gap/4,gap/4);band.addView(item,params);
                android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable(
                    android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0xff303c4e,0xff202936});
                bg.setCornerRadius(15*dp);bg.setStroke(1,0xff465467);
                item.setBackground(new android.graphics.drawable.RippleDrawable(
                    android.content.res.ColorStateList.valueOf(0x604acfff),bg,null));
                for(int line=0;line<2;line++){
                    TextView t=new TextView(this);
                    t.setText(line==0?options[i]:info[i]);
                    t.setTextSize(line==0?16:12);
                    t.setTextColor(line==0?Color.WHITE:0xffbdcadd);
                    if(line==0)t.setTypeface(Typeface.DEFAULT_BOLD);
                    item.addView(t);
                }
                item.setFocusable(true);
                item.setOnClickListener(v->{
                    card.dismiss();
                    if(i<3 && connected)stop("CONNECT");
                    if(i==0)chooseMode();
                    else if(i==1)wifiMenu();
                    else if(i==2)addresses(LinkChoice.USB);
                    else if(i==3)pad.zoneMenu();
                    else if(i==4)pad.edit();
                    else if(i==5)pad.pickControl();
                    else if(i==6)pad.createButton();
                    else if(i==7)bindingsDialog();
                    else if(i==8)sdlMapDialog();
                    else if(connected)stop("CONNECT");
                    else {pad.preview=true;label("TEST · EXIT");}
                });
            }
        }
        ScrollView scroller=new ScrollView(this);
        scroller.addView(column);
        card.setContentView(scroller);card.setCanceledOnTouchOutside(true);
        android.graphics.drawable.GradientDrawable shell=new android.graphics.drawable.GradientDrawable();
        shell.setColor(0xff101620);shell.setCornerRadius(22*dp);
        card.getWindow().setBackgroundDrawable(shell);
        card.show();
        card.getWindow().setLayout(Math.min((int)(540*dp),(int)(pad.getWidth()*.92f)),WindowManager.LayoutParams.WRAP_CONTENT);
    }
    void copyText(String label,String value){
        ClipboardManager cb=getSystemService(ClipboardManager.class);
        if(cb!=null){
            cb.setPrimaryClip(ClipData.newPlainText(label,value));
            pad.tip("Copied "+label);
        }
    }
    void bindingsDialog(){
        new AlertDialog.Builder(this).setTitle("Controller bindings (real gamepad)")
            .setMessage(Bindings.summary())
            .setPositiveButton("Copy PCSX2 [Pad1]",(d,w)->copyText("PCSX2 [Pad1] bindings",Bindings.pcsx2PadBlock()))
            .setNeutralButton("SDL mapping",(d,w)->sdlMapDialog())
            .setNegativeButton("Close",null).show();
    }
    void sdlMapDialog(){
        float dp=getResources().getDisplayMetrics().density;
        LinearLayout box=new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int m=(int)(16*dp);
        box.setPadding(m,m/2,m,m/2);
        TextView note=new TextView(this);
        note.setText("Enter your phone's 32-char SDL joystick GUID to build a game_controller_db.txt line (real gamepad bindings, never keyboard).");
        box.addView(note);
        EditText field=new EditText(this);
        field.setSingleLine();
        field.setHint("32-hex SDL joystick GUID");
        box.addView(field);
        String[] layouts={"Standard HID","PlayStation layout"};
        RadioGroup layoutGroup=new RadioGroup(this);
        layoutGroup.setOrientation(LinearLayout.HORIZONTAL);
        for(int i=0;i<layouts.length;i++){
            RadioButton rb=new RadioButton(this);
            rb.setId(View.generateViewId());
            rb.setText(layouts[i]);
            layoutGroup.addView(rb);
            if(i==0)rb.setChecked(true);
        }
        box.addView(layoutGroup);
        String[] platforms={"Mac OS X","Windows","Linux"};
        RadioGroup group=new RadioGroup(this);
        group.setOrientation(LinearLayout.HORIZONTAL);
        for(int i=0;i<platforms.length;i++){
            RadioButton rb=new RadioButton(this);
            rb.setId(View.generateViewId());
            rb.setText(platforms[i]);
            group.addView(rb);
            if(i==0)rb.setChecked(true);
        }
        box.addView(group);
        ScrollView scroll=new ScrollView(this);
        scroll.addView(box);
        new AlertDialog.Builder(this).setTitle("SDL / PCSX2 game_controller_db line")
            .setView(scroll)
            .setPositiveButton("Copy line",(d,w)->{
                int pid=group.getCheckedRadioButtonId();
                String platform=platforms[0];
                for(int i=0;i<group.getChildCount();i++){
                    if(group.getChildAt(i).getId()==pid){platform=platforms[i];break;}
                }
                boolean psLayout=layoutGroup.getChildCount()>1 && layoutGroup.getCheckedRadioButtonId()==layoutGroup.getChildAt(1).getId();
                String line=Bindings.sdlMapping(field.getText().toString(),platform,psLayout);
                if(line==null){pad.tip("Enter a 32-character hex SDL GUID from your host.");return;}
                copyText("SDL mapping",line);
            })
            .setNeutralButton("PCSX2 [Pad1]",(d,w)->copyText("PCSX2 [Pad1] bindings",Bindings.pcsx2PadBlock()))
            .setNegativeButton("Cancel",null).show();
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
            .setMessage("Start here, then use this phone IP in the receiver or DSU client. Trust only private networks. The first subscriber can read your controls. Tap the status and choose Disconnect to stop.")
            .setPositiveButton("Start",(v,w)->{
                if(!resumed)return;
                net=new Dsu(addr,(source,msg)->runOnUiThread(()->{
                    if(source!=net)return;
                    if(msg==null){
                        stop("NETWORK ERROR");
                        pad.tip("Check the phone address and network, then retry.");
                        return;
                    }
                    pad.reset();
                    label(msg);
                }));
                pad.setKeepScreenOn(true);
                net.start();
            }).setNegativeButton("Cancel",null).show();
    }
    BluetoothLayout mode=BluetoothLayout.GAMEPAD;
    void chooseMode(){
        BluetoothLayout[] modes=BluetoothLayout.values();
        String[] names=new String[modes.length];
        for(int i=0;i<names.length;i++)names[i]=modes[i].title;
        new AlertDialog.Builder(this).setTitle("Bluetooth output")
            .setItems(names,(d,i)->{mode=modes[i];bluetooth();}).show();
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
                    .setMessage(mode==BluetoothLayout.KEYS?
                        "PCSX2 Keys sends keyboard presses to the focused app. Focus the game before touching controls. Both sticks use digital directions. Disconnect before switching apps. Bluetooth accessories may pause.":
                        mode.title+" uses generic HID. Automatic mapping depends on the host. Bluetooth accessories may pause. If the old layout persists, pair again.")
                    .setNegativeButton("Cancel",null)
                    .setPositiveButton("Connect",(dialog,which)->{
                        if(resumed && session==null){
                            session=new Session(list.get(i),mode);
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
        final BluetoothLayout output;
        Session(BluetoothDevice device,BluetoothLayout output){target=device;this.output=output;}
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
                "OmniPad",output.title,"OmniPad",
                output==BluetoothLayout.KEYS?BluetoothHidDevice.SUBCLASS1_KEYBOARD:BluetoothHidDevice.SUBCLASS2_GAMEPAD,
                output.descriptor());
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
                if(!hid.sendReport(d,1,output.encode(new Report().bytes()))){stop("SEND FAILED");return;}
                pad.reset();
                online=true;
                pad.setKeepScreenOn(true);
                pad.removeCallbacks(timeout);
                label(output==BluetoothLayout.KEYS?"KEYS ONLINE":output==BluetoothLayout.PS?"PS ONLINE":"BT ONLINE");
            }catch(RuntimeException e){stop("BT FAILED");}
        }
        public void onGetReport(BluetoothDevice d,byte type,byte id,int size){
            if(session!=this || !target.equals(d))return;
            try{
                if(type==1 && id==1)hid.replyReport(d,type,id,output.encode(state));
                else hid.reportError(d,(byte)2);
            }catch(RuntimeException e){stop("BT FAILED");}
        }
    }
    class SurfacePad extends View {
        Paint brush=new Paint(3);
        final Skin skin=new Skin(getAssets());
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
            boolean defaultsV10=prefs.getBoolean("defaults_v10",false);
            l.start=defaultsV10?prefs.getBoolean("start",true):true;
            l.select=defaultsV10?prefs.getBoolean("select",true):true;
            return l.valid()?l:new Layout();
        }
        void save(){
            SharedPreferences.Editor e=prefs.edit();
            for(int i=0;i<16;i++){
                e.putFloat("x"+i,layout.x[i]).putFloat("y"+i,layout.y[i])
                    .putFloat("size"+i,layout.size[i]).putFloat("gain"+i,layout.gain[i]);
            }
            for(int i=0;i<2;i++)e.putBoolean("zone"+i,layout.zones[i]);
            e.putBoolean("start",layout.start).putBoolean("select",layout.select)
                .putBoolean("defaults_v10",true).apply();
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
        void pickControl(){
            ArrayList<String> names=new ArrayList<>();
            ArrayList<Integer> ids=new ArrayList<>();
            String[] labels={"Cross / A","Circle / B","Square / X","Triangle / Y","L1","R1","Select","Start","L3","R3","Home","L2","R2","Left stick","Right stick","D-pad"};
            for(int i=0;i<labels.length;i++)if(layout.visible(i)){names.add(labels[i]);ids.add(i);}
            new AlertDialog.Builder(Pad.this).setTitle("Size & sensitivity")
                .setItems(names.toArray(new String[0]),(d,i)->{
                    layout.selected=1<<ids.get(i);
                    tune();
                }).show();
        }
        void createButton(){
            boolean[] enabled={layout.start,layout.select};
            new AlertDialog.Builder(Pad.this).setTitle("Create or remove buttons")
                .setMultiChoiceItems(new String[]{"Start","Select"},enabled,(d,i,on)->enabled[i]=on)
                .setPositiveButton("Edit layout",(d,w)->{
                    layout.start=enabled[0];layout.select=enabled[1];edit();
                }).setNegativeButton("Cancel",null).show();
        }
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
                .setPositiveButton("Apply",(d,w)->{if(!layout.valid()){
                        if(!editing)edit();
                        tip("Move controls apart before saving.");
                    }else if(!editing){save();layout.selected=0;}})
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
            skin.background(c,getWidth()/scale,getHeight()/scale,editing);
            for(int k=0;k<16;k++){
                int i=k==0?13:k==1?14:k==15?15:k-2;
                if(!layout.visible(i))continue;
                float a=layout.x[i],b=layout.y[i];
                boolean down=owners.indexOfValue(i)>=0;
                boolean floating=!editing && layout.stick(i) && layout.zones[i-13];
                if(floating && down){a=anchorX[i-13];b=anchorY[i-13];}
                c.save();
                c.translate(a,b);c.scale(layout.size[i],layout.size[i]);
                skin.control(c,i,down,floating,editing && layout.chosen(i),s);
                if(floating&&!down)title(c,i==13?"L · FLOAT":"R · FLOAT",0,0,13,0xff82efff);
                c.restore();
            }
            brush.setColor(0xff090d14);c.drawRoundRect(383,10,617,92,23,23,brush);
            title(c,editing?(group?"GROUP · "+Integer.bitCount(layout.selected):"EDIT LAYOUT"):"O M N I P A D",500,35,14,0xffffffff);
            boolean invalid=editing&&!layout.valid();
            String value=editing?(invalid?"OVERLAP":"EDIT MENU"):status;
            title(c,value+("CONNECT".equals(value)?"   +":"  ▾"),500,65,17,invalid?0xffff818a:0xff67eaff);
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
