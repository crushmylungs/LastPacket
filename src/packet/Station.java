package packet;

import java.awt.geom.Ellipse2D;
import static packet.Pixel.*;

/** Два снимка одного вокзала. Все координаты деталей заданы относительно фотографии. */
class Station {
    record Detail(int x,int y,int w,int h,String title,String note) {}
    private static final Detail[] DETAILS={
        new Detail(106,14,61,61,"Часы","Часы над кассами. Здесь Джо хотела встретиться с Марком."),
        new Detail(64,88,108,52,"Объявление","Съёмки до 22:00. Значит, к часам не пройти весь вечер."),
        new Detail(280,54,93,83,"Шкафчики","На дверце 07 бумажная ласточка. Запомню эту метку."),
        new Detail(183,71,68,71,"Силуэты","У одного в руках хлопушка. Это съёмочная группа. Лиц не видно.")
    };
    private final boolean[] seen=new boolean[4];
    private int focus=-1;
    private final boolean[] revealed=new boolean[2];

    String photoMove() {
        if(!seen[0]) return "Нажмите на круглые часы над кассами. Здесь назначили встречу.";
        if(!seen[1]) return "Нажмите на объявление о съёмках на ограде. Оно объясняет, почему проход закрыт.";
        if(!seen[2]) return "Справа нажмите на шкафчики. Обратите внимание на дверцу с ласточкой.";
        return "Все обязательные детали найдены. Нажмите «На доску».";
    }

    String albumMove() {
        if(!revealed[0]) return "Под строкой «Ждём папу» слева нажмите на 06:35 утра. Это время для кода.";
        if(!revealed[1]) return "Под строкой «Весь вокзал пахнет» справа нажмите на слово «апельсинами». Запомните запах.";
        return "Обе надписи проявились. Нажмите «К архиву».";
    }

    void inspect(Game g,Pixel p) {
        int x=33,y=88;
        p.fit("16 мая   /   Нажимайте на детали. Почему встреча в другом месте?",31,66,g.right()-31,WHITE,false);
        p.rect(x-3,y-3,382,170,0xe9d9b7);
        var clip=p.g.getClip();
        p.g.clipRect(x,y,376,164);
        p.g.translate(x,y);
        hall(p,false);
        filming(p);
        p.g.translate(-x,-y);
        p.g.setClip(clip);
        int count=0;
        for(int i=0;i<DETAILS.length;i++) {
            Detail d=DETAILS[i];
            int id=i,left=x+d.x,top=y+d.y;
            boolean hot=g.over(left,top,d.w,d.h);
            if(i<3 && seen[i]) count++;
            if(hot || seen[i] || g.story.easy)
                corners(p,left,top,d.w,d.h,hot?WHITE:seen[i]?MINT:GOLD);
            g.clickArea(left,top,d.w,d.h,()->{seen[id]=true;focus=id;});
        }
        if(!g.split()) {
            p.text("СТАРЫЙ ВОКЗАЛ",435,95,GOLD);
            p.text("16 мая   /   19:35",435,113,MUTED);
            for(int i=0;i<4;i++) {
                p.rect(436,148+24*i,6,6,seen[i]?MINT:EDGE);
                String label=seen[i] || g.story.easy?DETAILS[i].title:"Осмотреть";
                p.text(label+(i==3?"  +":""),451,146+24*i,seen[i]?MINT:WHITE);
            }
        }
        String text=focus<0?"Найдите три улики. Силуэты можно рассмотреть отдельно.":DETAILS[focus].note;
        p.fit(text,31,266,g.right()-31,focus<0?MUTED:WHITE,false);
        p.text("Улики   "+count+" / 3",31,293,MINT);
        if(count==3) g.button(p,g.right()-154,284,154,"На доску",GOLD,g::next);
        else if(g.story.easy) p.fit("Часы, объявление, шкафчики",135,293,g.right()-135,GOLD,false);
    }

    private void corners(Pixel p,int x,int y,int w,int h,int color) {
        for(int a=0;a<2;a++) for(int b=0;b<2;b++) {
            int u=x+a*(w-1),v=y+b*(h-1);
            p.rect(u-7*a,v,8,2,color);
            p.rect(u,v-7*b,2,8,color);
        }
    }

    private void hall(Pixel p,boolean old) {
        p.gradient(0,0,376,126,0x29354d,0xbd7851);
        // Стеклянный свод, чугунные балки и отражения на мокром полу.
        for(int i=0;i<12;i++) {
            int x=i*33-10;
            p.gradient(x,5,28,73,0x384766,old?0xffd480:0xd08b76);
            for(int j=0;j<4;j++) {
                int h=9+(i*37+j*17)%30;
                p.rect(x+j*7,77-h,7,h,0x435064);
                p.rect(x+j*7+2,81-h,2,2,0xeeb47b);
            }
            p.rect(x+12,5,3,73,0x293348);
            for(int j=0;j<3;j++) p.rect(x,16+j*22,28,2,0x273148);
        }
        for(int i=0;i<6;i++) {
            int x=i*68-18;
            p.line(x,4,x+66,45,INK);
            p.line(x+1,4,x+67,45,INK);
            p.line(x,45,x+66,4,INK);
            p.rect(x,42,68,4,0x18263a);
            p.rect(x,45,68,1,0xc17e5b);
        }
        p.rect(0,0,376,6,0x162336);
        p.rect(0,76,376,50,0x253448);
        p.gradient(0,126,376,38,0x836158,0x233349);
        for(int i=-4;i<=5;i++) p.line(170+i*43,126,170+i*76,163,0x342f3d);
        for(int v:new int[]{128,135,147,162}) p.rect(0,v,376,1,0x463d48);
        for(int i=0;i<55;i++) p.tint(i*107%343,127+i*29%36,5+i%21,1,0xffd282,65);
        for(int x:new int[]{14,258}) {
            p.rect(x,0,13,132,0x152436);
            p.rect(x+2,0,3,129,0x526071);
            for(int v:new int[]{41,73,119,128}) p.rect(x-4,v,21,4,INK);
        }
        for(int x:new int[]{39,216,322}) {
            p.rect(x,4,2,27,INK);
            p.rect(x-5,28,12,4,INK);
            p.rect(x-9,32,20,3,INK);
            p.rect(x-6,35,14,4,0xffe6a3);
            p.tint(x-15,34,32,15,0xffc264,34);
            p.tint(x-7,35,16,6,0xffe1a3,75);
        }
        p.box(52,69,146,57,0x673f37,INK);
        for(int i=0;i<4;i++) {
            int x=57+35*i;
            p.box(x,86,30,31,0xc8824e,0x281f2b);
            p.rect(x+3,89,24,24,0xffcd86);
            for(int j=0;j<5;j++) p.rect(x+4+j*5,89,1,24,0x97604c);
            p.rect(x+9,106,12,7,0x563a3c);
            p.rect(x-2,115,34,3,INK);
        }
        p.center("К А С С Ы",124,74,0xffda92,1);
        p.rect(133,0,6,21,INK);
        p.oval(109,17,55,55,INK);
        p.oval(112,20,49,49,0xb47c48);
        p.oval(115,23,43,43,0xffe6ae);
        for(int i=0;i<12;i++) {
            double a=i*Math.PI/6;
            p.rect(135+(int)Math.round(18*Math.cos(a)),43+(int)Math.round(18*Math.sin(a)),2,2,INK);
        }
        p.line(136,44,128,58,INK);
        p.line(137,44,129,58,INK);
        p.line(136,44,old?132:126,old?55:51,INK);
        p.line(137,44,old?133:127,old?55:51,INK);
        p.rect(134,42,5,5,0xa65234);
    }

    private void person(Pixel p,int x,int y,int coat) {
        p.oval(x-10,y-2,26,4,0x292335);
        p.rect(x-5,y-20,5,20,INK);
        p.rect(x+4,y-20,5,20,INK);
        p.rect(x-8,y-38,18,24,coat);
        p.rect(x-10,y-34,22,14,coat);
        p.rect(x-9,y-37,3,21,0xac704e);
        p.rect(x-5,y-48,12,13,INK);
        p.rect(x-3,y-50,9,3,INK);
        p.rect(x-6,y-45,2,7,0xd18c60);
    }

    private void filming(Pixel p) {
        p.box(280,55,93,76,0x243341,INK);
        for(int i=0;i<3;i++) {
            int x=283+i*30;
            p.box(x,58,27,69,0x476879,0x739290);
            for(int j=0;j<3;j++) p.rect(x+6,63+j*3,15,1,0x233445);
            p.rect(x+4,74,19,14,0xe7d7ad);
            p.center("0"+(6+i),x+13,77,INK,1);
            p.rect(x+4,102,3,8,INK);
        }
        p.g.setColor(new java.awt.Color(0xffdf8e));
        p.g.fillPolygon(new int[]{315,325,337,331,337,324},new int[]{93,96,90,99,104,101},6);
        p.line(315,93,331,99,0xc48054);
        person(p,196,129,0x1e2b3a);
        person(p,233,138,0x302a37);
        p.rect(206,98,17,12,INK);
        for(int i=0;i<4;i++) p.rect(207+i*4,99,2,3,WHITE);
        p.rect(209,105,10,1,WHITE);
        for(int x:new int[]{41,174}) {
            p.rect(x,96,4,45,INK);
            p.rect(x-5,139,14,3,INK);
            p.rect(x,95,4,5,GOLD);
        }
        p.rect(41,104,136,9,0xffdb9b);
        for(int i=0;i<11;i++) for(int j=0;j<9;j++) p.rect(42+i*12+j/2,104+j,6,1,0xbb4336);
        p.box(68,92,87,36,0xf7cb82,INK);
        p.center("СЪЁМКИ",111,99,INK,1);
        p.center("до 22:00",111,114,0x88382d,1);
    }

    void album(Game g,Pixel p) {
        int x=g.split()?32:129;
        p.fit("Семейный альбом   /   Ведите лампой по обороту. Нажмите на две надписи.",31,67,g.right()-31,WHITE,false);
        p.rect(x,93,378,170,0xe3cfa9);
        // В альбоме крупнее видны дети и часы. Края зала остаются за рамкой.
        var original=p.g.getTransform();
        var clip=p.g.getClip();
        p.g.clipRect(x+5,98,173,130);
        p.g.translate(x-16,98);
        p.g.scale(.8,.8);
        hall(p,true);
        p.rect(185,84,59,46,0x84442c);
        for(int i=0;i<6;i++) p.rect(181+i*11,77,11,12,i%2==0?0xc04528:0xf5c878);
        for(int i=0;i<13;i++) p.oval(185+i%7*8,100+i/7*7,8,8,0xf99c24);
        person(p,111,143,0x93492b);
        person(p,149,146,0xdb9635);
        p.tint(0,0,376,164,0xc89144,45);
        p.g.setTransform(original);
        p.g.setClip(clip);
        p.center("Ева и Марк в детстве",x+91,239,0x684337,1);
        int left=x+185;
        p.box(left,98,188,160,0x352c49,0x806579);
        for(int i=0;i<9;i++) p.rect(left+9,116+i*16,170,1,0x4c3e57);
        p.text("На обороте",left+12,105,0xc9a7a4);
        p.text("Ждём папу. Под часами.",left+12,137,0xc2a8ad);
        p.text("Весь вокзал пахнет",left+12,193,0xc2a8ad);
        p.g.clipRect(left,98,188,160);
        p.oval(g.mx-41,g.my-41,82,82,0x514489);
        p.oval(g.mx-36,g.my-36,72,72,0x6751a3);
        for(int i=0;i<2;i++) {
            int u=left+(i==0?22:64),v=154+i*56,id=i;
            String words=i==0?"06:35 утра":"апельсинами";
            if(g.story.easy && !revealed[i]) corners(p,u,v,97,23,0xaa89bc);
            if(!revealed[i]) p.g.clip(new Ellipse2D.Double(g.mx-40,g.my-40,80,80));
            p.text(words,u+10,v+7,revealed[i]?MINT:WHITE);
            p.g.setClip(clip);
            g.clickArea(u,v,97,23,()->{
                if(!revealed[id]) g.sound.success();
                revealed[id]=true;
            });
        }
        String result=(revealed[0]?"06:35 утра":"Время  ?")+"    /    "+(revealed[1]?"Апельсины":"Запах  ?");
        p.fit(result,31,291,g.right()-189,MINT,false);
        if(revealed[0] && revealed[1]) g.button(p,g.right()-145,282,145,"К архиву",GOLD,g::next);
    }
}
