package dev.tak.pulsepad;
public class LayoutTest {
    public static void main(String[] args){
        Layout l=new Layout();
        assert l.valid();
        // SELECT (6) and START (7) must be visible by default.
        assert l.visible(6) && l.visible(7);
        assert l.route(l.x[6],l.y[6])==6 && l.route(l.x[7],l.y[7])==7;
        l.start=l.select=false;
        for(int i=6;i<=7;i++)assert l.route(l.x[i],l.y[i])==-1;
        l.start=l.select=true;
        for(int i=0;i<16;i++){
            assert l.route(l.x[i],l.y[i])==i;
            Report press=new Report();
            l.apply(press,i,0,0);
            if(i<11)assert press.keys==(1<<i);
            else if(i<13)assert press.axes[i-7]==255;
            else for(int dir=0;dir<8;dir++){
                double angle=dir*Math.PI/4;
                float dx=(float)(72*Math.sin(angle)),dy=(float)(-72*Math.cos(angle));
                l.apply(press,i,dx,dy);
                if(i==15)assert press.hat==dir;
                else{
                    int n=2*(i-13);
                    assert Math.abs(press.axes[n]-128-dx*127/72)<1;
                    assert Math.abs(press.axes[n+1]-128-dy*127/72)<1;
                    l.apply(press,i,0,0);
                    assert press.axes[n]==128 && press.axes[n+1]==128;
                }
            }
        }
        Report combo=new Report();
        for(int i:new int[]{0,4,12,13,14})l.apply(combo,i,72,0);
        assert combo.keys==17 && combo.axes[5]==255 && combo.axes[0]==255 && combo.axes[2]==255;
        assert l.route(5,270)==-1;
        l.zones[0]=true;
        assert l.route(-50,270)==13 && l.route(970,400)==-1;
        l.zones[1]=true;
        assert l.route(1070,420)==14;
        for(int i=0;i<16;i++)assert l.route(l.x[i],l.y[i])==i;
        l.selected=3;
        l.move(-10,5);
        assert l.x[0]==855 && l.x[1]==935 && l.y[0]==343 && l.x[2]==785;
        assert l.valid();
        l.size[0]=2;
        assert !l.valid();
        l=new Layout();
        assert l.hit(918,338,false)==-1;
        l.gain[0]=2;
        assert l.hit(918,338,false)==0;
        Report r=new Report();
        l.apply(r,13,36,0);
        int slow=r.axes[0];
        l.gain[13]=2;
        l.apply(r,13,36,0);
        assert r.axes[0]>slow;
        l.apply(r,11,0,70);
        assert r.axes[4]==167;
        l.apply(r,15,50,-50);
        assert r.hat==1;
        System.out.println("Layout tests passed");
    }
}
