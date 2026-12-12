package packet;

import static packet.Game.App.*;
import static packet.Game.Scene.*;
import static packet.Pixel.*;

class Desktop {
    private final Game game;
    private static final Game.App[] APPS={CHAT,HACK,FILES,TRASH};
    private static final String[] NAMES={"МЕССЕНДЖЕР","HACK ME","ФАЙЛЫ","КОРЗИНА"};
    private static final int[] COLORS={MINT,PINK,GOLD,BLUE};
    private static final String[] TASKS={"СИГНАЛ","АРХИВ","КАДР"};
    private static final Game.App[] LEVELS={SNAKE,LASER,FRAME};

    Desktop(Game game) {this.game=game;}

    void draw(Pixel p) {
        p.draw(game.art.city.image,0,0);
        p.rect(0,0,W,21,INK);
        p.rect(9,6,9,9,MINT);
        p.rect(12,9,3,3,INK);
        p.text("NIGHT OS",25,7,WHITE);
        p.text("СЕТЬ",532,7,MINT);
        for(int i=0;i<4;i++) p.rect(563+i*4,13-i*2,2,i*2+2,MINT);
        p.text("02:13",594,7,WHITE);
        for(int i=0;i<4;i++) icon(p,i);
        p.rect(0,338,W,22,INK);
        p.text("ЗАДАЧА",12,346,MINT);
        String objective=!game.accepted?"ПРОЧИТАЙ СООБЩЕНИЕ":
                game.completed<3?"HACK ME  /  "+TASKS[game.completed]:
                game.seen?"ОТПРАВЬ КАДР В МЕССЕНДЖЕРЕ":"ОТКРОЙ КАДР В ФАЙЛАХ";
        p.text(game.scene==REPLY || game.scene==OUTRO?"ПЕРЕДАЧА ЗАВЕРШЕНА":objective,67,346,WHITE);
        if(game.app!=NONE && game.scene==DESKTOP) p.text("ESC  НАЗАД",565,346,MUTED);
        switch(game.app) {
            case NONE -> {
                if(!game.accepted) {
                    p.box(379,274,244,48,PANEL,MINT);
                    p.text("НОВОЕ СООБЩЕНИЕ",393,284,MINT);
                    p.text("ZERO  /  ЕСТЬ МИНУТА?",393,302,WHITE);
                    p.text(">",604,294,MINT);
                    game.clickArea(379,274,244,48,()->game.open(CHAT));
                }
            }
            case CHAT -> chat(p);
            case HACK -> hack(p);
            case FILES -> files(p);
            case PHOTO -> photo(p);
            case TRASH -> trash(p);
            case SNAKE,LASER,FRAME -> level(p);
        }
    }

    private void icon(Pixel p,int i) {
        int y=40+i*73;
        Game.App app=APPS[i];
        if(game.over(6,y-5,83,60) || game.app==app) p.tint(6,y-5,83,60,BLUE,75);
        game.clickArea(6,y-5,83,60,()->game.open(app));
        int c=COLORS[i];
        p.rect(33,y+5,33,29,INK);
        switch(i) {
            case 0 -> {
                p.rect(30,y+1,33,27,c);
                p.rect(35,y+26,6,6,c);
                for(int j=0;j<3;j++) p.rect(37+j*8,y+13,4,4,INK);
                if(!game.accepted) {
                    p.oval(55,y-5,14,14,PINK);
                    p.text("1",60,y-2,INK);
                }
            }
            case 1 -> {
                p.box(30,y,35,30,INK,c);
                p.rect(30,y,35,5,c);
                p.text(">_",36,y+10,c,2);
            }
            case 2 -> {
                p.rect(30,y+1,15,7,0xdb865d);
                p.rect(30,y+5,35,25,0xdb865d);
                p.rect(33,y+8,29,13,WHITE);
                p.rect(30,y+12,35,18,c);
                p.rect(52,y+16,9,3,INK);
            }
            case 3 -> {
                p.rect(35,y+6,25,25,c);
                p.rect(32,y+2,31,4,WHITE);
                p.rect(42,y-1,10,3,c);
                for(int j=0;j<3;j++) p.rect(40+j*6,y+11,3,15,0x345071);
            }
        }
        p.center(NAMES[i],48,y+42,INK,1);
        p.center(NAMES[i],47,y+41,WHITE,1);
    }

    private void window(Pixel p,String title,int color) {
        p.tint(111,47,434,280,INK,135);
        p.box(104,40,432,278,PANEL,EDGE);
        p.rect(105,41,430,26,SOFT);
        p.rect(105,41,4,26,color);
        p.text(title,119,51,WHITE);
        if(game.scene==DESKTOP) {
            p.rect(510,45,19,18,game.over(510,45,19,18)?PINK:EDGE);
            p.text("X",517,51,WHITE);
            game.clickArea(510,45,19,18,()->game.open(NONE));
        }
    }

    private void chat(Pixel p) {
        window(p,"МЕССЕНДЖЕР  /  ZERO",MINT);
        boolean sent=game.scene==REPLY || game.scene==OUTRO || game.scene==CREDITS;
        boolean blocked=sent && (game.scene!=REPLY || game.age>=3.3);
        p.rect(119,85,32,32,SOFT);
        p.text("Z",128,91,blocked?MUTED:MINT,3);
        p.text("ZERO",163,85,WHITE,2);
        p.text(blocked?"НЕ В СЕТИ":"В СЕТИ",163,106,blocked?MUTED:MINT);
        p.rect(119,129,344,52,SOFT);
        p.text("ЕСТЬ МИНУТА? КАМЕРА НА СТАНЦИИ 07 УПАЛА.",130,139,WHITE);
        p.text("ОСТАЛСЯ ОДИН БИТЫЙ КАДР. ВОССТАНОВИ ЕГО",130,153,WHITE);
        p.text("И ПРИШЛИ МНЕ. ЗАПЛАЧУ СРАЗУ.",130,167,WHITE);
        if(!game.accepted) {
            p.text("ПРИНЯТЬ ЗАКАЗ?",119,227,MUTED);
            game.button(p,119,268,129,"ПРИНЯТЬ",MINT,game::accept);
            game.button(p,262,268,128,"ОТКАЗАТЬСЯ",PINK,game::decline);
        } else if(sent) {
            p.rect(334,192,185,26,0x215059);
            p.text("ОТПРАВЛЕНО  /  CAM07.PNG",345,202,MINT);
            if(game.age>1.3 || blocked) {
                p.rect(119,229,299,27,SOFT);
                p.text("ОТЛИЧНО. МОЛОДЕЦ. ДАЛЬШЕ МЫ САМИ.",130,239,WHITE);
            }
            if(blocked) p.center("ZERO ДОБАВИЛ ВАС В ЧЁРНЫЙ СПИСОК",320,282,PINK,1);
            else if(game.age<1.3) p.text("ZERO ПЕЧАТАЕТ...",119,237,MUTED);
        } else {
            p.rect(299,195,220,28,0x215059);
            p.text("БЕРУСЬ. СКИНУ, КАК БУДЕТ ГОТОВО.",307,206,MINT);
            if(game.seen) game.button(p,315,267,204,"ОТПРАВИТЬ CAM07.PNG  >",MINT,game::send);
            else if(game.completed==3) game.button(p,315,267,204,"ОТКРЫТЬ ФАЙЛЫ",GOLD,()->game.open(FILES));
            else game.button(p,315,267,204,"ЗАПУСТИТЬ HACK ME  >",MINT,()->game.open(HACK));
        }
    }

    private void hack(Pixel p) {
        window(p,"HACK ME  /  ВОССТАНОВЛЕНИЕ",PINK);
        p.text("CAM07.RAW",123,85,WHITE,2);
        p.text("ЭТАПЫ  "+game.completed+"/3",446,91,MUTED);
        String[] subtitle={"СОБЕРИ ПЯТЬ ПАКЕТОВ","НАПРАВЬ ЛУЧ В ПРИЁМНИК","СОБЕРИ СНИМОК КАМЕРЫ"};
        for(int i=0;i<3;i++) {
            int y=117+i*51;
            boolean ready=game.accepted && game.completed==i;
            boolean done=game.completed>i;
            int color=done?MINT:ready?PINK:MUTED;
            p.box(122,y,396,44,ready && game.over(122,y,396,44)?EDGE:SOFT,ready?color:SOFT);
            p.text("0"+(i+1),132,y+15,color,2);
            p.text(TASKS[i],172,y+10,WHITE);
            p.text(subtitle[i],172,y+26,MUTED);
            p.text(done?"ГОТОВО":ready?"ЗАПУСК  >":"ЗАКРЫТО",449,y+18,color);
            Game.App level=LEVELS[i];
            if(ready) game.clickArea(122,y,396,44,()->game.open(level));
        }
        if(!game.accepted) game.button(p,122,280,214,"ПРИНЯТЬ ЗАКАЗ В ЧАТЕ  >",MINT,()->game.open(CHAT));
        else if(game.completed==3) game.button(p,122,280,214,"ПЕРЕЙТИ В ФАЙЛЫ  >",MINT,()->game.open(FILES));
        else p.text("ВЫБЕРИ ДОСТУПНЫЙ ЭТАП",123,286,MUTED);
    }

    private void level(Pixel p) {
        window(p,"HACK ME  /  "+TASKS[game.completed],PINK);
        p.text("< К ЭТАПАМ",122,83,MINT);
        game.clickArea(115,72,86,24,()->game.open(HACK));
        String hint;
        switch(game.app) {
            case SNAKE -> {
                game.snake.draw(p,game.time);
                if(game.snake.started && !game.snake.running && game.snake.score<5) {
                    p.center("ПАУЗА",320,83,GOLD,1);
                    hint="ПРОБЕЛ ИЛИ КЛИК ПО ПОЛЮ - ПРОДОЛЖИТЬ";
                } else hint="СТРЕЛКИ / WASD - ХОД     ПРОБЕЛ - ПАУЗА";
            }
            case LASER -> {
                game.laser.draw(p,game.mx,game.my);
                hint="ПОВОРАЧИВАЙ ЗЕРКАЛА КЛИКОМ. СОЕДИНИ IN И OUT.";
            }
            default -> {
                game.puzzle.draw(p,game.art.photo.image,game.mx,game.my);
                hint="ПЕРЕТАЩИ ФРАГМЕНТ НА ДРУГОЙ, ЧТОБЫ ПОМЕНЯТЬ ИХ.";
            }
        }
        p.center(hint,320,294,MUTED,1);
    }

    private void files(Pixel p) {
        window(p,"ФАЙЛЫ  /  ЗАГРУЗКИ",GOLD);
        p.text("СТАНЦИЯ 07",127,98,WHITE,2);
        p.rect(126,133,389,39,SOFT);
        p.text("CAM07.RAW",139,149,WHITE);
        p.text("ПОВРЕЖДЁН",441,149,PINK);
        if(game.completed==3) {
            p.box(126,182,389,39,game.over(126,182,389,39)?EDGE:SOFT,MINT);
            p.text("CAM07.PNG",139,198,MINT);
            p.text("ОТКРЫТЬ  >",438,198,MINT);
            game.clickArea(126,182,389,39,()->game.open(PHOTO));
        } else {
            p.text("ФАЙЛ НЕ УДАЁТСЯ ПРОЧИТАТЬ.",127,193,MUTED);
            game.button(p,127,254,182,game.accepted?"ОТКРЫТЬ HACK ME":"ОТКРЫТЬ ЧАТ",GOLD,
                    ()->game.open(game.accepted?HACK:CHAT));
        }
    }

    private void photo(Pixel p) {
        window(p,"ПРОСМОТР  /  CAM07.PNG",GOLD);
        p.g.drawImage(game.art.photo.image,170,79,470,235,0,0,300,156,null);
        p.center("МОЯ КУРТКА... НО Я ТАМ НИКОГДА НЕ БЫЛ.",320,249,WHITE,1);
        game.button(p,229,276,182,"ВЕРНУТЬСЯ В ЧАТ  >",MINT,()->game.open(CHAT));
    }

    private void trash(Pixel p) {
        window(p,"КОРЗИНА  /  ЗАМЕТКА.TXT",BLUE);
        p.text("ЧЕРНОВИК",129,104,WHITE,2);
        p.text("ЕСЛИ ZERO СНОВА НАПИШЕТ, ЗАКРОЙ ЧАТ.",129,156,GOLD);
        p.text("ОН ОБЕЩАЛ УДАЛИТЬ ЗАПИСЬ.",129,182,WHITE);
        p.text("ПОХОЖЕ, Я УЖЕ ОДНАЖДЫ ЕМУ ПОВЕРИЛ.",129,198,WHITE);
        p.text("УДАЛЕНО ВЧЕРА В 02:13",129,272,MUTED);
    }
}
