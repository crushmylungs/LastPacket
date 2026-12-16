package packet;

import java.awt.geom.AffineTransform;
import java.nio.file.Path;
import java.util.ArrayList;
import static java.awt.event.KeyEvent.*;
import static packet.Pixel.*;
import static packet.Art.*;
import static packet.Story.Step.*;
import static packet.Game.App.*;
import static packet.Game.Scene.*;

class Game {
    enum Scene { TITLE, ROOM, IN, DESKTOP, OUT, THANKS }
    enum App { NONE, MAIL, CASE, BOARD, NOTES, FILES, READ, BOOK, PAINT, CHAT_LOG, FINALE }
    record Button(int x,int y,int w,int h,Runnable action) {}

    final Art art=new Art();
    final Sound sound=new Sound();
    final Save storage;
    final Desktop desktop=new Desktop(this);
    final Demo demo=new Demo();
    final Reader reader=new Reader();
    final Paint paint=new Paint();
    Board board=new Board();
    final ArrayList<Button> buttons=new ArrayList<>();
    private final Pixel roomFrame=new Pixel(),monitor=new Pixel();
    Room room=new Room();
    Missions missions=new Missions();
    Story story;
    Scene scene=TITLE;
    App app=NONE,returnTo=NONE;
    int mx,my,document;
    int help=-1; // Закрыто, вводная карточка (0) или подсказка (1–3).
    boolean quit,confirm,focused=true;
    double time,age;

    Game() {
        this(Path.of(System.getProperty("user.home"),".unknown-sender.properties"));
        sound.start();
    }

    Game(Path path) {
        storage=new Save(path);
        story=storage.load(sound);
    }

    void save() {
        if(!demo.active()) storage.write(story,sound);
    }

    void difficulty(Pixel p,int x,int y) {
        button(p,x,y,120,story.easy?"Новичок   ⇄":"Детектив   ⇄",story.easy?MINT:GOLD,()->{
            story.easy=!story.easy;
            save();
        });
    }

    boolean canSplit() {
        return story.count()>0 && (app==BOARD || app==CASE && story.step!=MESSAGE);
    }

    boolean split() {return canSplit() && reader.id>=0;}
    int right() {return split()?411:605;}

    void scene(Scene next) {
        scene=next;
        age=0;
        buttons.clear();
        room.stop();
    }

    void start(boolean reset) {
        if(reset) {
            boolean easy=story.easy;
            story=new Story();
            story.easy=easy;
            reader.close();
            missions=new Missions();
            board.clear();
            room=new Room();
            save();
        }
        confirm=false;
        open(NONE);
        scene(ROOM);
    }

    void sit() {scene(IN);}

    void setFocused(boolean value) {
        focused=value;
        sound.background(value);
        if(!focused) {room.stop();paint.release();}
    }

    void open(App next) {
        if(story.step==ORDER && next!=NONE && next!=MAIL && next!=BOOK && next!=PAINT) return;
        if(next==FINALE && story.step!=END) return;
        if(next==CASE) next=goalApp();
        paint.release();
        help=-1;
        app=next;
        buttons.clear();
    }

    void read(int id) {
        if(!story.has(id)) return;
        if(split()) {
            reader.show(id);
            return;
        }
        document=id;
        returnTo=app;
        open(READ);
    }

    private App goalApp() {
        if(story.boardStep()) return BOARD;
        return switch(story.step) {
            case ORDER,ALERT,ANSWER -> MAIL;
            case END -> FINALE;
            default -> CASE;
        };
    }

    void objective() {open(goalApp());}

    // Каждый решённый шаг даёт документ или новую задачу.
    void next() {
        int before=story.count();
        story.advance();
        save();
        board.clear();
        if(story.step==ALERT) sound.mail();
        else sound.success();
        objective();
        // Письма и запись Марка игрок уже прочёл в соответствующем окне.
        boolean alreadyRead=story.step==CHAT || story.step==ALERT || story.step==COMPARE;
        if(story.count()>before && !alreadyRead) read(story.count()-1);
        if(story.easy && story.step!=END && story.step!=ALERT) help=0;
    }

    void showHelp(int level) {
        help=level;
        buttons.clear();
    }

    void finish() {
        open(NONE);
        scene(THANKS);
    }

    void back() {
        switch(scene) {
            case TITLE -> {if(confirm) confirm=false;else quit=true;}
            case ROOM, THANKS -> {
                if(demo.active()) demo.leave(this);
                else scene(TITLE);
            }
            case IN -> scene(DESKTOP);
            case OUT -> scene(ROOM);
            case DESKTOP -> {
                if(app==NONE && demo.active()) demo.leave(this);
                else if(app==NONE) scene(OUT);
                else if(app==READ) open(returnTo);
                else if(app==NOTES) open(BOARD);
                else {board.clear();open(NONE);}
            }
        }
    }

    void update(double dt) {
        if(!focused || demo.menu) return;
        time+=dt;
        age+=dt;
        if(scene==ROOM) room.update(dt,this);
        else if(scene==IN && age>=1) {
            scene(DESKTOP);
            if(story.step==ORDER || story.step==ALERT) sound.mail();
        } else if(scene==OUT && age>=1) scene(ROOM);
    }

    boolean over(int x,int y,int w,int h) {
        return mx>=x && mx<x+w && my>=y && my<y+h;
    }

    void clickArea(int x,int y,int w,int h,Runnable action) {
        buttons.add(new Button(x,y,w,h,action));
    }

    void button(Pixel p,int x,int y,int w,String label,int color,Runnable action) {
        boolean hot=over(x,y,w,24);
        p.rect(x+2,y+2,w,24,INK);
        p.rect(x,y,w,24,hot?WHITE:color);
        p.fit(label,x+5,y+8,w-10,INK,true);
        clickArea(x,y,w,24,action);
    }

    void row(Pixel p,int x,int y,int w,int h,String label,boolean active,Runnable action) {
        p.rect(x,y,w,h,active?GOLD:over(x,y,w,h)?EDGE:SOFT);
        p.fit(label,x+8,y+(h-8)/2,w-16,active?INK:WHITE,false);
        clickArea(x,y,w,h,action);
    }

    void release(int key) {room.held.remove(key);}

    void typed(int ch) {
        if(!focused || demo.menu || help>=0 || scene!=DESKTOP) return;
        if(app==CASE && story.step==PASSWORD && ch>='0' && ch<='9') missions.digit(ch-'0');
    }

    void move(int x,int y) {
        mx=x; my=y;
        if(focused && scene==DESKTOP && app==PAINT) paint.drag(x,y);
    }

    void key(int key) {key(key,false,false);}

    void key(int key,boolean shift,boolean shortcut) {
        if(!focused) return;
        if(shortcut && shift && key==VK_D) {
            demo.toggle(this);
            return;
        }
        if(demo.menu) {
            if(key==VK_ESCAPE) demo.toggle(this);
            return;
        }
        if(help>=0) {
            if(key==VK_ESCAPE || key==VK_ENTER || key==VK_SPACE || key==VK_H) showHelp(-1);
            return;
        }
        if(key==VK_ESCAPE) back();
        else if(scene==DESKTOP && key==VK_H && story.step!=END && app!=PAINT) showHelp(0);
        else if(scene==ROOM) room.press(key,this);
        else if(scene==DESKTOP && key==VK_TAB && canSplit()) reader.toggle(story);
        else if(scene==DESKTOP && app==CASE && story.step==PASSWORD) {
            if(key==VK_BACK_SPACE) missions.erase();
            if(key==VK_ENTER) missions.unlock(this);
        } else if(key==VK_ENTER || key==VK_SPACE) {
            if(scene==TITLE && !confirm) start(false);
            else if(scene==IN || scene==OUT || scene==THANKS) back();
            else if(scene==DESKTOP && app==NONE) objective();
        }
    }

    void mouse(boolean down) {
        if(!focused) return;
        if(!down) {paint.release();return;}
        for(int i=buttons.size()-1;i>=0;i--) {
            Button b=buttons.get(i);
            if(over(b.x,b.y,b.w,b.h)) {
                // Второй быстрый клик не должен нажать кнопку от предыдущего кадра.
                buttons.clear();
                sound.click();
                b.action.run();
                return;
            }
        }
        if(demo.menu) return;
        if(scene==ROOM) room.click(mx,my);
        if(scene==DESKTOP && app==PAINT) paint.press(mx,my);

    }

    void render(Pixel p) {
        buttons.clear();
        if(demo.menu) {demo.draw(this,p);return;}
        if(scene==TITLE || scene==THANKS) art.title(p,this);
        else if(scene==DESKTOP) desktop.draw(p);
        else {
            roomFrame.draw(art.room.image,0,0);
            art.ambient(roomFrame,time);
            desktop.draw(monitor);
            buttons.clear();
            zoom(p);
            if(scene==ROOM) room.draw(this,p);
        }
        if(help>=0 && scene==DESKTOP) Guide.draw(this,p);
        if(storage.failed) {
            p.rect(125,330,390,21,INK);
            p.center("Ошибка файла. Прогресс может остаться только в памяти.",320,337,PINK,1);
        }
    }

    // Одна система координат для комнаты и экрана. Округления только при рисовании.
    private void zoom(Pixel p) {
        double t=scene==ROOM?0:Math.min(1,age);
        if(scene==OUT) t=1-t;
        double smooth=t*t*(3-2*t);
        double maxScale=W/(double)SCREEN_W;
        double scale=Math.pow(maxScale,smooth);
        double shift=(scale-1)/(maxScale-1);
        AffineTransform original=p.g.getTransform();
        p.g.translate(-SCREEN_X*maxScale*shift,-SCREEN_Y*maxScale*shift);
        p.g.scale(scale,scale);
        p.draw(roomFrame.image,0,0);
        p.g.drawImage(monitor.image,SCREEN_X,SCREEN_Y,SCREEN_W,SCREEN_H,null);
        if(scene!=ROOM) art.walk(p,(int)room.x,(int)(room.y+30*smooth),0,room.left,time);
        p.g.setTransform(original);

    }
}
