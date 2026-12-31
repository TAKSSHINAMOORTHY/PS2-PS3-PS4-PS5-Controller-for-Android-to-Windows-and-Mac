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

public class Pad extends Activity {
    SurfacePad pad;
    BluetoothAdapter adapter;
    Session session;
    boolean ds4, guideRequested, guide, sending;
    int bindingIndex;
    boolean sequence, complete;
    void pulse(){
        if(!guide || session==null || !session.online)return;
        sending=true;
        update(Report.binding(bindingIndex));
        if(guide)pad.postDelayed(releaseBinding,sequence?260:400);
    }
    final Runnable advance=()->{if(sequence)pulse();};
    void cancelSequence(){
        pad.removeCallbacks(advance);
        pad.removeCallbacks(releaseBinding);
        sequence=complete=sending=false;
        pad.reset();
    }
    final Runnable releaseBinding=()->{
        if(!guide || !sending)return;
        sending=false;
        update(new Report());
        if(!guide)return;
        if(bindingIndex<Report.BINDINGS.length-1){
            bindingIndex++;
            if(sequence)pad.postDelayed(advance,180);
        }else if(sequence){
            complete=true;
            sequence=false;
            bindingIndex=0;
        }
        pad.invalidate();
    };
    void closeGuide(){
        guide=guideRequested=false;
        cancelSequence();
    }
    byte[] state=new Report().bytes();
    String status="CONNECT";
    boolean resumed, permissionGranted;

    public void onCreate(Bundle b){
        super.onCreate(b);
        ds4=getPreferences(0).getBoolean("ds4",false);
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
        else if(session!=null)stop("CONNECT");
    }
    void label(String value){status=value;pad.invalidate();}
    void update(Report r){
        byte[] data=r.bytes();
        if(Arrays.equals(data,state))return;
        state=data;
        pad.invalidate();
        Session s=session;
        if(s==null || !s.online)return;
        try{
            if(s.hid.sendReport(s.target,1,Report.wire(data,ds4)))return;
        }catch(RuntimeException ignored){}
        stop("SEND FAILED");
    }
    void stop(String message){
        Session s=session;
        session=null;
        closeGuide();
        pad.setKeepScreenOn(false);
        label(message);
        if(s==null)return;
        pad.removeCallbacks(s.timeout);
        if(s.hid==null)return;
        if(s.online){
            try{s.hid.sendReport(s.target,1,Report.wire(new Report().bytes(),ds4));}catch(RuntimeException ignored){}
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
        pad.reset();
        if(session!=null){stop("CONNECT");return;}
        Dialog card=new Dialog(this,android.R.style.Theme_Material_Dialog_NoActionBar);
        float dp=getResources().getDisplayMetrics().density;
        LinearLayout column=new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        int gap=(int)(16*dp);
        column.setPadding(gap,gap,gap,gap);
        String[] options={"Bluetooth HID","Floating sticks","Layout & sensitivity","Offline test","Auto Mapping","Standard mapping"};
        String[] info={ds4?"DualShock 4 layout":"Generic gamepad","Left and right zones","Move, resize and tune","Try your controls","DualShock 4 layout","Restore generic HID"};
        TextView heading=new TextView(this);
        android.graphics.drawable.Drawable logo=getPackageManager().getApplicationIcon(getApplicationInfo());
        logo.setBounds(0,0,(int)(32*dp),(int)(32*dp));
        heading.setCompoundDrawables(logo,null,null,null);
        heading.setCompoundDrawablePadding(gap/2);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.setText("OMNIPAD    /    CONTROL CENTRE");
        heading.setTextSize(14);heading.setTextColor(0xff75e4ff);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        heading.setPadding(gap/2,0,0,gap/2);
        column.addView(heading);
        for(int row=0;row<3;row++){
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
                    guideRequested=i==4;
                    if(i==0)bluetooth();
                    else if(i==1)pad.zoneMenu();
                    else if(i==2)pad.edit();
                    else if(i>=4){
                        ds4=i==4;
                        getPreferences(0).edit().putBoolean("ds4",ds4).apply();
                        bluetooth();
                    }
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
            new AlertDialog.Builder(this).setTitle(ds4?"Auto Mapping · DualShock 4 layout":"Choose your Mac or PC")
                .setItems(names,(d,i)->new AlertDialog.Builder(this)
                    .setTitle("Connect to "+list.get(i).getName()+"?")
                    .setMessage("Bluetooth keyboards and mice paired to this phone may pause during controller mode. Tap the status or leave OmniPad to disconnect.")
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
                ds4?"DUALSHOCK 4 Wireless Controller (OmniPad)":"OmniPad","Wireless gamepad","OmniPad",BluetoothHidDevice.SUBCLASS2_GAMEPAD,Report.descriptor(ds4));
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
                if(!hid.sendReport(d,1,Report.wire(new Report().bytes(),ds4))){stop("SEND FAILED");return;}
                online=true;
                pad.setKeepScreenOn(true);
                pad.removeCallbacks(timeout);
                bindingIndex=0;
                guide=ds4 && guideRequested;
                label(ds4?"DS4 ONLINE":"BT ONLINE");
            }catch(RuntimeException e){stop("BT FAILED");}
        }
        public void onGetReport(BluetoothDevice d,byte type,byte id,int size){
            if(session!=this || !target.equals(d))return;
            try{
                if(type==1 && id==1)hid.replyReport(d,type,id,Report.wire(state,ds4));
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
            if(guide){
                brush.setColor(0xff172232);
                c.drawRoundRect(60,30,940,450,27,27,brush);
                title(c,"DUALSHOCK 4   /   BINDING GUIDE",500,73,19,0xff74ebff);
                title(c,sequence?"Sending controller inputs…":complete?"25 inputs sent. Check the receiver.":"Send All tests inputs. Bind individual fields with Send.",500,122,23,Color.WHITE);
                title(c,Report.BINDINGS[bindingIndex],500,190,42,Color.WHITE);
                title(c,(bindingIndex+1)+" / "+Report.BINDINGS.length+"    ·    Send advances to the next field",500,237,18,0xffb8cadd);
                String[] labels={"Previous",sending?"Sending…":"Send","Next"};
                for(int i=0;i<3;i++){
                    if(sequence)break;
                    float x=105+i*270;
                    brush.setColor(i==1?0xff65e2ff:0xff32455d);
                    c.drawRoundRect(x,275,x+250,348,17,17,brush);
                    title(c,labels[i],x+125,311,23,i==1?0xff112335:Color.WHITE);
                }
                brush.setColor(sequence?0xffad3245:0xff65e2ff);
                c.drawRoundRect(365,365,635,435,18,18,brush);
                title(c,sequence?"Stop":"Send All",500,400,23,sequence?Color.WHITE:0xff112335);
                title(c,"Disconnect",225,400,21,0xfff7bdbe);
                title(c,"Finish & play",775,400,21,0xff74ebff);
                return;
            }
            byte[] s=state;
            skin.background(c,getWidth()/scale,getHeight()/scale,editing);
            for(int k=0;k<16;k++){
                int i=k==0?13:k==1?14:k==15?15:k-2;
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
            if(guide){
                if(action!=MotionEvent.ACTION_DOWN)return true;
                if(b>=365 && b<=435){
                    if(Math.abs(a-225)<130)stop("CONNECT");
                    else if(Math.abs(a-775)<130)closeGuide();
                    else if(Math.abs(a-500)<=135 && (sequence || !sending)){
                        boolean start=!sequence;
                        cancelSequence();
                        bindingIndex=0;
                        if(start && guide){sequence=true;pulse();}
                        invalidate();
                    }
                }else if(!sequence && !sending && b>=275 && b<=348 && a>=105 && a<=895 && (a-105)%270<=250){
                    complete=false;
                    int key=(int)((a-105)/270);
                    if(key==1 && session!=null && session.online){
                        pulse();
                    }else if(key!=1)bindingIndex=Math.floorMod(bindingIndex+key-1,Report.BINDINGS.length);
                    invalidate();
                }
                return true;
            }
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
                // Idle touches give local feedback. Never queue held inputs during pairing.
                if(session!=null && !session.online)return true;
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
