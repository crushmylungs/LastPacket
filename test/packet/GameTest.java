package packet;

import java.awt.Point;
import static java.awt.event.KeyEvent.*;
import static packet.Game.App.*;
import static packet.Game.Scene.*;

public class GameTest {
    private final Game game=new Game();
    private final Pixel screen=new Pixel();
    private final int fps;

    GameTest(int fps) {this.fps=fps;}

    private static void check(boolean ok,String message) {
        if(!ok) throw new AssertionError(message);
    }

    private void waitFor(double seconds) {
        int frames=(int)Math.ceil(seconds*fps);
        for(int i=0;i<frames;i++) game.update(seconds/frames);
        game.render(screen);
    }

    private void click(int x,int y) {
        game.mx=x;
        game.my=y;
        game.render(screen);
        game.mouse(true);
        game.mouse(false);
    }

    private void drag(int from,int to) {
        game.render(screen);
        game.mx=205+from%3*102;
        game.my=137+from/3*80;
        game.mouse(true);
        game.mx=205+to%3*102;
        game.my=137+to/3*80;
        game.mouse(false);
    }

    // У головы белый угол, у остальных клеток другой цвет.
    private Point head(Snake snake) {
        snake.draw(screen,0);
        for(int y=0;y<9;y++) for(int x=0;x<16;x++)
            if((screen.image.getRGB(162+x*20,101+y*20)&0xffffff)==Pixel.WHITE)
                return new Point(x,y);
        throw new AssertionError("Голова змейки пропала");
    }

    private void timing() {
        Snake s=new Snake();
        s.key(VK_SPACE);
        for(int i=0;i<fps*2;i++) s.update(1.0/fps);
        check(head(s).equals(new Point(15,4)),"Скорость при "+fps+" FPS");
        s=new Snake();
        s.key(VK_UP);
        s.key(VK_LEFT);
        s.update(0.21);
        check(head(s).equals(new Point(5,3)),"Первый поворот");
        s.update(0.21);
        check(head(s).equals(new Point(4,3)),"Второй поворот");
        s.key(VK_RIGHT);
        s.update(0.21);
        check(head(s).equals(new Point(3,3)),"Запрет разворота");
    }

    // Маршрут проходит через все 144 клетки независимо от выпадения пакетов.
    private void collectPackets() {
        Point cell=head(game.snake);
        for(int i=0;i<720 && game.snake.score<5;i++) {
            int x=cell.x,y=cell.y;
            int key;
            if(y==0 && x>0) key=VK_LEFT;
            else if(x==0 && y<8) key=VK_DOWN;
            else if((x==15 && y>0) || (x%2==1 && y>1)) key=VK_UP;
            else if(x%2==0 && y<8) key=VK_DOWN;
            else key=VK_RIGHT;
            game.key(key);
            Point before=cell;
            for(int frame=0;frame<=fps/4 && before.equals(cell);frame++) {
                game.update(1.0/fps);
                cell=head(game.snake);
            }
            check(!game.snake.crashed && !cell.equals(before),"Сбой движения у "+before);
        }
        check(game.snake.score==5,"Не собраны пакеты");
    }

    private void apps() {
        click(46,125);
        click(234,119);
        check(game.app==HACK && !game.accepted,"Ранний запуск");
        for(var stage:Game.STAGES) {
            game.open(stage.app);
            check(game.app==HACK,"Ранний доступ к "+stage.title);
        }
        click(46,205);
        click(200,201);
        check(game.app==FILES && !game.seen,"Файл до заказа");
        click(592,53);
        check(game.app==EDITOR,"Открытие редактора");
        game.key(VK_A,false,true);
        "if True:".chars().forEach(game::typed);
        game.key(VK_ENTER);
        "print('OK')".chars().forEach(game::typed);
        String code="if True:\n    print('OK')";
        check(game.editor.text().equals(code),"Автоотступ");
        game.key(VK_BACK_SPACE);
        game.key(VK_Z,false,true);
        check(game.editor.text().equals(code),"Отмена");
        game.key(VK_A,false,true);
        game.key(VK_C,false,true);
        click(256,83);
        check(game.editor.text().contains("public class"),"Вкладка Java");
        game.key(VK_A,false,true);
        game.key(VK_V,false,true);
        check(game.editor.text().equals(code),"Вставка");
        click(370,83);
        check(game.editor.text().contains("console.log"),"Вкладка JS");
        click(140,83);
        click(590,130);
        check(game.app==PAINT,"Рисование");
        game.render(screen);
        int blank=screen.image.getRGB(190,110);
        game.move(131,110);
        game.mouse(true);
        game.move(285,110);
        game.mouse(false);
        game.render(screen);
        check((screen.image.getRGB(190,110)&0xffffff)==Pixel.MINT,"Непрерывная линия");
        click(480,245);
        game.render(screen);
        check(screen.image.getRGB(190,110)==blank,"Отмена штриха");
        click(592,55);
        check(game.editor.text().equals(code),"Буфер редактора");
    }

    private void play() {
        click(85,233);
        waitFor(7);
        check(game.scene==ROOM && game.room.x==103,"Самопроизвольное движение");
        game.key(VK_E);
        check(game.scene==ROOM,"Компьютер далеко");
        game.key(VK_D);
        waitFor(2.05);
        game.release(VK_D);
        check(Math.abs(game.room.x-402)<2,"Ходьба");
        game.key(VK_E);
        check(game.scene==INTRO,"Вход за стол");
        game.setFocused(false);
        waitFor(6);
        check(game.scene==INTRO,"Вступление должно ждать");
        game.setFocused(true);
        waitFor(1.5);
        apps();
        click(46,52);
        click(318,277);
        waitFor(4);
        check(game.scene==CREDITS && !game.accepted,"Отказ");

        click(255,235);
        click(222,212);
        waitFor(1);
        check(game.scene==ROOM && game.room.x==218,"Подойти к коту");
        click(430,157);
        waitFor(1.45);
        check(game.scene==INTRO,"Клик по монитору");
        game.key(VK_ENTER);
        click(482,295);
        click(175,279);
        check(game.accepted && game.app==HACK,"Приём заказа");
        click(290,190);
        check(game.app==HACK,"Пропуск этапа");
        click(294,119);
        game.key(VK_SPACE);
        waitFor(3);
        check(game.snake.crashed,"Столкновение");
        click(260,143);
        waitFor(1.05);
        check(game.snake.score==1,"Первый пакет");
        game.setFocused(false);
        game.key(VK_SPACE);
        waitFor(4);
        game.setFocused(true);
        waitFor(2);
        check(!game.snake.running && game.snake.score==1,"Пауза при потере фокуса");
        game.key(VK_ESCAPE);
        click(299,119);
        check(!game.snake.running && game.snake.score==1,"Возврат в игру");
        collectPackets();
        waitFor(1.1);
        check(game.completed==1 && game.app==HACK,"Змейка");

        click(290,155);
        check(game.app==ADDRESS,"Адрес");
        game.key(VK_ENTER);
        waitFor(1.1);
        check(game.completed==1,"Неверный IP принят");
        int sum=game.recovery.sum()-1, diff=game.recovery.difference();
        if(fps==30) {
            int[] answer={1,(sum+diff)/2,(sum-diff)/2};
            for(int i=0;i<3;i++) for(int n=0;n<answer[i];n++) click(325+45*i,162);
            click(166,260);
        } else {
            game.typed('1');
            game.typed('0'+(sum+diff)/2);
            game.typed('0'+(sum-diff)/2);
            game.key(VK_ENTER);
        }
        waitFor(1.1);
        check(game.completed==2 && game.app==HACK,"Решение IP");
        click(290,190);
        for(int[] cell:new int[][]{{2,4},{2,1},{5,1},{8,5},{8,2}})
            click(185+cell[0]*30,114+cell[1]*30);
        game.key(VK_ESCAPE);
        waitFor(1.1);
        check(game.completed==3 && game.app==HACK,"Лазер");
        click(290,216);
        click(170,211);
        waitFor(1.1);
        check(game.completed==3 && game.app==CODE,"Неверный код принят");
        click(372,211);
        waitFor(1.1);
        check(game.completed==4 && game.app==HACK,"Фрагмент кода");

        click(290,245);
        game.mx=205;
        game.my=137;
        game.mouse(true);
        check(game.puzzle.dragged==0,"Захват фрагмента");
        game.setFocused(false);
        game.setFocused(true);
        game.mx=315;
        game.mouse(false);
        check(game.puzzle.dragged==-1,"Отмена перетаскивания");
        drag(0,1);
        drag(1,4);
        drag(2,3);
        drag(3,5);
        waitFor(1.1);
        check(game.completed==5 && game.app==FILES,"Пазл");
        click(275,203);
        check(game.seen && game.app==PHOTO,"Просмотр снимка");
        click(301,283);
        click(376,283);
        waitFor(3.8);
        game.setFocused(false);
        waitFor(15);
        check(game.scene==REPLY,"Потерян ответ");
        game.setFocused(true);
        waitFor(6.6);
        check(game.scene==OUTRO,"Финальная сцена");
        waitFor(3);
        check(game.scene==CREDITS && game.accepted,"Финал");
        game.key(VK_ENTER);
        check(game.completed==0 && !game.seen && !game.accepted,"Повтор");
    }

    public static void main(String[] args) {
        for(int fps:new int[]{30,60,144}) {
            GameTest test=new GameTest(fps);
            test.timing();
            test.play();
            System.out.println("OK "+fps+" FPS: room, editor, paint, focus, 5 puzzles, both endings, restart");
        }
    }
}
