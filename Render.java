package dev.tak.pulsepad;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;
import javax.imageio.ImageIO;
import static java.lang.Math.*;

// Offline orthographic relief renderer. Heights and their derivatives describe the molded surfaces.
public class Render {
    static final int S=2;
    static final String[] labels={"×","○","□","△","L1","R1","SELECT","START","L3","R3","HOME","L2","R2"};
    static final Color[] ink={new Color(0x80c6ff),new Color(0xff7586),new Color(0xff9bd2),new Color(0x57efcf)};
    static BufferedImage image(int w,int h){return new BufferedImage(w*S,h*S,BufferedImage.TYPE_INT_ARGB);}
    static Graphics2D graphics(BufferedImage b){
        Graphics2D g=b.createGraphics();
        g.scale(S,S);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING,RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        return g;
    }
    static void save(BufferedImage b,String name)throws Exception{
        ImageIO.write(b,"png",new File("build/art/"+name+".png"));
    }
    static int clamp(double v){return (int)max(0,min(255,v));}
    static int rgb(double v){return 0xff000000|clamp(v*.92)<<16|clamp(v)<<8|clamp(v*1.12+3);}
    static double sq(double x){return x*x;}
    static double dist(double x,double y,double w,double h,double r){
        double a=abs(x)-w+r,b=abs(y)-h+r;
        return hypot(max(a,0),max(b,0))+min(max(a,b),0)-r;
    }
    static double relief(double x,double y,double w,double h,double r,boolean stick){
        double d=dist(x,y,w,h,r);
        double bevel=stick?5:4;
        double z=sqrt(max(0,sq(bevel)-sq(max(0,bevel+d))));
        if(stick){
            double radius=hypot(x,y);
            return z-4*exp(-sq(radius/26))-.95*exp(-sq((radius-35)/1.25))
                +.38*sin(88*atan2(y,x))*exp(-sq((radius-40)/3));
        }
        return z+2.4*(1-sq(x/w)-sq(y/h));
    }
    static void cap(BufferedImage b,int cx,int cy,int w,int h,int r,boolean stick,boolean down){
        Random random=new Random(89);
        for(int j=-h*S;j<h*S;j++)for(int i=-w*S;i<w*S;i++){
            double x=(i+.5)/S,y=(j+.5)/S,d=dist(x,y,w,h,r);
            if(d>0)continue;
            double nx=(relief(x-.25,y,w,h,r,stick)-relief(x+.25,y,w,h,r,stick))*2;
            double ny=(relief(x,y-.25,w,h,r,stick)-relief(x,y+.25,w,h,r,stick))*2;
            double n=sqrt(1+nx*nx+ny*ny);
            double light=max(0,(.7-.35*nx-.62*ny)/n);
            double spec=pow(max(0,(.91-.18*nx-.373*ny)/n),stick?22:48);
            double rim=pow(max(0,(.54+.18*nx+.82*ny)/n),26);
            double grain=(random.nextDouble()-.5)*(stick?19:5);
            double v=10+light*42+spec*(stick?32:106)+rim*48+grain-y/h*8;
            if(!stick)v+=13*exp(-sq((y/h+.67+.13*sq(x/w))/.22));
            if(d>-.9)v+=18;
            if(down)v*=.74;
            b.setRGB(cx*S+i,cy*S+j,rgb(v));
        }
    }
    static void shape(Graphics2D g,int x,int y,int w,int h,int r,Color c){
        g.setColor(c);g.fillRoundRect(x-w,y-h,w*2,h*2,r*2,r*2);
    }
    static void shadow(Graphics2D g,int x,int y,int w,int h,int r){
        for(int j=9;j>=0;j--)shape(g,x,y,w+j,h+j,r+j,new Color(0,3,10,7+(9-j)*3));
    }
    static void text(Graphics2D g,String s,int x,int y,int size,Color color){
        g.setFont(new Font("SansSerif",Font.BOLD,size));
        FontMetrics fm=g.getFontMetrics();g.setColor(color);
        g.drawString(s,x-fm.stringWidth(s)/2,y+(fm.getAscent()-fm.getDescent())/2);
    }
    static BufferedImage button(int i,boolean down){
        boolean face=i<4;
        BufferedImage b=image(128,96);Graphics2D g=graphics(b);
        int w=face?34:48,h=face?34:25,r=face?34:16,cy=down?49:44;
        shadow(g,64,53,w,h,r);
        shape(g,64,50,w+3,h+3,r+3,new Color(0x666f7c));
        shape(g,64,49,w+3,h+3,r+3,down?new Color(0x43dfff):new Color(0x080b11));
        shape(g,64,51,w,h,r,new Color(0x151821));
        cap(b,64,cy,w,h,r,false,down);
        if(face){
            g.translate(64,cy);g.setColor(ink[i]);
            g.setStroke(new BasicStroke(3.5f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            if(i==0){g.drawLine(-11,-11,11,11);g.drawLine(11,-11,-11,11);}
            if(i==1)g.drawOval(-15,-15,30,30);
            if(i==2)g.drawRect(-13,-13,26,26);
            if(i==3)g.drawPolygon(new int[]{0,16,-16},new int[]{-16,12,12},3);
        }else text(g,labels[i],64,cy-(i>=11?3:0),i==6||i==7?12:i==10?14:18,down?Color.CYAN:Color.WHITE);
        g.dispose();return b;
    }
    static BufferedImage stick(boolean top){
        BufferedImage b=image(192,192);Graphics2D g=graphics(b);
        if(top){
            shadow(g,96,105,48,48,48);
            shape(g,96,100,49,49,49,new Color(0x090b11));
            cap(b,96,94,48,48,48,true,false);
        }else{
            shadow(g,96,102,81,81,81);
            g.setPaint(new GradientPaint(66,12,new Color(0x8b97a7),132,180,new Color(0x272e3c)));
            g.fillOval(13,13,166,166);
            g.setPaint(new RadialGradientPaint(96,96,81,new float[]{0,.55f,.84f,.91f,.945f,.96f,1},
                new Color[]{new Color(0x424957),new Color(0x282d38),new Color(0x10131b),Color.BLACK,new Color(0x19212b),new Color(0x485668),new Color(0x121622)}));
            g.fillOval(15,15,162,162);
            g.translate(96,96);
            for(int j=0;j<48;j++){
                g.setColor(j%12==0?new Color(0x60ecff):new Color(0x707b89));
                g.drawLine(0,-73,0,j%12==0?-66:-71);g.rotate(PI/24);
            }
        }
        g.dispose();return b;
    }
    static BufferedImage dpad(boolean down){
        BufferedImage b=image(192,192);Graphics2D g=graphics(b);g.translate(96,96);
        GeneralPath p=new GeneralPath();
        p.moveTo(-23,-67);p.quadTo(-23,-76,-14,-76);p.lineTo(14,-76);p.quadTo(23,-76,23,-67);
        p.lineTo(23,-32);p.lineTo(0,-9);p.lineTo(-23,-32);p.closePath();
        g.setStroke(new BasicStroke(5,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.setColor(new Color(0x080b10));g.draw(p);
        g.fill(p);if(!down)g.translate(0,-5);
        g.setPaint(new GradientPaint(-14,-77,new Color(0x596270),12,-16,new Color(0x171b24)));
        g.fill(p);g.setStroke(new BasicStroke(1.4f));g.setColor(new Color(0x87909d));g.draw(p);
        g.setColor(down?Color.CYAN:new Color(0xdde5f4));g.fillPolygon(new int[]{0,-9,9},new int[]{-63,-52,-52},3);
        g.dispose();return b;
    }
    static BufferedImage body(){
        BufferedImage b=image(1280,560);Graphics2D g=graphics(b);
        g.setPaint(new GradientPaint(0,0,new Color(0xf4f6fa),0,560,new Color(0x9da9bc)));g.fillRect(0,0,1280,560);
        Path2D.Double p=new Path2D.Double();
        p.moveTo(411,-10);p.curveTo(488,179,387,230,386,415);
        p.curveTo(390,513,483,560,526,580);p.lineTo(754,580);
        p.curveTo(797,560,890,513,894,415);p.curveTo(893,230,792,179,869,-10);p.closePath();
        for(int i=20;i>0;i--){
            g.setStroke(new BasicStroke(i*2));g.setColor(new Color(8,28,70,10));g.draw(p);
        }
        g.setStroke(new BasicStroke(12));g.setColor(new Color(0x121827));g.draw(p);
        g.setStroke(new BasicStroke(6));g.setColor(new Color(0x32cbff));g.draw(p);
        g.setPaint(new GradientPaint(0,0,new Color(0x272e3a),0,560,new Color(0x090d15)));g.fill(p);
        for(int i=-4;i<=4;i++)for(int j=0;j<3;j++){
            shape(g,640+i*10,231+j*9,2,2,2,new Color(0x04070c));
        }
        Random rand=new Random(22);
        for(int y=0;y<b.getHeight();y++)for(int x=0;x<b.getWidth();x++){
            int a=b.getRGB(x,y),v=rand.nextInt(5)-2;
            b.setRGB(x,y,0xff000000|clamp(((a>>16)&255)+v)<<16|clamp(((a>>8)&255)+v)<<8|clamp((a&255)+v));
        }
        g.dispose();return b;
    }
    static void place(Graphics2D g,BufferedImage img,int x,int y){
        int w=img.getWidth()/S,h=img.getHeight()/S;
        g.drawImage(img,x-w/2,y-h/2,w,h,null);
    }
    public static void main(String[] args)throws Exception{
        new File("build/art").mkdirs();
        BufferedImage back=body();save(back,"body");
        BufferedImage preview=image(1000,480);Graphics2D g=graphics(preview);
        place(g,back,500,240);
        Layout l=new Layout();
        for(int i=0;i<13;i++){
            BufferedImage b=button(i,false);save(b,"key"+i);save(button(i,true),"key"+i+"p");
            if(l.visible(i))place(g,b,(int)l.x[i],(int)l.y[i]);
        }
        BufferedImage base=stick(false),top=stick(true),arrow=dpad(false);
        save(base,"base");save(top,"stick");save(arrow,"arrow");save(dpad(true),"arrowp");
        for(int i=13;i<15;i++){place(g,base,(int)l.x[i],292);place(g,top,(int)l.x[i],292);}
        BufferedImage well=image(192,192);
        Graphics2D wg=graphics(well);
        wg.setPaint(new GradientPaint(0,10,new Color(0x7e889a),0,180,new Color(0xf5f8ff)));
        wg.fillOval(10,10,172,172);
        wg.setPaint(new GradientPaint(0,10,new Color(0x424952),0,180,new Color(0x202734)));
        wg.fillOval(13,13,166,166);
        wg.dispose();save(well,"well");place(g,well,135,258);
        g.translate(135,258);
        for(int j=0;j<4;j++){place(g,arrow,0,0);g.rotate(PI/2);}
        g.translate(-135,-258);
        for(int i:new int[]{92,908})shape(g,i,76,30,2,2,new Color(0x090d14));
        shape(g,500,51,117,41,23,new Color(0x090d14));
        text(g,"O M N I P A D",500,35,14,Color.WHITE);
        text(g,"CONNECT   +",500,65,17,new Color(0x67eaff));
        g.dispose();
        BufferedImage cover=new BufferedImage(2000,960,BufferedImage.TYPE_INT_RGB);
        Graphics2D out=cover.createGraphics();out.drawImage(preview,0,0,null);out.dispose();
        ImageIO.write(cover,"jpg",new File("controller.jpg"));
    }
}
