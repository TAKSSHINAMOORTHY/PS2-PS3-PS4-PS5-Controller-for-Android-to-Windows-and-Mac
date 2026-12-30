package dev.tak.pulsepad;

import java.util.Arrays;

class Layout {
    final float[] x={865,945,785,865,215,785,380,620,318,682,500,92,908,375,625,135};
    final float[] y={338,258,258,178,65,65,130,130,435,435,375,65,65,292,292,258};
    final float[] size=new float[16], gain=new float[16];
    final boolean[] zones=new boolean[2];
    int selected;
    boolean start=true,select=true;
    boolean visible(int i){return i==6?select:i==7?start:true;}
    Layout(){ Arrays.fill(size,1); Arrays.fill(gain,1); }
    boolean chosen(int i){return (selected&(1<<i))!=0;}
    boolean stick(int i){return i==13||i==14;}
    float width(int i){return size[i]*(i<4?37:i>=13?83:51);}
    float height(int i){return i<4||i>=13?width(i):29*size[i];}

    // A visible button always wins over an expanded hit area or a floating stick.
    int hit(float a,float b,boolean edit){
        for(int pass=0;pass<(edit?1:2);pass++){
            int best=-1;
            double nearest=Double.MAX_VALUE;
            for(int i=0;i<16;i++){
                if(!visible(i))continue;
                if(!edit && stick(i) && zones[i-13])continue;
                float dx=Math.abs(x[i]-a),dy=Math.abs(y[i]-b);
                float extra=pass==0||i>=11?0:20*(gain[i]-.5f);
                double d=i<4||i>=13?Math.hypot(dx,dy)/(width(i)+extra)
                    :Math.max(dx/(width(i)+extra),dy/(height(i)+extra));
                if(d<=1 && d<nearest){nearest=d;best=i;}
            }
            if(best>=0)return best;
        }
        return -1;
    }
    int route(float a,float b){
        int i=hit(a,b,false);
        if(i>=0)return i;
        int side=a<500?0:1;
        return zones[side]?13+side:-1;
    }
    boolean valid(){
        for(int i=0;i<16;i++){
            if(!visible(i))continue;
            float w=width(i),h=height(i);
            if(x[i]<w || x[i]+w>1000 || y[i]<h || y[i]+h>480)return false;
            if(Math.abs(x[i]-500)<125+w && y[i]-h<96)return false;
            for(int j=0;j<i;j++){
                if(!visible(j))continue;
                float dx=Math.abs(x[i]-x[j]),dy=Math.abs(y[i]-y[j]);
                boolean circle=i<4||i>=13, other=j<4||j>=13;
                if(circle && other){
                    if(Math.hypot(dx,dy)<w+width(j))return false;
                }else if(circle||other){
                    int rect=circle?j:i;
                    if(Math.hypot(Math.max(0,dx-width(rect)),Math.max(0,dy-height(rect)))<
                       (circle?w:width(j)))return false;
                }else if(dx<w+width(j)&&dy<h+height(j))return false;
            }
        }
        return true;
    }
    void move(float dx,float dy){
        for(int i=0;i<16;i++)if(chosen(i)){
            dx=Math.max(width(i)-x[i],Math.min(dx,1000-width(i)-x[i]));
            dy=Math.max(height(i)-y[i],Math.min(dy,480-height(i)-y[i]));
        }
        for(int i=0;i<16;i++)if(chosen(i)){x[i]+=dx;y[i]+=dy;}
    }
    void apply(Report r,int i,float dx,float dy){
        dx/=size[i];dy/=size[i];
        if(i<11)r.keys|=1<<i;
        else if(i<13)r.axes[i-7]=(int)Math.max(0,255-2*gain[i]*Math.max(0,dy-26));
        else if(i<15)r.stick(2*(i-13),dx*gain[i]/72,dy*gain[i]/72);
        else if(Math.hypot(dx,dy)*gain[i]>14)
            r.hat=((int)Math.round(Math.atan2(dx,-dy)*4/Math.PI)+8)%8;
    }
}
