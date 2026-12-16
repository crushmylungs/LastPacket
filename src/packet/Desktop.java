package packet;

import static packet.Game.App.*;
import static packet.Pixel.*;
import static packet.Story.Step.*;
import static packet.Story.CLUES;

class Desktop {
    private final Game g;
    private static final Game.App[] APPS={MAIL,CASE,BOARD,FILES,BOOK,PAINT};
    private static final String[] NAMES={"ПОЧТА","ДЕЛО","ДОСКА","ДОСЬЕ","БЛОКНОТ","PIXEL LAB"};
    private static final String[] OPENING={"Где вы с Марком прятались от дождя?","Ничего не нашёл. Проверю утром."};
    private static final String[] FIRST_REPLY={
        "Под часами старого вокзала. Марк тогда промок до нитки. Теперь пришли файл.",
        "Утром поздно. МАЯК принял его в 21:33. Проверь ещё раз."
    };
    private static final String[][] QUESTIONS={
        {"А чем пахло в тот день на вокзале?","Кого вы там ждали?"},
        {"Кто назвал вам время доставки?","Чем пахло на вокзале, когда вы прятались от дождя?"}
    };
    private static final String[][] RESPONSES={
        {"Краской. Там ведь снимали кино. Зачем ты тянешь?","Джо. Она обещала принести опись. Где файл?"},
        {"У меня в руках вторая страница. Хочешь, прочту номер пломбы?","Какая разница? У тебя осталось пять минут, Рид."}
    };
    private static final String[] REPLIES={"Я сам перезвоню. По почте ничего не отправлю.","Дайте мне до утра. Я ещё раз всё проверю."};

    Desktop(Game game) {g=game;}

    void draw(Pixel p) {
        Story s=g.story;
        p.draw(g.art.wallpaper.image,0,0);
        if(g.app==NONE) home(p);
        else p.tint(0,0,W,H,INK,150);
        p.rect(0,0,W,24,INK);
        p.text("NYPD",9,8,GOLD);
        for(int i=0;i<5;i++) {
            if(i>0 && i<4 && s.step==ORDER) continue;
            int k=i,x=48+62*i;
            boolean selected=g.app==APPS[i];
            if(selected || g.over(x,2,58,20)) p.rect(x,2,58,20,SOFT);
            p.fit(NAMES[i],x+2,8,54,selected?GOLD:WHITE,true);
            g.clickArea(x,2,58,20,()->g.open(APPS[k]));
        }
        if(g.canSplit()) {
            g.row(p,360,2,99,20,g.split()?"Скрыть  /  Tab":"Письмо рядом",g.split(),()->g.reader.toggle(s));
        }
        audio(p);
        p.rect(0,331,W,29,INK);
        p.rect(0,331,W,1,EDGE);
        p.text("ЦЕЛЬ >",12,342,GOLD);
        boolean help=s.step!=END && g.app!=PAINT;
        int goalWidth=help?300:400;
        p.fit(s.step.goal,63,342,goalWidth-67,g.over(0,331,goalWidth,29)?GOLD:WHITE,false);
        g.clickArea(0,331,goalWidth,29,g::objective);
        if(help) g.row(p,303,335,95,20,"Помощь  /  H",true,()->g.showHelp(0));
        if(g.demo.active()) g.row(p,403,335,128,20,"Показ  /  Завершить",true,()->g.demo.leave(g));
        else g.row(p,412,335,116,20,s.easy?"Новичок":"Детектив",false,()->g.open(BOOK));
        p.fit(g.app==NONE?"ESC  ВСТАТЬ":"ESC  НАЗАД",540,342,94,MUTED,true);
        g.clickArea(538,331,102,29,g::back);
        if(g.app==NONE) return;
        window(p);
        if(g.split()) g.reader.draw(g,p);
        switch(g.app) {
            case MAIL -> mail(p);
            case CHAT_LOG -> conversation(p);
            case CASE -> {
                if(s.step==MESSAGE) document(p,10,"ЗАКРЫТЬ ЗАПИСЬ",g::next);
                else g.missions.draw(g,p);
            }
            case BOARD -> g.board.draw(g,p);
            case NOTES -> notes(p);
            case FILES -> files(p);
            case READ -> document(p,g.document,"ВЕРНУТЬСЯ",g::back);
            case FINALE -> finale(p);
            case PAINT -> g.paint.draw(p,g);
            case BOOK -> Notebook.draw(g,p);
            default -> {}
        }
    }

    void audio(Pixel p) {
        if(!g.sound.available) {p.text("БЕЗ АУДИО",548,8,MUTED);return;}
        toggle(p,465,"Музыка",g.sound.music,()->{
            g.sound.music=!g.sound.music;
            g.sound.background(g.focused);
            g.save();
        });
        toggle(p,551,"Эффекты",g.sound.effects,()->{
            g.sound.effects=!g.sound.effects;
            g.save();
        });
    }

    private void toggle(Pixel p,int x,String label,boolean on,Runnable action) {
        if(g.over(x,1,84,22)) p.rect(x,1,84,22,EDGE);
        p.fit(label+(on?" вкл":" выкл"),x+3,8,78,on?MINT:MUTED,true);
        g.clickArea(x,1,84,22,action);
    }

    private void home(Pixel p) {
        for(int i=0;i<APPS.length;i++) {
            if(i>=1 && i<=3 && g.story.step==ORDER) continue;
            int x=i<4?47:590,y=52+(i%4)*69,k=i;
            if(g.over(x-42,y-10,84,60)) p.tint(x-42,y-10,84,60,BLUE,54);
            g.clickArea(x-42,y-10,84,60,()->g.open(APPS[k]));
            icon(p,i,x-17,y);
            p.center(NAMES[i],x,y+36,WHITE,1);
        }
        boolean mail=g.story.step==ORDER || g.story.step==ALERT;
        if(mail || g.story.step==END) {
            p.box(374,254,246,60,PANEL,GOLD);
            p.text(mail?"ВХОДЯЩИЕ  /  ЕВА ЛЕЙН":"ДЕЛО 17  /  ЗАВЕРШЕНО",388,267,GOLD);
            String title=g.story.step==ALERT?"Ты уже нашёл архив?":"Мой брат пропал";
            p.text(mail?title:"Открыть итоговую запись",388,288,WHITE);
            p.text(">",595,283,GOLD,2);
            g.clickArea(374,254,246,60,g::objective);
        }
    }

    private void icon(Pixel p,int i,int x,int y) {
        p.rect(x+2,y+5,35,26,INK);
        switch(i) {
            case 0 -> {
                p.box(x,y+3,35,25,WHITE,0xe5b475);
                for(int j=0;j<2;j++) {
                    p.line(x,y+5+j,x+17,y+17+j,0x765040);
                    p.line(x+17,y+17+j,x+34,y+5+j,0x765040);
                }
                if(g.story.step==ORDER || g.story.step==ALERT) {
                    p.oval(x+24,y-3,15,15,PINK);
                    p.text("1",x+29,y+1,INK);
                }
            }
            case 1 -> {
                p.box(x,y+4,35,24,0xbe7948,GOLD);
                p.box(x+10,y,14,6,INK,GOLD);
                p.rect(x,y+14,35,2,INK);
                p.rect(x+14,y+12,7,6,WHITE);
            }
            case 2 -> {
                p.box(x,y,35,28,0x704638,GOLD);
                p.rect(x+4,y+4,10,14,WHITE);
                p.rect(x+21,y+12,10,12,WHITE);
                p.line(x+8,y+7,x+26,y+16,PINK);
                p.line(x+8,y+8,x+26,y+17,PINK);
            }
            case 3 -> {
                p.rect(x,y,15,8,0xd78b51);
                p.rect(x,y+4,35,23,0xd78b51);
                p.rect(x+3,y+7,29,14,WHITE);
                p.rect(x,y+11,35,17,GOLD);
                p.rect(x+21,y+16,9,3,INK);
            }
            case 4 -> {
                p.box(x+3,y-2,30,32,0xc4854d,GOLD);
                p.rect(x+7,y-1,2,30,0x62382b);
                p.rect(x+13,y+4,15,12,WHITE);
                for(int j=0;j<3;j++) p.rect(x+15,y+6+j*3,11,1,0x806344);
                p.rect(x+24,y+22,4,10,PINK);
                for(int j=0;j<4;j++) p.rect(x,y+3+j*7,6,2,MUTED);
            }
            case 5 -> {
                p.box(x,y,35,28,INK,WHITE);
                for(int j=0;j<4;j++) p.rect(x+5+j%2*13,y+4+j/2*11,12,10,new int[]{PINK,GOLD,MINT,BLUE}[j]);
            }
        }
    }

    private void window(Pixel p) {
        boolean small=g.app==PAINT;
        int x=small?104:14,y=small?40:30,w=g.split()?411:W-2*x;
        String title=switch(g.app) {
            case MAIL, CHAT_LOG -> "ПОЧТА   /   ЕВА ЛЕЙН";
            case BOARD -> "ДОСКА РАССЛЕДОВАНИЯ   /   УЛИКИ  "+g.story.count();
            case NOTES -> "ДОСКА РАССЛЕДОВАНИЯ   /   ВЫВОДЫ";
            case FILES -> "ДОСЬЕ   /   СОБРАННЫЕ МАТЕРИАЛЫ";
            case READ -> "ДОКУМЕНТ   /   "+String.format("%02d",g.document+1);
            case PAINT -> "PIXEL LAB";
            case BOOK -> "БЛОКНОТ ДЕЙСТВИЙ   /   НОА РИД";
            case FINALE -> "АКТ I   /   ДЕЛО 17";
            default -> g.story.step.goal;
        };
        p.rect(x+3,y+3,w,321-y,INK);
        p.box(x,y,w,321-y,PANEL,EDGE);
        p.rect(x+1,y+1,w-2,25,SOFT);
        p.rect(x+1,y+1,4,25,GOLD);
        p.fit(title,x+15,y+9,w-49,WHITE,false);
        int right=x+w-27;
        p.rect(right,y+4,20,18,g.over(right,y+4,20,18)?PINK:EDGE);
        p.text("X",right+8,y+10,WHITE);
        g.clickArea(right,y+4,20,18,g::back);
    }

    private void mail(Pixel p) {
        switch(g.story.step) {
            case ORDER -> document(p,0,"ПРИНЯТЬ ЗАКАЗ",g::next);
            case ALERT -> document(p,11,"СВЕРИТЬ ОПИСИ",g::next);
            case ANSWER -> conversation(p);
            default -> {
                p.text("ВХОДЯЩИЕ",36,78,GOLD,2);
                g.row(p,36,120,560,26,"23:12   Ева Лейн     Мой брат пропал",false,()->g.read(0));
                if(g.story.has(11))
                    g.row(p,36,152,560,26,"23:47   Ева Лейн     Ты уже нашёл архив?",false,()->g.read(11));
                if(g.story.step==END) {
                    if(g.story.question>=0) g.row(p,36,184,560,26,"23:49   Рид          Открыть переписку",false,()->g.open(CHAT_LOG));
                    else g.row(p,36,184,560,26,"23:49   Рид          "+OPENING[g.story.reply],false,()->g.open(FINALE));
                }
                g.button(p,36,272,169,"К ТЕКУЩЕЙ ЦЕЛИ",GOLD,g::objective);
            }
        }
    }

    private void document(Pixel p,int id,String label,Runnable action) {
        Story.Clue c=CLUES[id];
        p.text(c.title(),36,76,GOLD,2);
        p.text(c.detail(),450,81,MUTED);
        p.rect(36,105,562,1,EDGE);
        p.wrap(c.body(),36,123,91,14,WHITE);
        g.button(p,36,280,174,label,GOLD,action);
        if(g.app==READ) {
            g.button(p,225,280,161,"К ТЕКУЩЕЙ ЦЕЛИ",BLUE,g::objective);
            if(g.story.step!=MESSAGE && g.story.step!=ALERT && g.story.step!=ANSWER && g.story.step!=END)
                g.button(p,402,280,182,"Рядом с заданием",MINT,()->{
                    g.reader.show(id);
                    g.objective();
                });
        }
    }

    private void files(Pixel p) {
        p.text("Выберите документ. Улики сохраняются автоматически.",34,76,MUTED);
        for(int i=0;i<g.story.count();i++) {
            int id=i;
            g.row(p,34+i%2*291,100+i/2*33,277,28,
                String.format("%02d  ",i+1)+CLUES[i].title()+"  /  "+CLUES[i].detail(),false,()->g.read(id));
        }
    }

    private void notes(Pixel p) {
        int y=74;
        for(int i=0;i<Board.LINKS.length;i++) if(g.story.linked[i]) {
            Board.Link l=Board.LINKS[i];
            p.text(String.format("%02d + %02d",l.a()+1,l.b()+1),33,y,GOLD);
            p.fit(l.correct(),100,y,499,WHITE,false);
            y+=24;
        }
        if(y==74) p.text("Здесь появятся подтверждённые выводы.",33,78,MUTED);
        g.button(p,33,279,145,"К КАРТОЧКАМ",GOLD,g::back);
    }

    private void message(Pixel p,int y,boolean reed,String line) {
        int x=reed?67:33;
        p.rect(x,y,539,24,reed?0x204849:SOFT);
        p.text(reed?"РИД":"ЕВА ?",x+8,y+8,reed?MINT:GOLD);
        p.fit(line,x+55,y+8,476,WHITE,false);
    }

    private void conversation(Pixel p) {
        Story s=g.story;
        message(p,63,false,"Ты уже нашёл архив? Вышли его сюда. И больше не звони.");
        String[] options=OPENING;
        if(s.question>=0) {
            message(p,90,true,OPENING[s.question]);
            message(p,117,false,FIRST_REPLY[s.question]);
            options=QUESTIONS[s.question];
        }
        if(s.followUp>=0) {
            message(p,144,true,QUESTIONS[s.question][s.followUp]);
            message(p,171,false,RESPONSES[s.question][s.followUp]);
            options=REPLIES;
        }
        if(s.step==END) {
            message(p,198,true,REPLIES[s.reply]);
            g.button(p,35,271,174,"К итогам",GOLD,()->g.open(FINALE));
            return;
        }
        p.text("Сверить",35,216,MUTED);
        g.row(p,96,209,127,22,"01   Письмо Евы",false,()->g.read(0));
        g.row(p,231,209,139,22,"10   Семейное фото",false,()->g.read(9));
        p.fit("Файл остаётся у Рида",390,216,210,MINT,false);
        for(int i=0;i<2;i++) {
            int pick=i;
            g.button(p,35,242+i*32,565,options[i],GOLD,()->{
                if(s.question<0) s.question=pick;
                else if(s.followUp<0) s.followUp=pick;
                else {s.reply=pick;g.next();return;}
                g.buttons.clear();
                g.sound.mail();
                g.save();
            });
        }
    }

    private void finale(Pixel p) {
        Story s=g.story;
        p.text("НЕИЗВЕСТНЫЙ ОТПРАВИТЕЛЬ",36,70,GOLD,2);
        String clue="Я решил проверить, кто был по ту сторону экрана.";
        if(s.question==0) clue=s.followUp==0?"Съёмки были в пятницу. А в детстве вокзал пах апельсинами.":"На обороте снимка написано, что дети ждали отца.";
        if(s.question==1) clue=s.followUp==0?"Кто-то знает время приёма F6 и утверждает, что держит вторую страницу.":"Я не называл ни сервер, ни время доставки. Откуда они это знают?";
        p.fit(clue,36,104,565,MINT,false);
        p.fit(s.question<0?"Файл остался у меня.":s.reply==0?"Стоило мне упомянуть звонок, как переписка оборвалась.":"Я выиграл время. В ответ пришло одно слово. «Жду».",36,124,565,WHITE,false);
        p.wrap("Я набрал номер из справочника. Ева сняла трубку.\n«Под часами, мистер Рид. Папа нёс нам сетку апельсинов. А почему вы спрашиваете? Я писала вам только один раз».\nМарк ушёл в укрытие. В майской описи моя подпись совпадает с январской до последней кляксы. Похоже, её скопировали. Кто это сделал, мы пока не знаем.\nЯ убрал копию в сейф. Утром мы с Евой идём в хранилище за оригиналом.",36,148,92,14,WHITE);
        g.button(p,36,283,161,"ВЕРНУТЬСЯ В ДЕЛО",BLUE,g::back);
        g.button(p,212,283,156,"ЗАКОНЧИТЬ АКТ",GOLD,g::finish);
        p.fit("КОНЕЦ ПЕРВОГО АКТА",449,292,156,GOLD,false);
    }
}
