package packet;

import java.util.Random;
import static packet.Pixel.*;

/** Фоны строятся один раз. Движущиеся детали рисуются поверх них. */
class Art {
    final Pixel city = new Pixel();
    final Pixel room = new Pixel();
    final Pixel photo = new Pixel();
    static final int SCREEN_X=366, SCREEN_Y=126, SCREEN_W=128, SCREEN_H=72;

    Art() {
        skyline(city);
        apartment(room);
        station(photo);
    }

    private void skyline(Pixel p) {
        Random random = new Random(77);
        p.gradient(0,0,W,165,0x151637,0x724788);
        p.gradient(0,165,W,75,0x724788,0xff867d);
        for (int i=0;i<180;i++) {
            int x=random.nextInt(W), y=random.nextInt(148);
            p.rect(x,y,1,1,0xc0a1de);
            if (i%24==0) {
                p.line(x-2,y,x+2,y,WHITE);
                p.line(x,y-2,x,y+2,WHITE);
            }
        }
        for (int y=-63;y<=63;y++) {
            int radius=(int)Math.sqrt(63*63-y*y);
            if (y<4 || (y+4)%10>y/14)
                p.rect(412-radius,147+y,2*radius+1,1,y<0?0xffd69a:0xff9a86);
        }
        for (int i=0;i<53;i++) {
            int x=random.nextInt(W),y=85+random.nextInt(120);
            int length=random.nextInt(92)+15;
            p.tint(x,y,length,2,0xe29ccd,55);
            p.tint(x+length/3,y-2,length/2,2,0xf5aac7,50);
        }
        for (int layer=0;layer<3;layer++) {
            int shade=new int[]{0x563e77,0x302d59,0x191d3e}[layer];
            for (int x=-10;x<W;) {
                int w=12+random.nextInt(26);
                int y=215+layer*11-random.nextInt(45)-Math.min(54,Math.abs(x-412)/4);
                p.rect(x,y,w,242-y,shade);
                p.rect(x+3,y-4,w/2,4,shade);
                if (random.nextBoolean()) p.line(x+5,y-18,x+5,y,shade);
                for (int j=y+5;j<237;j+=6) for (int k=x+3;k<x+w-3;k+=5)
                    if (random.nextInt(4)==0) p.rect(k,j,2,2,random.nextBoolean()?0xd886a2:0x8879b7);
                x+=w+1;
            }
        }
        p.gradient(0,240,W,120,0x67477b,0x151b38);
        for (int i=0;i<1200;i++) {
            int y=240+random.nextInt(120),x=random.nextInt(W);
            int color=Math.abs(x-411)<random.nextInt(96)?0xff9a97:0xad86db;
            p.tint(x,y,2+random.nextInt(24),1,color,random.nextInt(110));
        }
        for (int side : new int[]{0,1}) {
            int base=side==0?0:515;
            for (int x=base;x<base+150;x+=30) {
                int y=256+random.nextInt(60);
                p.rect(x,y,35,H-y,INK);
                p.rect(x+9,y-9,15,9,INK);
                for (int j=y+6;j<H;j+=10) p.rect(x+6,j,14,3,0x342b55);
            }
        }
        for(int x : new int[]{119,556}) {
            int top=x==119?102:62;
            p.rect(x,top,5,H-top,INK);
            p.rect(x-17,top+9,39,4,INK);
            p.rect(x-10,top+24,25,3,INK);
            for (int k=-14;k<20;k+=10) p.rect(x+k,top+5,3,6,INK);
        }
        for(int i=0;i<3;i++) {
            for(int x=0;x<W;x++) {
                double t=(x-120)/437.0;
                int y=(int)(110-40*t+(46+i*10)*4*t*(1-t))+i*5;
                p.rect(x,y,1,2,INK);
            }
        }
    }

    private void apartment(Pixel p) {
        p.gradient(0,0,W,H,0x131429,0x302340);
        for(int x=2;x<W;x+=42) p.rect(x,0,1,301,0x221e38);
        p.rect(0,290,W,12,INK);
        p.gradient(0,302,W,58,0x241e38,0x0d1022);
        for(int y=304;y<H;y+=12) p.rect(0,y,W,1,0x100f20);
        for(int x=-80;x<700;x+=64) p.line(x,303,x+(x-320)/4,359,0x14142a);
        p.box(28,29,264,210,INK,0x423458);
        p.g.drawImage(city.image,38,38,282,228,124,0,567,345,null);
        p.tint(38,38,244,190,0x152250,68);
        p.rect(153,35,7,196,INK);
        p.rect(37,96,246,6,INK);
        p.rect(20,228,280,8,0x504269);
        p.rect(20,236,280,5,INK);
        for(int i=0;i<5;i++) {
            p.rect(23+i*7,24,7,175+i*6,i%2==0?0x171731:0x22203d);
            p.rect(287-i*6,24,6,188+i*5,i%2==0?0x171731:0x22203d);
        }
        p.rect(13,20,294,6,INK);
        p.rect(350,70,202,6,0x514265);
        p.rect(350,76,202,6,INK);
        for(int i=0;i<9;i++) {
            int h=19+(i*7)%17;
            p.rect(365+9*i,70-h,8,h,new int[]{0x96516b,0x49416b,0x326074}[i%3]);
            p.rect(366+9*i,74-h,6,2,0xc1908c);
        }
        plant(p,520,70);
        p.box(555,102,64,84,0x403453,INK);
        p.box(560,107,54,74,0x1e2544,0x765276);
        p.oval(570,119,33,33,0xea8790);
        for (int x=562;x<612;x++) {
            int h=Math.abs(x-578)/2+Math.abs(x-596)/3;
            p.rect(x,136+h,1,43-h,0x151a37);
        }
        p.text("NIGHT",571,166,0xbda6c9);
        for(int r=128;r>0;r-=3) {
            p.g.setColor(new java.awt.Color(40,163,220,4));
            p.g.fillOval(430-r,169-r*3/4,2*r,r*3/2);
        }
        p.rect(304,233,293,12,0x110f22);
        p.rect(314,241,16,76,INK);
        p.rect(550,241,39,76,INK);
        p.rect(314,245,4,68,0x363055);
        p.rect(303,226,294,7,0x644564);
        p.rect(303,226,294,2,0xae7183);
        p.rect(406,220,48,5,INK);
        p.rect(424,202,12,21,INK);
        p.box(358,117,144,93,0x0b1021,0x6184a0);
        p.rect(364,124,132,76,0x26415d);
        p.rect(488,204,5,2,MINT);
        p.box(382,221,94,6,0x324265,INK);
        for(int x=385;x<474;x+=5) p.rect(x,222,3,2,0x6799ab);
        p.box(525,155,50,71,0x11162c,0x584260);
        p.box(531,163,38,7,0x24314c,INK);
        p.rect(560,176,6,2,PINK);
        p.oval(537,185,26,26,0x233555);
        p.oval(541,189,18,18,INK);
        p.oval(547,195,6,6,0x625278);
        p.box(337,211,12,10,INK,0xb87e94);
        p.rect(324,207,16,19,0xd1939e);
        p.rect(325,209,14,3,0x362439);
        p.rect(325,212,3,13,0x935d79);
        plant(p,246,228);
        // Кресло
        p.rect(391,267,9,45,INK);
        p.rect(368,308,55,5,INK);
        p.box(368,258,64,12,0x22223b,INK);
        p.box(355,213,22,49,0x272846,INK);
        p.rect(373,215,3,42,0x546282);
        // Передний план
        p.rect(0,330,160,30,INK);
        p.rect(0,312,124,20,INK);
        p.rect(0,312,124,3,0x433858);
        p.rect(532,337,108,23,INK);
        plant(p,593,346);
    }

    private void plant(Pixel p,int x,int y) {
        for(int i=-3;i<=3;i++) {
            int top=y-48+Math.abs(i)*6;
            p.line(x,y-8,x+i*7,top,0x307072);
            p.oval(x+i*7-5,top-5,11,13,i%2==0?0x3c8784:0x255163);
        }
        p.rect(x-11,y-16,22,16,0x8c5269);
        p.rect(x-13,y-17,26,4,0xe18a84);
        p.rect(x+4,y-13,7,13,0x593957);
    }

    void seatedHero(Pixel p) {
        // Согнутые ноги и рукав поверх края стола.
        p.rect(376,249,51,13,INK);
        p.rect(414,256,13,43,0x101427);
        p.rect(415,295,21,6,INK);
        p.rect(417,299,18,2,0x706286);
        p.box(371,213,36,39,0x242b4c,INK);
        p.rect(398,224,31,9,0x38456b);
        p.rect(423,223,10,7,0xe4a08c);
        p.rect(373,202,31,20,INK);
        p.rect(378,198,22,6,0x394263);
        p.rect(375,204,27,14,0x202849);
        p.rect(402,203,3,15,0x64b5c5);
        p.rect(384,228,11,3,MINT);
        p.rect(388,224,3,11,MINT);
        p.box(359,236,42,26,0x191d36,INK);
        p.rect(362,238,36,3,0x414866);
    }

    void hero(Pixel p,int x,int feet,int step,boolean backView) {
        int y=feet-90;
        int stride=step*8;
        for(int side:new int[]{-1,1}) {
            int leg=x+side*(6+stride);
            p.rect(leg-6,y+58,12,feet-y-61,0x0d1022);
            p.rect(leg-6,feet-6,18,6,0x090b18);
            p.rect(leg-4,feet-3,16,2,0x706286);
        }
        p.rect(x-18,y+28,37,35,0x0c1022);
        p.rect(x-14,y+28,31,29,0x273050);
        p.rect(x-19,y+34,8,27,0x171a33);
        p.rect(x+14,y+34,5,23,0x42708c);
        p.rect(x-17,y+6,32,28,0x11142a);
        p.rect(x-11,y,22,6,0x181b36);
        p.rect(x-10,y+3,23,6,0x394263);
        p.rect(x+13,y+8,4,22,0x64b5c5);
        if(!backView) {
            p.rect(x+5,y+12,12,15,0xe4a08c);
            p.rect(x+12,y+16,3,4,INK);
            p.rect(x+6,y+10,12,4,0x281e35);
        } else {
            p.rect(x-15,y+9,29,19,0x1d2541);
            p.rect(x-11,y+34,22,4,0x141b33);
        }
        p.rect(x-5,y+43,10,2,MINT);
        p.rect(x-2,y+40,4,8,MINT);
    }

    // Кадр камеры занимает 300 x 156 пикселей, шесть частей по 100 x 78.
    private void station(Pixel p) {
        p.gradient(0,0,300,156,0x263953,0x709a9e);
        p.rect(0,85,300,71,0x476779);
        for(int i=-7;i<=7;i++) p.line(150,80,150+i*42,155,0x293f56);
        for(int y:new int[]{90,98,111,131,153}) p.line(0,y,299,y,0x293f56);
        for(int x:new int[]{6,74,217,275}) {
            p.rect(x,0,18,109,0x16283e);
            p.rect(x,0,5,109,0x689197);
            p.rect(x,70,18,8,0xd89473);
            p.rect(x-4,104,26,7,0x23384d);
        }
        p.rect(0,0,300,19,0x101c31);
        for(int x=0;x<300;x+=58) p.rect(x+9,12,44,5,0xe6eac5);
        p.box(104,26,99,19,INK,WHITE);
        p.center("СТАНЦИЯ 07",153,32,WHITE,1);
        p.rect(32,43,33,45,0x26344a);
        p.rect(36,47,25,24,0xba7579);
        p.rect(238,76,32,8,0x252a44);
        p.rect(242,84,3,11,INK);
        p.rect(263,84,3,11,INK);
        hero(p,163,140,1,true);
        p.text("REC",12,24,PINK);
        p.text("02:13:07",240,141,WHITE);
        for(int y=0;y<156;y+=3) p.tint(0,y,300,1,INK,48);
    }
}
