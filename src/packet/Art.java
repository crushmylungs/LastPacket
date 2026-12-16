package packet;

import java.util.Random;
import static packet.Pixel.*;

/** Неподвижные детали рисуем один раз. В кадре обновляем дождь, героя и монитор. */
class Art {
    final Pixel city=new Pixel(),room=new Pixel(),wallpaper=new Pixel();
    static final int SCREEN_X=366, SCREEN_Y=126, SCREEN_W=128, SCREEN_H=72;
    private final Random rng=new Random(17);

    Art() {
        skyline(city);
        office(room);
        badge(wallpaper);
    }

    private void glow(Pixel p,int x,int y,int rx,int ry,int color,int alpha) {
        for(int i=18;i>0;i--) {
            int w=i*rx/18,h=i*ry/18;
            p.g.setColor(new java.awt.Color(color|(alpha<<24),true));
            p.g.fillOval(x-w,y-h,w*2,h*2);
        }
    }

    private void skyline(Pixel p) {
        p.gradient(0,0,W,170,0x081629,0x387187);
        p.gradient(0,170,W,100,0x387187,0xd78a69);
        glow(p,453,90,135,125,0xafd9da,7);
        p.oval(420,57,66,66,0xe3e5c7);
        for(int i=0;i<130;i++) {
            int x=rng.nextInt(W), y=rng.nextInt(190);
            p.tint(x,y,7+rng.nextInt(131),1+rng.nextInt(4),0x25506c,35+rng.nextInt(70));
        }
        for(int layer=0;layer<3;layer++) {
            for(int x=-5;x<W;) {
                int w=14+rng.nextInt(37),y=125+44*layer+rng.nextInt(62);
                tower(p,x,y,w,new int[]{0x3c6371,0x244458,0x132b40}[layer]);
                x+=w+1;
            }
        }
        tower(p,347,118,48,0x142d42);
        tower(p,354,100,34,0x142d42);
        tower(p,359,87,24,0x142d42);
        tower(p,365,73,12,0x142d42);
        p.rect(370,38,2,38,0x10253a);
        for(int i=0;i<4;i++) p.rect(361+i*6,89,2,10,GOLD);
        glow(p,371,39,12,12,0xff643f,12);
        p.rect(370,38,2,3,PINK);
        tower(p,569,91,67,0x102339);
        p.gradient(0,267,W,93,0x375469,0x081728);
        for(int i=0;i<980;i++) {
            int x=rng.nextInt(W),y=267+rng.nextInt(91);
            p.tint(x,y,3+rng.nextInt(19),1,Math.abs(x-451)<42?0xffcf8a:0x84b7c9,20+rng.nextInt(110));
        }
        for(int i=0;i<4;i++) {
            int x=322+i*86;
            p.rect(x,243,5,24,INK);
            glow(p,x+2,242,22,18,0xff8a4c,10);
            p.rect(x,241,5,3,GOLD);
        }
        p.rect(0,256,W,10,INK);
        p.rect(0,258,W,1,0xa9644b);
        for(int i=0;i<34;i++) p.rect(i*20,255,2,2,0xf5bd78);
    }

    private void tower(Pixel p,int x,int y,int w,int color) {
        p.rect(x,y,w,268-y,color);
        p.rect(x+3,y-5,w/2,6,color);
        p.tint(x,y,w/3,268-y,INK,46);
        if(w>32) p.rect(x+w-9,y-14,2,16,color);
        for(int j=y+5;j<264;j+=7) for(int i=x+3;i<x+w-3;i+=6) {
            int c=rng.nextInt(10);
            if(c<5) p.tint(i,j,3,3,c<2?0xffba70:0x9fe0dd,60+rng.nextInt(170));
        }
    }

    private void rain(Pixel p,int x,int y,int w,int h,double time) {
        for(int i=0;i<w/3;i++) {
            int u=x+(i*61)%w,v=y+(int)(i*97+time*(65+i%5*11))%h;
            p.line(u,v,u-2,v+6,i%5==0?0x87b2bc:0x45768c);
        }
    }

    void title(Pixel p,Game g) {
        p.draw(city.image,0,0);
        rain(p,0,0,640,354,g.time);
        for(int i=0;i<435;i++) p.tint(i,0,1,H,0x07121f,243-Math.max(0,i-225)*243/210);
        p.rect(0,303,W,8,INK);
        p.rect(0,302,W,2,0x50687a);
        for(int i=0;i<14;i++) p.rect(i*52,310,4,50,INK);
        // Фигура на набережной смотрит в сторону города.
        var transform=p.g.getTransform();
        p.g.translate(512,403);
        p.g.scale(2.5,2.5);
        walk(p,0,0,0,true,g.time);
        p.g.setTransform(transform);
        p.tint(0,314,640,46,INK,142);
        if(g.scene==Game.Scene.THANKS) {
            p.text("АКТ I    /    ПОДПИСЬ ПОД ДОЖДЁМ",39,79,GOLD);
            p.rect(39,99,75,2,GOLD);
            p.text("Демо-игра завершена.",37,123,WHITE,3);
            p.text("Спасибо за внимание!",37,168,GOLD,3);
            g.button(p,39,242,196,g.demo.active()?"Вернуться к своей партии":"В главное меню",MINT,g::back);
            p.text("Enter   /   Esc",248,250,WHITE);
            p.text("НЕИЗВЕСТНЫЙ ОТПРАВИТЕЛЬ",39,333,WHITE);
            return;
        }
        p.text("Н Ь Ю - Й О Р К    /    1 9   М А Я",39,62,GOLD);
        p.rect(39,81,75,2,GOLD);
        p.text("НЕИЗВЕСТНЫЙ",36,103,WHITE,4);
        p.text("ОТПРАВИТЕЛЬ",36,143,GOLD,4);
        p.text("АКТ I    /    ПОДПИСЬ ПОД ДОЖДЁМ",39,192,WHITE);
        if(g.confirm) {
            p.text("Заменить сохранение и начать заново?",39,225,WHITE);
            g.button(p,39,249,117,"ДА, ЗАНОВО",PINK,()->g.start(true));
            g.button(p,166,249,104,"ОТМЕНА",MUTED,()->g.confirm=false);
        } else {
            boolean fresh=g.story.step==Story.Step.ORDER;
            g.button(p,39,235,139,fresh?"НАЧАТЬ  >":"ПРОДОЛЖИТЬ  >",GOLD,()->g.start(false));
            if(!fresh) g.button(p,189,235,116,"ЗАНОВО",MUTED,()->g.confirm=true);
            p.text("Сложность",40,280,WHITE);
            g.difficulty(p,110,272);
            p.text("Esc  Выйти",245,280,MUTED);
        }
        p.text("НОА РИД   /   ЧАСТНЫЙ ДЕТЕКТИВ   /   БЫВШИЙ СОТРУДНИК NYPD",39,333,WHITE);
        g.desktop.audio(p);
    }

    private void office(Pixel p) {
        p.gradient(0,0,W,302,0x1d212d,0x48353a);
        for(int x=0;x<640;x+=29) {
            p.tint(x,0,1,300,0xd49465,29);
            for(int y=0;y<240;y+=16) {
                p.line(x+3,y,x+7,y+4,0x392f37);
                p.line(x+7,y+4,x+3,y+8,0x392f37);
            }
        }
        p.rect(0,0,W,15,0x161723);
        p.rect(0,15,W,2,0x734937);
        p.rect(0,244,W,56,0x201e28);
        for(int x=0;x<W;x+=40) p.box(x,248,39,46,0x30252a,0x48312c);
        p.rect(0,296,W,8,INK);
        p.gradient(0,304,W,56,0x503635,0x231e28);
        for(int y=305;y<360;y+=11) p.rect(0,y,W,1,0x211c28);
        for(int i=0;i<430;i++) p.tint(rng.nextInt(W),304+rng.nextInt(56),rng.nextInt(33),1,0xe79055,25);
        for(int x=0;x<640;x+=80) p.line(x,304,x+(x-320)/4,359,0x1e1c26);
        for(int i=0;i<3;i++) for(int y=0;y<56;y++)
            p.tint(36+i*77+y,y+304,68,1,0x609ab0,74-y);
        for(int j=0;j<39;j++) {
            int x=176-j,w=310+2*j;
            p.rect(x,318+j,w,1,j%34==2 || j%28==5?0xc68a54:0x6a3332);
            if(j>=8 && j<=30) for(int i=10;i<w-9;i++) {
                int d=Math.abs(j-19)+Math.abs((i-j+30)%30-15);
                if(d==10 || d==13 || d<4) p.rect(x+i,318+j,1,1,0xad6847);
            }
        }
        window(p);
        cabinet(p);
        p.box(306,37,93,61,0x58372a,INK);
        p.box(310,41,85,53,0xb49e79,0xc49962);
        p.box(314,45,77,45,0x302d33,0x6d503a);
        p.center("NYPD",352,55,0xe2be7e,2);
        p.text("N. REED",332,76,0xcdb89a);
        for(int j=0;j<3;j++) {
            int x=422+27*j,y=43+j%2*13;
            p.box(x,y,31,34,0xd8bd92,INK);
            p.gradient(x+3,y+3,25,22,0x577181,0xe69158);
            for(int i=0;i<25;i++) p.rect(x+3+i,y+14+Math.abs(i-9)/2,1,11-Math.abs(i-9)/2,0x243241);
            p.rect(x+13,y-1,5,5,0xa23c30);
        }
        desk(p);
    }

    private void window(Pixel p) {
        glow(p,151,154,225,174,0x336483,5);
        p.box(23,32,271,211,0x70412e,INK);
        p.box(28,37,261,201,INK,0xb07c54);
        p.g.drawImage(city.image,36,44,281,229,532,32,1200,584,null);
        for(int x:new int[]{108,202}) {
            p.rect(x,39,7,197,INK);
            p.rect(x+7,42,1,188,0x568596);
        }
        p.rect(34,126,249,6,INK);
        for(int i=0;i<6;i++) {
            p.rect(30,44+i*9,255,5,0x121e2c);
            p.rect(30,44+i*9,255,1,0x3f5060);
            p.rect(30,48+i*9,255,1,0x806152);
        }
        for(int x:new int[]{53,256}) p.rect(x,44,1,115,0x947963);
        p.rect(19,229,279,7,0x88503a);
        p.rect(19,229,279,2,0xcd9364);
        p.rect(19,236,279,5,INK);
        for(int j=0;j<15;j++) {
            int x=62+j*11;
            p.box(x,252,11,39,0x313446,INK);
            p.rect(x+2,254,2,33,0x596074);
        }
        p.rect(36,259,27,6,0x645352);
        p.rect(36,264,6,37,0x4c4144);
    }

    private void cabinet(Pixel p) {
        p.box(525,41,104,258,0x4f302a,INK);
        p.box(519,36,116,8,0x69402d,INK);
        p.rect(522,37,110,1,0xca8652);
        for(int j=0;j<4;j++) {
            int y=50+49*j;
            p.box(532,y,90,43,0x171925,0x281e24);
            for(int i=0;i<9;i++) {
                int h=27+rng.nextInt(13),x=534+i*9;
                p.box(x,y+42-h,10,h,new int[]{0x793f36,0x2d5153,0x93704c,0x58414a}[rng.nextInt(4)],0x211d27);
                p.rect(x+2,y+46-h,6,9,0xc2aa82);
                p.rect(x+3,y+49-h,4,1,0x5d4141);
                p.rect(x+4,y+35,3,3,INK);
            }
            p.rect(532,y+43,91,2,0x965736);
        }
        for(int y:new int[]{245,269}) {
            p.box(533,y,89,23,0x61392d,INK);
            p.box(567,y+6,21,9,0xceb584,0x8d6743);
            p.rect(570,y+11,15,2,INK);
        }
    }

    private void desk(Pixel p) {
        p.rect(284,227,280,19,0x402422);
        p.rect(293,244,18,65,INK);
        p.rect(295,244,4,62,0x6b3930);
        p.box(486,241,73,69,0x382323,INK);
        for(int i=0;i<3;i++) {
            p.box(490,246+i*20,65,19,0x62352a,0x221b22);
            p.rect(514,251+i*20,17,3,0xcc9052);
        }
        p.rect(282,220,286,13,0x905033);
        p.rect(282,221,286,2,0xec9e51);
        for(int i=0;i<44;i++) p.tint(285+rng.nextInt(260),224+rng.nextInt(8),rng.nextInt(23),1,0x422926,116);
        glow(p,332,184,121,119,0xff913c,10);
        for(int y=0;y<58;y++) p.tint(302-y/2,165+y,42+y,1,0xffcb73,100-y);
        p.oval(292,214,44,8,0x492c27);
        p.oval(294,212,40,7,0xaf743c);
        p.rect(311,145,5,70,0x552d22);
        p.rect(311,145,2,70,GOLD);
        p.rect(312,144,14,4,0xc99446);
        p.oval(297,138,53,34,0x184743);
        p.oval(298,140,50,25,0x267361);
        p.rect(297,155,53,10,0x174742);
        p.rect(297,164,54,4,0xebb758);
        p.rect(300,168,48,2,0xffefb4);
        p.rect(304,146,15,2,0x8fc789);
        p.rect(303,169,1,18,GOLD);
        p.rect(302,187,3,4,GOLD);
        glow(p,325,171,47,24,0xffbf55,7);
        glow(p,430,170,115,90,0x2a87ba,6);
        p.box(419,195,22,24,0x253043,INK);
        p.box(400,216,60,5,0x4a5560,INK);
        p.box(357,117,146,92,0x101926,0x83929b);
        p.box(361,121,138,81,INK,0x3b5162);
        p.rect(488,204,5,2,MINT);
        p.box(379,221,97,6,0x253043,INK);
        for(int x=383;x<473;x+=5) p.rect(x,222,3,2,0x829298);
        p.oval(484,219,16,7,0x1e2331);
        p.oval(485,218,14,5,0x586579);
        for(int j=0;j<5;j++) p.box(507+j%2*4,218-j*3,45,5,j%2==0?0xc79861:0xe9cc8b,0x71412c);
        p.box(350,204,9,12,0x332732,0xe4cc99);
        p.rect(334,201,18,19,0xe6bf84);
        p.rect(335,202,16,3,0x532c1d);
        p.rect(346,205,6,15,0xb07648);
        p.box(369,258,68,13,0x42292b,INK);
        p.box(359,214,20,50,0x643735,INK);
        p.rect(360,216,3,40,0xb7764b);
        p.rect(393,271,9,36,INK);
        p.rect(370,305,56,5,INK);
        for(int x:new int[]{370,419}) p.oval(x,308,8,8,INK);
    }
    void ambient(Pixel p,double time) {
        rain(p,39,99,237,121,time);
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
            p.tint(342+(int)(Math.sin(time*3+j*.37)*2),199-j,2,1,WHITE,93-j*3);
        }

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
        p.g.translate(0,-120-bob);
        // Плащ с широкими лацканами, поясом и отлётной кокеткой.
        for(int i=0;i<69;i++) {
            int w=16+Math.max(0,i-35)/6;
            p.rect(-w,26+i,w+18,1,INK);
            p.rect(-w+2,26+i,w+14,1,0x96603b);
            p.rect(-w+2,26+i,6,1,0x634137);
            p.rect(5,26+i,8,1,0xc58b50);
            p.rect(14,26+i,1,1,0xebb969);
            if(i>36) {
                p.rect(-10-(i-36)/6,26+i,3,1,0x785035);
                p.rect(3,26+i,1,1,0x614032);
            }
        }
        p.rect(-6,18,14,13,0xa96850);
        p.rect(4,26,8,15,0xeed4a1);
        p.rect(7,28,3,14,0x442d30);
        for(int i=0;i<22;i++) {
            p.rect(-14+i,23+i,10,2,0xdfa057);
            p.rect(-14+i,23+i,2,2,0xffcd78);
            p.rect(12-i/5,25+i,4,2,0x81503b);
        }
        p.rect(-16,55,32,5,0x56332c);
        p.box(5,55,8,5,0x634336,0xd3a061);
        for(int y=46;y<88;y+=12) p.rect(8,y,2,2,INK);
        int sway=-stride/2;
        for(int i=0;i<39;i++) {
            int arm=-10+sway*i/35;
            p.rect(arm-6,29+i,13,3,INK);
            p.rect(arm-5,29+i,11,2,i<8?0xb67948:0x895639);
            p.rect(arm-5,29+i,3,2,0x523632);
            p.rect(arm+4,29+i,2,2,0xc48951);
        }
        p.rect(-14+sway,64,11,3,0x473333);
        p.rect(-12+sway,69,8,6,0xc4835c);
        p.rect(-7+sway,69,3,6,0xeab377);
        // Профиль, щетина и светлые волосы.
        p.rect(-10,6,23,15,INK);
        p.rect(-4,7,17,17,0xb67150);
        p.rect(4,8,9,12,0xe8a46c);
        p.rect(9,11,4,8,0xffcb82);
        p.rect(12,16,4,3,0xe8ad75);
        p.rect(7,12,6,2,0x53332d);
        p.rect(10,14,2,2,INK);
        p.rect(10,20,4,1,0x653937);
        p.rect(2,22,10,3,0x8c5343);
        p.rect(-12,5,12,14,0x89613c);
        p.rect(-11,3,17,11,0xd7a24e);
        p.rect(-7,1,17,7,0xf5c969);
        p.rect(4,3,11,5,0xfad679);
        p.rect(11,6,3,4,0xf4bf65);
        p.rect(-8,2,16,2,0xffedac);
        p.rect(-11,6,12,2,0xfbe18b);
        p.rect(-10,11,12,2,0x9d6c3e);
        p.rect(-6,13,5,6,0xd49464);
        p.rect(0,10,3,7,0xb27b43);
        p.rect(-14,21,11,6,0xc38d4f);
        p.rect(-14,21,11,2,0xf8c66e);
        p.rect(-15,31,9,2,0xebb566);
        p.rect(-9,31,2,2,INK);
        p.rect(-3,4,11,1,0xffefa8);
        p.rect(-10,9,7,1,0xffdf8d);
        p.rect(10,18,4,1,0xcd8158);
        p.rect(7,23,2,1,0x6a443b);
        p.g.setTransform(transform);
    }

    private void badge(Pixel p) {
        p.gradient(0,0,W,H,0x102e52,0x061226);
        glow(p,320,157,273,213,0x226297,5);
        for(int i=0;i<1400;i++) p.tint(rng.nextInt(W),rng.nextInt(H),1,1,0x91c5d5,25);
        int brass=0xd5a45f;
        for(int j=0;j<147;j++) {
            int w=j<18?51+j:j<73?69-(j-18)/6:(int)(60*Math.sqrt((147-j)/74.0));
            int y=82+j;
            p.rect(320-w,y,2*w,1,brass);
            if(j>4 && j<142) p.rect(325-w,y,2*w-10,1,0x102849);
            if(j>9 && j<137) p.rect(329-w,y,2*w-18,1,0x906337);
            if(j>10 && j<134) p.rect(330-w,y,2*w-20,1,0x102849);
        }
        p.center("NYPD",320,106,GOLD,3);
        p.oval(287,137,66,66,brass);
        p.oval(290,140,60,60,0x183961);
        p.oval(295,145,50,50,brass);
        p.oval(296,146,48,48,0x183961);
        for(int i=-2;i<=2;i++) {
            int h=31-Math.abs(i)*8;
            p.rect(317+i*7,185-h,6,h,brass);
        }
        p.rect(319,149,2,14,GOLD);
        p.rect(301,181,38,2,GOLD);
        p.center("*   *   *",320,208,GOLD,1);
        p.center("N E W   Y O R K     /     C I T Y",320,242,0x89a6b8,1);
    }
}
