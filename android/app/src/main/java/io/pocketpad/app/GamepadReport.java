package io.pocketpad.app;

/** Standard Android/Linux generic-gamepad report; no private vendor identity. */
public final class GamepadReport {
    private GamepadReport(){}
    public static final int REPORT_ID=1;
    public static final byte[] DESCRIPTOR=new byte[]{
        0x05,0x01,0x09,0x05,(byte)0xa1,0x01,(byte)0x85,0x01,
        // Sixteen buttons, with the standard Linux generic-gamepad usage order.
        0x05,0x09,0x19,0x01,0x29,0x10,0x15,0x00,0x25,0x01,0x75,0x01,(byte)0x95,0x10,(byte)0x81,0x02,
        // Hat: eight directions and an out-of-range neutral value of eight.
        0x05,0x01,0x09,0x39,0x15,0x00,0x25,0x07,0x75,0x08,(byte)0x95,0x01,(byte)0x81,0x42,
        // Signed 16-bit X, Y, Z and Rz sticks.
        0x09,0x30,0x09,0x31,0x09,0x32,0x09,0x35,0x16,0x01,(byte)0x80,0x26,(byte)0xff,0x7f,
        0x75,0x10,(byte)0x95,0x04,(byte)0x81,0x02,
        // Brake and accelerator: Android's analog trigger compatibility axes.
        0x05,0x02,0x09,(byte)0xc5,0x09,(byte)0xc4,0x15,0x00,0x26,(byte)0xff,0x00,
        0x75,0x08,(byte)0x95,0x02,(byte)0x81,0x02,(byte)0xc0
    };
    public static byte[] encode(String[] buttons,double lx,double ly,double rx,double ry,double lt,double rt){
        int mask=0;boolean up=false,down=false,left=false,right=false;
        for(String key:buttons){
            if(key==null)continue;
            switch(key){
                case "A":mask|=1;break;case "B":mask|=2;break;
                case "X":mask|=1<<3;break;case "Y":mask|=1<<4;break;
                case "LB":mask|=1<<6;break;case "RB":mask|=1<<7;break;
                case "BACK":mask|=1<<10;break;case "START":mask|=1<<11;break;
                case "GUIDE":mask|=1<<12;break;case "L3":mask|=1<<13;break;case "R3":mask|=1<<14;break;
                case "UP":up=true;break;case "DOWN":down=true;break;case "LEFT":left=true;break;case "RIGHT":right=true;break;
            }
        }
        if(clean(lt)>0.5)mask|=1<<8;if(clean(rt)>0.5)mask|=1<<9;
        int x=(right?1:0)-(left?1:0),y=(down?1:0)-(up?1:0),hat=8;
        if(x==0&&y<0)hat=0;else if(x>0&&y<0)hat=1;else if(x>0&&y==0)hat=2;else if(x>0&&y>0)hat=3;
        else if(x==0&&y>0)hat=4;else if(x<0&&y>0)hat=5;else if(x<0&&y==0)hat=6;else if(x<0&&y<0)hat=7;
        byte[] out=new byte[13];out[0]=(byte)mask;out[1]=(byte)(mask>>8);out[2]=(byte)hat;
        double[] axes={lx,ly,rx,ry};for(int i=0;i<4;i++){int value=(int)Math.round(clean(axes[i])*32767);out[3+i*2]=(byte)value;out[4+i*2]=(byte)(value>>8);}
        out[11]=(byte)Math.round(Math.max(0,clean(lt))*255);out[12]=(byte)Math.round(Math.max(0,clean(rt))*255);return out;
    }
    private static double clean(double n){return Double.isNaN(n)||Double.isInfinite(n)?0:Math.max(-1,Math.min(1,n));}
    public static byte[] neutral(){return encode(new String[0],0,0,0,0,0,0);}
}
