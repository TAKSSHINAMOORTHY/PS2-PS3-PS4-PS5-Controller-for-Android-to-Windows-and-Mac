package dev.tak.pulsepad;

import android.content.res.AssetManager;
import android.graphics.*;
import java.io.*;

final class Skin {
    final Bitmap[] up=new Bitmap[13],pressed=new Bitmap[13];
    final Bitmap body,base,stick,arrow,arrowDown,well;
    final Paint paint=new Paint(Paint.FILTER_BITMAP_FLAG|Paint.ANTI_ALIAS_FLAG);
    final RectF rect=new RectF();
    final AssetManager assets;
    Skin(AssetManager assets){
        this.assets=assets;
        body=read("body");base=read("base");stick=read("stick");
        arrow=read("arrow");arrowDown=read("arrowp");well=read("well");
        for(int i=0;i<13;i++){up[i]=read("key"+i);pressed[i]=read("key"+i+"p");}
    }
    Bitmap read(String key){
        try(InputStream stream=assets.open(key+".png")){
            Bitmap result=BitmapFactory.decodeStream(stream);
            if(result==null)throw new IllegalStateException(key);
            return result;
        }catch(IOException e){throw new IllegalStateException(key,e);}
    }
    void draw(Canvas c,Bitmap img,float x,float y){
        float w=img.getWidth()/4f,h=img.getHeight()/4f;
        rect.set(x-w,y-h,x+w,y+h);
        c.drawBitmap(img,null,rect,paint);
    }
    void background(Canvas c,float width,float height,boolean edit){
        c.save();c.translate(500,240);
        c.scale(Math.max(1,width/1280),Math.max(1,height/560));
        draw(c,body,0,0);
        c.restore();
        if(edit){
            paint.setColor(0x503799cf);
            for(int x=0;x<=1000;x+=20)for(int y=0;y<=480;y+=20)c.drawCircle(x,y,1.4f,paint);
            paint.setColor(Color.WHITE);
        }
    }
    void control(Canvas c,int i,boolean down,boolean floating,boolean selected,byte[] s){
        if(i<13){
            draw(c,down?pressed[i]:up[i],0,0);
            if(i==11||i==12){
                float y=down?16:11;
                paint.setColor(0xff090d14);
                c.drawRoundRect(-30,y-2,30,y+2,2,2,paint);
                paint.setColor(0xff55eeff);
                c.drawRoundRect(-30,y-2,-30+60*(s[i-4]&255)/255f,y+2,2,2,paint);
            }
        }else if(i==15){
            draw(c,well,0,0);
            c.save();
            for(int j=0;j<8;j+=2){
                int d=Math.abs(s[2]-j);
                draw(c,s[2]<8 && Math.min(d,8-d)<=1?arrowDown:arrow,0,0);
                c.rotate(90);
            }
            c.restore();
        }else{
            int n=3+2*(i-13);
            if(floating&&!down)paint.setAlpha(135);
            draw(c,base,0,0);
            draw(c,stick,((s[n]&255)-128)*.257f,((s[n+1]&255)-128)*.257f);
            paint.setAlpha(255);
        }
        if(selected){
            paint.setColor(0xff18cfff);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(4);
            if(i<4||i>=13)c.drawCircle(0,0,i<4?39:87,paint);
            else c.drawRoundRect(-53,-32,53,32,19,19,paint);
            paint.setStyle(Paint.Style.FILL);
        }
        paint.setColor(Color.WHITE);
    }
}
