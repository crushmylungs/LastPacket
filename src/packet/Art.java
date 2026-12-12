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
        furnish(room);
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
        // Причал, дальние вышки и навигационные огни.
        for(int side:new int[]{0,1}) {
            int x=side==0?218:503,y=side==0?97:121;
            for(int j=0;j<125;j++) {
                int w=1+j/13;
                p.rect(x-w,y+j,2*w+1,1,0x29233e);
                if(j%9==0) p.rect(x-w-2,y+j,2*w+5,1,0x785271);
            }
            p.rect(x-8,y+30,17,5,0x28213c);
            p.rect(x-5,y+31,11,1,0xffb397);
            p.rect(x,y-15,1,17,0x272440);
            glow(p,x,y-14,10,9,0xff667f,10);
            p.rect(x-1,y-15,3,2,PINK);
        }
        for(int x=0;x<W;x+=9) {
            int hue=x%4==0?0x7ed2dc:0xf69993;
            p.rect(x,238,2,1,hue);
            for(int j=0;j<5;j++) p.tint(x-2+random.nextInt(5),241+j*3,3,1,hue,145-j*25);
        }
        for(int x=30;x<635;x+=49) {
            p.rect(x,274,3,19,0x161b34);
            p.rect(x+1,269,1,5,INK);
            glow(p,x+2,269,8,7,GOLD,7);
            p.rect(x,268,3,2,GOLD);
        }
        p.rect(0,279,640,2,INK);
        p.rect(0,284,640,6,INK);
        p.rect(0,284,640,1,0x9b6077);
        for(int x=7;x<640;x+=49) {
            p.rect(x,289,6,35,0x161a33);
            p.line(x,302,x+14,289,INK);
            p.line(x,302,x-14,289,INK);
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

    void cityLights(Pixel p,double time) {
        for(int i=0;i<42;i++) {
            int x=346+(i*53)%131+(int)(4*Math.sin(time*1.6+i));
            int y=241+i*7%33;
            p.tint(x,y,3+i%11,1,0xffbf93,(int)(85+75*Math.sin(time*2.2+i)));
        }
        int head=(int)(time*43)%1090-50;
        for(int i=0;i<3;i++) {
            int x=head-i*48;
            p.box(x,271,48,13,0x412f51,INK);
            p.rect(x+1,272,46,1,0xc87283);
            p.rect(x+2,280,44,2,0x9a5571);
            for(int j=0;j<6;j++) p.rect(x+3+j*7,275,5,3,(i+j)%3==0?0x786080:0xffb995);
        }
        p.rect(head+45,278,3,2,GOLD);
        p.rect(head-96,278,2,2,PINK);
        for(int x:new int[]{119,556}) p.rect(x,255,5,H-255,INK);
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

    private void glow(Pixel p,int x,int y,int rx,int ry,int color,int alpha) {
        for(int i=16;i>0;i--) {
            int w=i*rx/16,h=i*ry/16;
            p.g.setColor(new java.awt.Color(color|(alpha<<24),true));
            p.g.fillOval(x-w,y-h,w*2,h*2);
        }
    }

    private void furnish(Pixel p) {
        Random rng=new Random(215);
        // Лунные блики на стекле и окантовке рамы.
        for(int i=0;i<130;i++) {
            int x=60+rng.nextInt(193),y=43+rng.nextInt(170);
            if(x>151 && x<162 || y>88 && y<103) continue;
            p.tint(x,y,1,1+rng.nextInt(4),0xe9ccf3,55+rng.nextInt(90));
        }
        for(int x:new int[]{74,84,171,210}) {
            for(int j=0;j<(x%7+2);j++) p.line(x+j,43,x+j-15,88,0x353351);
        }
        p.rect(58,103,204,2,0x494063);
        p.rect(161,39,2,187,0x5c4d72);
        p.rect(54,225,209,3,0x342c51);
        p.rect(22,228,275,1,0xc1899c);
        p.rect(27,235,268,1,0x764e74);
        for(int i=0;i<5;i++) {
            int x=23+i*7;
            p.rect(x+4,26,2,172+6*i,0x352947);
            p.rect(287-i*6,26,1,186+5*i,0x57405e);
            p.box(x,19,4,9,0x9b6b7b,INK);
            p.box(287-i*6,19,4,9,0x9b6b7b,INK);
        }
        // Тёплая гирлянда под потолком.
        for(int x=300;x<640;x++) {
            int y=9+(int)(23*Math.sin((x-300)*Math.PI/340));
            p.rect(x,y,1,2,INK);
            if((x-310)%27==0) {
                int h=6+(x%5);
                p.rect(x,y,2,h,INK);
                glow(p,x+1,y+h,19,19,GOLD,8);
                p.oval(x-1,y+h-1,5,6,0xffae6d);
                p.rect(x,y+h,3,3,0xfff3be);
            }
        }
        for(int i=0;i<9;i++) {
            int x=365+i*9;
            p.rect(x,66,8,1,0xf3bd94);
            p.rect(x+1,60,6,2,0x473047);
        }
        p.rect(350,70,202,1,0xad6d75);
        p.rect(363,77,5,12,INK);
        p.rect(536,77,5,12,INK);
        // Две фотографии и записка у монитора.
        for(int i=0;i<2;i++) {
            int x=304+25*i,y=105+i*14;
            p.box(x,y,23,27,0xd7b6ac,INK);
            p.gradient(x+2,y+2,19,18,0x354276,0xe68c84);
            p.oval(x+11,y+6,5,5,GOLD);
            for(int k=0;k<19;k++) p.rect(x+2+k,y+12+Math.abs(k-8)/2,1,8-Math.abs(k-8)/2,0x22334b);
            p.rect(x+8,y-2,7,5,0xc38d7a);
        }
        p.rect(509,114,21,21,0xeeae7b);
        for(int i=0;i<3;i++) p.rect(512,120+i*4,14-i*2,1,0x9a5968);
        p.rect(516,112,7,5,0xbf766e);
        // Батарея и свет на паркете.
        p.rect(55,254,179,34,INK);
        for(int i=0;i<17;i++) {
            int x=61+i*10;
            p.box(x,249,10,42,0x332f4d,0x14162e);
            p.rect(x+2,251,2,37,0x63506e);
            p.rect(x+1,251,7,2,0x85637e);
            p.rect(x+2,284,4,3,0x453e5b);
        }
        p.rect(36,262,24,5,0x55435b);
        p.rect(36,264,5,38,0x473752);
        for(int i=0;i<380;i++) {
            int x=rng.nextInt(W),y=302+rng.nextInt(58);
            p.tint(x,y,3+rng.nextInt(26),1,0xb38797,8+rng.nextInt(32));
        }
        for(int y=302;y<360;y++) {
            for(int x=0;x<2;x++) {
                int start=58+x*106+(y-302)*(2+x)/5;
                p.tint(start,y,97+(y-302)/5,1,0xe28cba,43-(y-302)/2);
            }
        }
        for(int y=321;y<359;y++) {
            int l=189-(y-321)/2,w=312+(y-321);
            int color=switch(y) {
                case 321,322,357,358 -> INK;
                case 324,326,353,355 -> 0x99627a;
                default -> 0x4f324f;
            };
            p.rect(l,y,w,1,color);
            if(y>=329 && y<=350)
                for(int x=0;x<w;x++) {
                    int d=Math.abs(y-340)+Math.abs((x+15)%32-16);
                    if(d==10 || d==13 || d<4) p.rect(l+x,y,1,1,d<4?0xbb727b:0x815270);
                }
            if(y%3==0) {
                p.rect(l-5,y,6,1,0xbb827d);
                p.rect(l+w,y,6,1,0xbb827d);
            }
        }
        // Корпус, вентиляторы и кабели рабочего стола.
        for(int i=0;i<3;i++) {
            int x=461+i*17;
            for(int j=0;j<=53;j++) {
                int y=244+(int)(Math.sin(j*Math.PI/53)*(28+i*7));
                p.rect(x+j,y,2,2,0x101329);
            }
        }
        p.rect(548,222,21,2,0x625276);
        for(int i=0;i<7;i++) p.rect(533+i*3,176,2,2,0x55749b);
        for(int i=0;i<8;i++) {
            double a=i*Math.PI/4;
            int x=550+(int)(Math.cos(a)*7),y=198+(int)(Math.sin(a)*7);
            p.line(550,198,x,y,0x40668d);
            p.rect(x,y,2,2,0x61b8c2);
        }
        p.rect(529,215,42,1,0x304761);
        p.rect(526,156,2,67,0x69728d);
        p.rect(359,118,141,1,0x8dd3cc);
        p.rect(361,207,136,2,0x304264);
        p.rect(419,204,18,1,0x738794);
        p.rect(388,224,31,1,0x667997);
        p.oval(485,219,16,7,INK);
        p.oval(486,219,13,5,0x577593);
        p.rect(492,218,2,3,MINT);
        p.line(491,219,505,211,0x77809b);
        p.line(505,211,520,218,0x77809b);
        p.rect(304,230,293,2,0x392340);
        for(int i=0;i<12;i++) p.rect(309+rng.nextInt(267),234+rng.nextInt(9),10,1,0x30213c);
        for(int i=0;i<3;i++) {
            p.box(552,245+i*23,36,23,0x312c4a,INK);
            p.rect(562,250+i*23,16,2,0x705876);
        }
        for(int i=0;i<4;i++) p.rect(360,220+7*i,12,2,0x393e60);
        for(int x:new int[]{368,416}) {
            p.oval(x,308,9,9,INK);
            p.oval(x+2,310,5,5,0x564f6b);
        }
        // Хвосты лиан на полке.
        for(int j=0;j<3;j++) for(int i=0;i<8+j;i++) {
            int x=511+j*14+(int)(4*Math.sin(i*.8)),y=66+5*i;
            p.rect(x,y,2,6,0x264859);
            p.oval(x+(i%2==0?-5:1),y,6,5,i%2==0?0x469092:0x326674);
        }
        glow(p,335,220,48,32,0xfb9567,4);
        glow(p,432,206,93,29,0x4fe9ee,4);
    }

    void ambient(Pixel p,double time) {
        // Кот на подоконнике, пар над чашкой и индикатор диска.
        int breath=(int)(1.15*Math.sin(time*2.7));
        p.oval(194,209-breath,34,19+breath,0x251930);
        p.oval(195,210-breath,30,15+breath,0xc67355);
        p.oval(201,215,23,10,0xf0af77);
        for(int i=0;i<3;i++) p.rect(201+i*5,211-breath,2,5,0x914853);
        p.rect(215,204,18,17,0xab5550);
        for(int i=0;i<6;i++) {
            p.rect(215,199+i,i+1,1,0xc37862);
            p.rect(233-i,199+i,i+1,1,0xc37862);
        }
        p.oval(214,204,21,17,0xeb9967);
        p.oval(219,213,12,7,0xffcf98);
        p.rect(218,211,4,time%6>5?3:1,INK);
        p.rect(228,211,4,time%6>5?3:1,INK);
        p.rect(224,214,2,2,0x964759);
        for(int i=0;i<16;i++) {
            int y=220-(int)(3*Math.sin(i*.21+time*2));
            p.rect(195-i,y,4,4,i<4?0xb96555:0xd98657);
        }
        for(int i=0;i<24;i++) {
            int j=(int)(i+time*12)%24;
            p.tint(331+(int)(Math.sin(time*3+j*.37)*2),206-j,2,1,WHITE,93-j*3);
        }
        if(time%1.6<.27) p.rect(561,176,5,2,GOLD);
    }

    void walk(Pixel p,int x,int feet,double phase,boolean left,double time) {
        p.oval(x-24,feet-4,50,8,0x16132b);
        var transform=p.g.getTransform();
        p.g.translate(x,feet);
        if(left) p.g.scale(-1,1);
        int stride=(int)(Math.sin(phase)*11);
        int bob=phase==0?(int)Math.round(Math.sin(time*3)):(int)(Math.abs(Math.sin(phase))*3);
        for(int side:new int[]{1,-1}) {
            int dx=side*(5+stride),lift=phase==0?0:(int)Math.max(0,side*Math.cos(phase)*7);
            int trouser=side>0?0x181a36:0x292941;
            for(int i=0;i<31-lift;i++) {
                int leg=side*5+stride*side*i/30+(int)(Math.sin(i*.105)*3);
                p.rect(leg-6,-36+i,12,2,INK);
                p.rect(leg-5,-36+i,9,2,trouser);
                p.rect(leg+3,-36+i,2,2,0x454660);
            }
            p.rect(dx-6,-8-lift,13,7,INK);
            p.rect(dx+3,-6-lift,8,5,INK);
            p.rect(dx-5,-3-lift,16,2,0x9f8197);
            p.rect(dx,-6-lift,5,2,0x53728c);
        }
        p.g.translate(0,-91-bob);
        p.rect(-15,32,31,33,INK);
        p.rect(-13,31,27,30,0x253253);
        p.rect(6,32,8,28,0x405781);
        p.rect(13,36,2,20,0x6cd8d2);
        p.rect(-13,57,27,4,0x192139);
        p.rect(6,40,1,18,0x10162f);
        p.rect(8,41,4,4,MINT);
        p.rect(-14,28,29,8,0x1d2541);
        p.rect(-16,30,21,3,0x465785);
        int sway=-stride/2;
        for(int i=0;i<23;i++) {
            int arm=-10+sway*i/20;
            p.rect(arm-6,34+i,12,3,INK);
            p.rect(arm-4,34+i,9,2,i<8?0x3c5171:0x314260);
            p.rect(arm-4,34+i,2,2,0x546287);
        }
        p.rect(-13+sway,59,8,4,0xcb7d69);
        p.rect(-12+sway,59,7,2,0xf3b591);
        p.rect(-13,42,9,3,MINT);
        p.rect(-10,39,3,9,MINT);
        p.rect(-12,6,27,21,INK);
        p.rect(-8,2,19,27,INK);
        p.rect(-2,10,16,17,0xbc6c66);
        p.rect(2,12,13,12,0xf4af82);
        p.rect(14,18,3,3,0xefaf87);
        p.rect(8,15,6,2,0x623746);
        p.rect(11,17,2,4,INK);
        p.rect(1,24,6,3,0xa55755);
        p.rect(-15,7,17,19,0x141831);
        p.rect(-12,3,24,11,0x201c39);
        p.rect(-7,1,15,4,0x332943);
        p.rect(5,5,12,6,0x181931);
        p.rect(4,9,5,6,0x201c39);
        p.rect(-13,5,19,2,0x63445a);
        p.rect(-8,9,2,12,0x724d6c);
        p.rect(-6,2,3,17,0x45718b);
        p.box(-10,14,12,12,0x354868,INK);
        p.rect(-7,17,6,5,MINT);
        p.rect(-6,18,4,3,0x1e3657);
        p.rect(-15,24,10,2,0x624864);
        p.g.setTransform(transform);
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
        p.rect(376,206,23,12,0x181931);
        p.rect(381,200,16,2,0x614967);
        p.rect(378,204,24,2,0x56718e);
        p.box(395,209,8,9,0x488498,INK);
        p.rect(397,211,4,5,MINT);
        p.rect(399,223,20,2,0x74a7b6);
        for(int i=0;i<3;i++) p.rect(424+i*3,222,2,3,0xffbd9a);
        p.rect(416,265,2,25,0x38435f);
        p.rect(425,295,5,2,0x65819a);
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
        for(int i=0;i<6;i++) {
            glow(p,30+i*58,17,37,35,0xc5eadf,6);
            p.rect(10+i*58,17,42,1,0x98c2be);
        }
        for(int i=0;i<4;i++) {
            p.rect(105+i*25,48,22,32,0x233d52);
            p.rect(107+i*25,50,18,22,0x3c6271);
            p.rect(108+i*25,51,2,20,0x668587);
            p.rect(119+i*25,74,3,2,GOLD);
        }
        for(int i=0;i<300;i+=12) p.rect(i,114,9,3,0xd4a063);
        for(int i=0;i<4;i++) {
            int x=new int[]{6,74,217,275}[i];
            p.rect(x+5,20,2,81,0x34576a);
            p.rect(x+11,80,3,20,0x293f56);
            p.rect(x-3,105,24,1,0x678194);
        }
        p.oval(134,134,59,10,0x2a4057);
        hero(p,163,140,1,true);
        p.rect(150,83,27,2,0x466579);
        p.rect(152,54,23,2,0x674661);
        p.rect(148,63,3,8,0x47798a);
        p.rect(152,105,22,2,0x192139);
        p.text("REC",12,24,PINK);
        p.text("02:13:07",240,141,WHITE);
        for(int y=0;y<156;y+=3) p.tint(0,y,300,1,INK,48);
    }
}
