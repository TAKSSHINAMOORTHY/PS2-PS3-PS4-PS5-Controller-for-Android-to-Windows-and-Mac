package dev.tak.pulsepad;
public class LayoutTest {
    public static void main(String[] args){
        Layout l=new Layout();
        assert l.valid();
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
