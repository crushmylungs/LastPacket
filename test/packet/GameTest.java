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
            && Arrays.equals(s.linked,g.story.linked) && s.reply==g.story.reply,"Сохранение");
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

    private void blocks(int n) {
        check(g.missions.order.size()==n+(g.story.easy?1:3),"Лишние фрагменты");
        click(50,108+20*index(n));
        for(int i=1;i<n;i++) click(50,108+20*index(i));
        click(372,g.split()?238:260);
        check(!g.missions.error.isEmpty(),"Ошибка сборки");
        click(g.split()?277:499,258);
        for(int i=0;i<n;i++) click(50,108+20*index(i));
        reopen();
        check(g.missions.selected.size()==n,"Сохранение сборки");
        click(372,g.split()?238:260);
    }

    private void card(int id) {click(Board.x(id,g.split())+15,Board.y(id)+15);}

    private void link(int i) {
        Board.Link l=Board.LINKS[i];
        card(l.b());
        card(l.a());
        click(g.right()-64,284);
        check(g.board.pair==i,"Не найдена пара "+i);
        int correct=g.board.choices.indexOf(l.correct());
        click(95,154+34*((correct+1)%3));
        check(!g.story.linked[i] && g.board.pair==i,"Ложный вывод");
        click(95,154+34*correct);
        check(g.story.linked[i],"Правильный вывод");
    }

    private void letter(int id) {
        click(58,111+index(2)*25);
        click(251,261);
        check(!g.missions.error.isEmpty(),"Неверный документ");
        click(58,111+index(id)*25);
        click(251,261);
    }

    private void log(int id) {
        click(49,124+index(id)*20);
        click(50,293);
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
        step(NOTE);
        if(side) click(404,10);
        check(g.split()==side,"Письмо рядом");
        blocks(5);
        step(STUB);
        blocks(6);
        step(FIRST);
        card(0);card(2);click(g.right()-64,281);
        check(g.board.pair<0 && g.board.first<0,"Неверная пара");
        link(1);
        restart();
        reopen();
        link(0);
        step(INBOX);letter(0);
        step(RECEIPT);letter(1);
        step(SECOND);link(2);link(3);
        for(Story.Step stage:new Story.Step[]{SESSION,SEND,SERVER}) {
            step(stage);
            log(3);
            check(g.story.step==stage && !g.missions.error.isEmpty(),"Ошибка журнала");
            log(0);
        }
        step(THIRD);link(5);link(4);
        step(TIMELINE);
        click(40,133+index(1)*24);
        click(46,292);
        click(360,135);
        for(int i=0;i<6;i++) click(40,133+index(i)*24);
        click(243,9);
        check(g.app==FILES,"Досье");
        click(58,119);check(g.app==READ,"Документ");g.key(VK_ESCAPE);
        click(150,343);click(59,293);
        for(int i=0;i<3;i++) {
            step(SEARCH);
            letter(0);
            if(i==0) restart();
        }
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
        click(369,116);click(90,292);
        check(!g.missions.error.isEmpty(),"Сравнение");
        for(int id:new int[]{0,2,5,6}) click(369,116+20*id);
        click(90,292);
        step(SIGNATURE);
        click(50+(g.split()?97:146)*index(1),259);
        check(!g.missions.error.isEmpty(),"Неверная подпись");
        click(50+(g.split()?97:146)*index(0),259);
        step(LAST);link(6);link(7);
        step(ANSWER);
        click(104,241+answer*35);
        step(END);
        check(g.app==FINALE && g.story.reply==answer,"Финальный выбор");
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
        click(317,8);
        check(g.app==BOOK,"Блокнот");
        click(529,294);click(77,291);
        check(g.app==CASE && !g.story.easy,"Смена сложности в блокноте");
        click(50,108+20*index(0));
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
            click(60+i/11*304,70+i%11*22);
            check(g.demo.active() && !g.demo.menu && g.story.step==stage,"Показ "+stage);
            g.render(screen);
            if(g.canSplit()) {g.key(VK_TAB);g.render(screen);}
            click(317,8);
            check(g.app==BOOK,"Блокнот на этапе "+stage);
            g.render(screen);
            click(514,293);
            click(62,293);
            if(stage==ORDER) click(91,290);
        }
        click(421,343);
        check(!g.demo.active() && g.story.step==NOTE && g.split(),"Выход из показа");
        check(g.missions.selected.equals(java.util.List.of(0)),"Выбранный блок сохранён");
        check(Arrays.equals(before,Files.readAllBytes(save)),"Демо изменило сохранение");
        for(Board.Link l:Board.LINKS) {
            int a=Board.CELL[l.a()],b=Board.CELL[l.b()];
            check(Math.abs(a/4-b/4)+Math.abs(a%4-b%4)==1,"Связь проходит через другую улику");
        }
        check(Arrays.stream(Board.CELL).distinct().count()==12,"Карточки накладываются");
        System.out.println("OK notebook, split reader, all demo steps, isolated save, board layout");
    }

    public static void main(String[] args) throws Exception {
        new GameTest(60).tools();
        for(int fps:new int[]{30,60,144}) for(int answer=0;answer<2;answer++)
            new GameTest(fps).play(answer);
    }
}
