package dev.tak.pulsepad;
import java.nio.file.*;
public class DsuTest {
    public static void main(String[] args)throws Exception{
        Dsu d=new Dsu(null,null);
        byte[] req=Files.readAllBytes(Paths.get("build/request"));
        assert Dsu.request(req.clone())==Dsu.DATA;
        req[8]^=1;
        assert Dsu.request(req)==-1;
        Report r=new Report();
        for(int i=0;i<2048;i++){
            r.keys=i;
            r.hat=i%9;
            r.axes=new int[]{1,255,128,64,i%256,255-i%256};
            System.out.write(d.response(Dsu.DATA,r.bytes()));
        }
        System.out.flush();
    }
}
