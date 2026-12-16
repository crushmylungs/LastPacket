package packet;

import java.nio.file.*;
import java.util.Arrays;
import static java.awt.event.KeyEvent.*;
import static packet.Game.App.*;
import static packet.Game.Scene.*;
import static packet.Story.Step.*;

/** Прохождение через обычные кнопки, без чтения или изменения файла игрока. */
public class GameTest {
    private final Pixel screen=new Pixel();
    private final int fps;
    private final Path save;
    private Game g;
    private boolean side;

    GameTest(int fps) throws Exception {
        this.fps=fps;
        save=Files.createTempDirectory("sender-test").resolve("slot.properties");
        g=new Game(save);
    }

    private void check(boolean ok,String what) {
        if(!ok) throw new AssertionError(what+" / "+g.scene+" / "+g.app+" / "+g.story.step);
    }

    private void click(int x,int y) {
        g.move(x,y);
        g.render(screen);
        g.mouse(true);
        g.mouse(false);
    }

    private void time(double seconds) {
        int frames=(int)Math.ceil(seconds*fps);
        for(int i=0;i<frames;i++) g.update(seconds/frames);
        g.render(screen);
    }

    private void begin() {
        g.key(VK_ENTER);
        g.key(VK_D);
        time(.5);
        check(Math.abs(g.room.x-176)<.01,"Скорость ходьбы");
        g.setFocused(false);
        time(.7);
        g.setFocused(true);
        time(.2);
        check(Math.abs(g.room.x-176)<.01,"Потеря фокуса");
        click(431,150);
        time(1.7);
        check(g.scene==IN,"Подход к компьютеру");
        time(1);
        check(g.scene==DESKTOP,"Вход");
        Pixel desk=new Pixel();
        g.render(desk);
        g.key(VK_ESCAPE);
        check(g.scene==OUT,"Выход из компьютера");
        g.render(screen);
        int[] a=desk.image.getRGB(0,0,Pixel.WIDTH,Pixel.HEIGHT,null,0,Pixel.WIDTH);
        int[] b=screen.image.getRGB(0,0,Pixel.WIDTH,Pixel.HEIGHT,null,0,Pixel.WIDTH);
        check(Arrays.equals(a,b),"Первый кадр отдаления");
        time(1.1);
        check(g.scene==ROOM,"Возврат в комнату");
        g.key(VK_E);
        g.key(VK_ENTER);
        check(g.scene==DESKTOP,"Вход с клавиатуры");
    }

    private void step(Story.Step expected) {
        check(g.story.step==expected,"Ожидался этап "+expected);
        boolean intro=g.story.easy && expected!=END && expected!=ALERT;
        check((g.help==0)==intro,"Обучение по сложности");
        if(intro) click(479,292);
        if(g.app==READ) click(86,291);
        g.render(screen);
        for(int i=g.story.count();i<12;i++) check(!g.story.has(i),"Ранняя улика");
    }

    private void reopen() {
        Game.App prev=g.app;
        click(g.split()?409:610,42);
        check(g.app==NONE,"Закрытие окна");
        click(141,345);
        check(g.app==prev,"Возврат к цели");
    }

    private void restart() {
        Story s=g.story;
        g=new Game(save);
        check(s.easy==g.story.easy && s.step==g.story.step && s.count()==g.story.count()
            && Arrays.equals(s.linked,g.story.linked) && s.reply==g.story.reply
            && s.question==g.story.question && s.followUp==g.story.followUp && s.route==g.story.route,"Сохранение");
        g.key(VK_ENTER);
        click(420,153);
        time(3.3);
        click(115,346);
        if(side && g.canSplit()) g.key(VK_TAB);
    }

    private int index(int id) {
        g.render(screen);
        int pos=g.missions.order.indexOf(id);
        check(pos>=0,"Строка "+id);
        return pos;
    }

    private void line(int id,int who) {
        int row=g.missions.selected.size();
        for(int item:g.missions.order) {
            if(item==id) break;
            if(!g.missions.selected.contains(item)) row++;
        }
        click(g.right()-85+who*54,109+row*25);
    }

    private void chat() {
        check(g.missions.order.size()==7,"Фрагменты");
        line(6,0);
        line(1,1);
        line(0,1);
        var order=new java.util.ArrayList<>(g.missions.order);
        for(int i=1;i<=3;i++) {
            click(65,292);
            check(!g.missions.error.isEmpty(),"Ошибка диалога");
            check(order.equals(g.missions.order)==(i<3),"Перемешивание реплик");
            check(g.missions.selected.equals(java.util.List.of(6,1,0)),"Перемешан собранный диалог");
        }
        check(Guide.page(g).move().contains(Story.LINES[0]),"Подсказка по тексту");
        click(g.right()-15,110);
        click(g.right()-39,136);
        check(g.missions.selected.equals(java.util.List.of(0,1)),"Удаление и перестановка");
        line(2,0);line(3,1);line(4,0);
        click(65,292);
        check(g.story.step==CHAT && g.missions.error.contains("автора"),"Ошибка автора");
        click(g.right()-80,110);
        reopen();
        check(g.missions.selected.size()==5,"Переписка сохранена");
        click(65,292);
    }

    private void photo() {
        click(235,193);
        click(168,131);
        click(148,193);
        click(g.right()-60,294);
        check(g.story.step==PHOTO,"Силуэты не заменяют улику");
        reopen();
        click(361,180);
        click(g.right()-60,294);
    }

    private void hints() {
        check(g.board.hint==0,"Заранее показана пара");
        click(101,291);
        check(g.board.hint==1,"Общий намёк");
        click(101,291);
        check(g.board.hint==2,"Подсказка пары");
        click(101,291);
        check(g.board.hint==0,"Скрытие");
    }

    private void card(int id) {click(Board.x(id,g.split())+15,Board.y(id)+15);}

    private void link(int i) {
        Board.Link l=Board.LINKS[i];
        card(l.b());
        card(l.a());
        click(g.right()-64,284);
        check(g.board.pair==i,"Не найдена пара "+i);
        var choices=new java.util.ArrayList<>(g.board.choices);
        for(int attempt=1;attempt<=3;attempt++) {
            click(95,154+34*g.board.choices.indexOf(l.wrong()));
            check(!g.story.linked[i] && g.board.pair==i,"Ложный вывод");
            check(choices.equals(g.board.choices)==(attempt<3),"Перемешивание выводов");
        }
        check(Guide.page(g).move().contains(l.correct()),"Подсказка учитывает открытую пару");
        click(95,154+34*g.board.choices.indexOf(l.correct()));
        check(g.story.linked[i],"Правильный вывод");
    }

    private void route() {
        int[] path={1,2,0,1};
        for(int col=0;col<4;col++) {
            int x=52+col*((g.right()-27)/4);
            for(int i=0;i<3;i++) if(i!=path[col]) {
                click(x,137+i*49);
                check(g.story.route==col,"Ложный переход");
                click(x,137+i*49);
            }
            click(x,137+path[col]*49);
            check(g.story.route==col+1,"Шаг маршрута");
            if(col==1) restart();
        }
        reopen();
        click(104,292);
    }

    private void conversation(int start,int second,int end) {
        click(130,217);
        check(g.app==READ && g.document==0,"Перечитать заказ");
        g.key(VK_ESCAPE);
        click(104,253+32*start);
        check(g.story.question==start && g.story.step==ANSWER,"Первая реплика");
        if(!g.demo.active()) restart();
        click(285,217);
        check(g.app==READ && g.document==9,"Семейный снимок");
        g.key(VK_ESCAPE);
        click(104,253+32*second);
        check(g.story.followUp==second && g.story.step==ANSWER,"Уточнение");
        reopen();
        click(104,253+32*end);
        step(END);
        check(g.app==FINALE && g.story.reply==end,"Финальный выбор");
        g.open(MAIL);
        click(100,195);
        check(g.app==CHAT_LOG,"История переписки");
        click(99,282);
        check(g.app==FINALE,"Возврат к итогам");
    }

    private void play(int answer) {
        side=answer==1;
        if(side) click(141,284);
        check(g.story.easy!=side,"Сложность");
        begin();
        for(Game.App app:new Game.App[]{CASE,BOARD,FILES,FINALE}) g.open(app);
        check(g.app==NONE && g.story.count()==0,"Доступ до принятия");
        click(50,65);
        reopen();
        click(99,290);
        step(CHAT);
        if(side) click(404,10);
        check(g.split()==side,"Письмо рядом");
        chat();
        step(PHOTO);
        photo();
        step(FIRST);hints();
        card(0);card(2);click(g.right()-64,281);
        check(g.board.pair<0 && g.board.first<0,"Неверная пара");
        link(1);
        restart();
        reopen();
        link(0);
        step(INVITE);
        var invites=new java.util.ArrayList<>(g.missions.order);
        for(int attempt=1;attempt<=3;attempt++) {
            click(65,131+32*index(2));
            check(!g.missions.error.isEmpty(),"Пропуск в другую комнату");
            check(invites.equals(g.missions.order)==(attempt<3),"Перемешивание приглашений");
        }
        click(65,131+32*index(0));
        step(SECOND);hints();link(2);link(3);
        step(ROUTE);route();
        step(THIRD);hints();link(5);link(4);
        step(ALBUM);
        click(243,9);
        check(g.app==FILES,"Досье");
        click(58,119);check(g.app==READ,"Документ");g.key(VK_ESCAPE);
        click(150,343);
        int x=g.split()?217:314;
        click(x+50,165);
        click(g.right()-61,292);
        check(g.story.step==ALBUM,"Одной надписи мало");
        reopen();
        click(x+100,223);
        click(g.right()-61,292);
        step(PASSWORD);
        for(int i=0;i<6;i++) g.typed('9');
        g.key(VK_ENTER);
        check(g.story.step==PASSWORD && !g.missions.error.isEmpty(),"Неверный код");
        for(int i=0;i<6;i++) g.key(VK_BACK_SPACE);
        click(g.split()?247:387,237);
        reopen();
        for(char c:"70635".toCharArray()) g.typed(c);
        click(g.split()?264:432,288);
        step(MESSAGE);
        check(!g.story.has(11),"Письмо пришло раньше чтения");
        click(71,292);
        step(ALERT);
        reopen();
        click(71,292);
        step(COMPARE);
        click(369,121);click(90,292);
        check(!g.missions.error.isEmpty(),"Сравнение");
        click(90,121);
        for(int id:new int[]{2,4,5,6}) click(id%2==0?369:85,121+19*id);
        click(90,292);
        click(90,160);
        check(g.story.step==COMPARE && !g.missions.error.isEmpty(),"Преждевременный вывод");
        click(284,291);
        if(side) check(g.reader.id==10,"Источник увольнения сбоку");
        else {check(g.app==READ && g.document==10,"Источник увольнения");g.key(VK_ESCAPE);}
        click(90,290);
        check(g.missions.selected.size()==4,"Отметки сохранились");
        click(90,290);
        click(90,194);
        step(SIGNATURE);
        var dates=new java.util.ArrayList<>(g.missions.order);
        for(int attempt=1;attempt<=3;attempt++) {
            click(50+(g.split()?97:146)*index(1),259);
            check(!g.missions.error.isEmpty(),"Неверная подпись");
            check(dates.equals(g.missions.order)==(attempt<3),"Перемешивание подписей");
        }
        click(50+(g.split()?97:146)*index(0),259);
        step(LAST);hints();link(6);link(7);
        step(ANSWER);
        conversation(answer,answer,answer);
        click(255,296);
        check(g.scene==THANKS && g.story.step==END,"Финальный экран");
        if(answer==0) click(103,252);
        else g.key(VK_ENTER);
        check(g.scene==TITLE && g.story.step==END,"Возврат в меню");
        restart();
        check(g.app==FINALE && g.story.count()==12,"Загрузка эпилога");
        click(202,11);click(516,70);
        check(g.app==NOTES,"Выводы");
        g.key(VK_ESCAPE);
        check(g.app==BOARD,"Возврат на доску");
        g.key(VK_ESCAPE);g.key(VK_ESCAPE);time(1.1);g.key(VK_ESCAPE);
        click(210,247);click(172,262);
        check(g.story.step==END,"Отмена перезапуска");
        click(210,247);click(69,260);
        check(g.scene==ROOM && g.story.step==ORDER && g.story.count()==0,"Новая игра");
        System.out.println("OK "+fps+" FPS, reply "+answer+", story, retries, save and zoom");
    }

    private void tools() throws Exception {
        begin();
        click(47,64);click(90,290);
        check(g.help==0,"Вводная карточка");
        click(317,8);
        check(g.app==CASE,"Клик прошёл сквозь помощь");
        g.key(VK_ESCAPE);
        click(317,8);
        check(g.app==BOOK,"Блокнот");
        click(529,294);click(77,291);
        check(g.app==CASE && !g.story.easy,"Смена сложности в блокноте");
        line(0,0);
        g.key(VK_TAB);
        click(576,295);
        check(g.split() && g.reader.page==1,"Вторая страница");
        click(245,10);click(61,113);click(457,292);
        check(g.app==CASE && g.split() && g.reader.id==0 && g.reader.page==0,"Закрепить из досье");
        byte[] before=Files.readAllBytes(save);
        for(Story.Step stage:Story.Step.values()) {
            g.key(VK_D,true,true);
            check(g.demo.menu,"Скрытое меню");
            int i=stage.ordinal();
            click(60+i/9*304,70+i%9*27);
            check(g.demo.active() && !g.demo.menu && g.story.step==stage,"Показ "+stage);
            g.render(screen);
            if(g.canSplit()) {g.key(VK_TAB);g.render(screen);}
            if(stage!=END) {
                click(355,345);
                check(g.help==0,"Открыть помощь");
                Guide.Page page=Guide.page(g);
                check(screen.lines(page.thought(),456).size()<=2 && screen.lines(page.controls(),456).size()<=3,"Высота обучения");
                for(String hint:new String[]{page.hint(),page.detail(),page.move()})
                    check(!hint.isBlank() && screen.lines(hint,444).size()<=3,"Высота подсказки");
                for(int level=1;level<=3;level++) {
                    click(140+(level-1)*108,294);
                    check(g.help==level,"Подсказка "+level);
                    g.render(screen);
                }
                g.typed('5');g.key(VK_TAB);
                check(g.missions.code.isEmpty() && g.split()==g.canSplit(),"Ввод под карточкой");
                g.key(VK_H);
                check(g.help<0,"Скрыть помощь");
                g.key(VK_H);click(348,294);
                check(g.help==3,"Я застрял");
                g.key(VK_ENTER);
            }
            click(317,8);
            check(g.app==BOOK,"Блокнот на этапе "+stage);
            g.render(screen);
            click(514,293);
            click(62,293);
            if(stage==ORDER) click(91,290);
        }
        for(int first=0;first<2;first++) for(int second=0;second<2;second++) for(int end=0;end<2;end++) {
            g.demo.show(g,ANSWER);
            conversation(first,second,end);
        }
        click(265,295);
        check(g.scene==THANKS,"Завершение показа");
        g.key(VK_ESCAPE);
        check(!g.demo.active() && g.story.step==CHAT && g.split(),"Выход из показа");
        check(g.missions.selected.equals(java.util.List.of(0)),"Выбранная реплика сохранена");
        check(Arrays.equals(before,Files.readAllBytes(save)),"Демо изменило сохранение");
        for(Board.Link l:Board.LINKS) {
            int a=Board.CELL[l.a()],b=Board.CELL[l.b()];
            check(Math.abs(a/4-b/4)+Math.abs(a%4-b%4)==1,"Связь проходит через другую улику");
        }
        check(Arrays.stream(Board.CELL).distinct().count()==12,"Карточки накладываются");
        System.out.println("OK notebook, split reader, all demo steps, isolated save, board layout");
    }

    private void migration() throws Exception {
        String[] old={"NOTE","STUB","INBOX","RECEIPT","SECOND","SESSION","SEND","SERVER","TIMELINE","SEARCH","END"};
        Story.Step[] now={CHAT,PHOTO,INVITE,INVITE,SECOND,ROUTE,ROUTE,ROUTE,ALBUM,ALBUM,END};
        for(int i=0;i<old.length;i++) {
            Files.writeString(save,"step="+old[i]+"\nfound=1\nlink2=true\neasy=false\nmusic=false\neffects=false\nreply=1");
            g=new Game(save);
            check(!g.storage.failed && g.story.step==now[i] && !g.story.easy && !g.sound.effects && !g.sound.music,"Старое сохранение "+old[i]);
            if(old[i].equals("SECOND")) check(g.story.linked[2] && !g.story.linked[3],"Частичный прогресс");
            if(old[i].equals("SERVER")) check(g.story.has(5),"Улика о сеансе");
            g.scene(DESKTOP);g.objective();g.render(screen);
            g.save();
            check(Files.readString(save.resolveSibling("slot.properties.bak")).startsWith("step=NOTE"),"Резервная копия");
            restart();
        }
        System.out.println("OK legacy stages, links, settings and reload");
    }

    public static void main(String[] args) throws Exception {
        new GameTest(60).migration();
        new GameTest(60).tools();
        for(int fps:new int[]{30,60,144}) for(int answer=0;answer<2;answer++)
            new GameTest(fps).play(answer);
    }
}
