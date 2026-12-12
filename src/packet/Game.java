package packet;

import java.util.ArrayList;
import static java.awt.event.KeyEvent.*;
import static packet.Pixel.*;
import static packet.Art.*;

class Game {
    enum Scene { TITLE, ROOM, INTRO, DESKTOP, REPLY, OUTRO, REFUSAL, CREDITS }
    enum App { NONE, CHAT, HACK, FILES, TRASH, SNAKE, LASER, FRAME, PHOTO, EDITOR, PAINT, ADDRESS, CODE }
    enum Stage {
        SIGNAL(App.SNAKE,"СИГНАЛ","Собери пять пакетов","ПАКЕТЫ СОБРАНЫ"),
        ADDRESS(App.ADDRESS,"АДРЕС","Восстанови IP камеры","АДРЕС ВОССТАНОВЛЕН"),
        ARCHIVE(App.LASER,"АРХИВ","Проведи луч через зеркала","АРХИВ ОТКРЫТ"),
        CODE(App.CODE,"КОД","Вставь фрагмент на Python","ДЕКОДЕР ИСПРАВЛЕН"),
        IMAGE(App.FRAME,"КАДР","Собери снимок камеры","КАДР ВОССТАНОВЛЕН");

        final App app;
        final String title,hint,success;
        Stage(App app,String title,String hint,String success) {
            this.app=app; this.title=title; this.hint=hint; this.success=success;
        }
    }
    static final Stage[] STAGES=Stage.values();
    final CodeEditor editor=new CodeEditor();
    final Paint paint=new Paint();
    Room room=new Room();
    Recovery recovery=new Recovery();
    record Button(int x,int y,int w,int h,Runnable action) {}

    final Art art=new Art();
    final Desktop desktop=new Desktop(this);
    final ArrayList<Button> buttons=new ArrayList<>();
    private final Pixel roomFrame=new Pixel(),monitor=new Pixel();
    Scene scene=Scene.TITLE;
    App app=App.NONE;
    Snake snake=new Snake();
    Laser laser=new Laser();
    FramePuzzle puzzle=new FramePuzzle();
    int mx,my,completed;
    boolean accepted,seen,quit;
    double time,age;
    private double solvedAt=-1;
    private boolean focused=true;

    private void scene(Scene next) {
        scene=next;
        age=0;
        buttons.clear();
    }

    private void start() {
        accepted=seen=false;
        completed=0;
        solvedAt=-1;
        snake=new Snake();
        laser=new Laser();
        puzzle=new FramePuzzle();
        room=new Room();
        recovery=new Recovery();
        open(App.NONE);
        scene(Scene.ROOM);
    }

    void sit() {scene(Scene.INTRO);}

    boolean done() {return completed==STAGES.length;}

    void solve() {
        if(scene==Scene.DESKTOP && accepted && !done() && app==STAGES[completed].app && solvedAt<0)
            solvedAt=time;
    }

    void setFocused(boolean value) {
        focused=value;
        if(!focused) pause();
    }

    private void pause() {
        room.stop();
        paint.release();
        snake.pause();
        puzzle.dragged=-1;
    }

    void open(App next) {
        if(next==App.PHOTO && !done()) return;
        for(Stage stage:STAGES)
            if(next==stage.app && (!accepted || done() || stage!=STAGES[completed])) return;
        pause();
        app=next;
        if(next==App.PHOTO) seen=true;
        buttons.clear();
    }

    void accept() {
        accepted=true;
        open(App.HACK);
    }

    void decline() { scene(Scene.REFUSAL); }
    void send() { scene(Scene.REPLY); }

    void update(double dt) {
        if(!focused) return;
        time+=dt;
        age+=dt;
        switch(scene) {
            case ROOM -> room.update(dt,this);
            case INTRO -> { if(age>=1.35) scene(Scene.DESKTOP); }
            case DESKTOP -> {
                if(solvedAt>=0) {
                    if(time-solvedAt>=0.95) {
                        completed++;
                        solvedAt=-1;
                        open(done()?App.FILES:App.HACK);
                    }
                } else if(app==App.SNAKE && snake.update(dt)) solve();
            }
            case REPLY -> {if(age>=5.2) scene(Scene.OUTRO);}
            case OUTRO -> {if(age>=7) scene(Scene.CREDITS);}
            case REFUSAL -> {if(age>=3.8) scene(Scene.CREDITS);}
            default -> {}
        }
    }

    boolean over(int x,int y,int w,int h) {
        return mx>=x && mx<x+w && my>=y && my<y+h;
    }

    void clickArea(int x,int y,int w,int h,Runnable action) {
        buttons.add(new Button(x,y,w,h,action));
    }

    void button(Pixel p,int x,int y,int w,String label,int color,Runnable action) {
        boolean hot=over(x,y,w,24);
        p.rect(x+2,y+3,w,24,INK);
        p.box(x,y,w,24,hot?WHITE:color,hot?WHITE:color);
        p.center(label,x+w/2,y+9,INK,1);
        clickArea(x,y,w,24,action);
    }

    void release(int key) {room.held.remove(key);}

    void typed(int ch) {
        if(!focused || scene!=Scene.DESKTOP || solvedAt>=0) return;
        if(app==App.EDITOR && ch>=32 && ch<65535) editor.type((char)ch);
        if(app==App.ADDRESS && ch>='0' && ch<='9') recovery.digit(ch-'0');
    }

    void move(int x,int y) {
        mx=x; my=y;
        if(focused && scene==Scene.DESKTOP && app==App.PAINT) paint.drag(x,y);
    }

    void key(int key) {key(key,false,false);}

    void key(int key,boolean shift,boolean shortcut) {
        if(!focused || solvedAt>=0) return;
        if(key==VK_ESCAPE) {
            switch(scene) {
                case TITLE, CREDITS -> quit=true;
                case ROOM -> {room.stop();scene(Scene.TITLE);}
                case INTRO -> scene(Scene.DESKTOP);
                case DESKTOP -> {
                    switch(app) {
                        case SNAKE,LASER,FRAME,ADDRESS,CODE -> open(App.HACK);
                        case PHOTO -> open(App.FILES);
                        default -> open(App.NONE);
                    }
                }
                default -> {}
            }
        } else if(scene==Scene.ROOM) room.press(key,this);
        else if(scene==Scene.DESKTOP && app==App.EDITOR) editor.key(key,shift,shortcut);
        else if(scene==Scene.DESKTOP && app==App.ADDRESS) recovery.key(key,this);
        else if(scene==Scene.DESKTOP && app==App.SNAKE) snake.key(key);
        else if(key==VK_ENTER || key==VK_SPACE) {
            if(scene==Scene.TITLE || scene==Scene.CREDITS) start();
            else if(scene==Scene.INTRO) scene(Scene.DESKTOP);
        }
    }

    void mouse(boolean down) {
        if(!focused || solvedAt>=0 || scene==Scene.REPLY || scene==Scene.OUTRO || scene==Scene.REFUSAL) return;
        if(!down) {
            paint.release();
            if(app==App.FRAME && puzzle.release(mx,my)) solve();
            return;
        }
        for(int i=buttons.size()-1;i>=0;i--) {
            Button b=buttons.get(i);
            if(over(b.x,b.y,b.w,b.h)) {
                b.action.run();
                return;
            }
        }
        if(scene==Scene.ROOM) {
            room.click(mx,my);
            return;
        }
        if(scene!=Scene.DESKTOP) return;
        switch(app) {
            case LASER -> {
                laser.click(mx,my);
                if(laser.solved) solve();
            }
            case PAINT -> paint.press(mx,my);
            case EDITOR -> editor.click(mx,my);
            case FRAME -> puzzle.press(mx,my);
            case SNAKE -> {if(over(160,99,320,180)) snake.key(VK_SPACE);}
            default -> {}
        }
    }

    void render(Pixel p) {
        buttons.clear();
        if(scene==Scene.DESKTOP || scene==Scene.REPLY) {
            desktop.draw(p);
            if(solvedAt>=0) {
                p.rect(154,283,332,26,PANEL);
                p.center(STAGES[completed].success,320,291,MINT,1);
            }
            return;
        }
        cinematic(p);
        if(scene==Scene.TITLE) {
            p.tint(0,0,W,H,INK,50);
            p.tint(28,78,265,195,INK,223);
            p.rect(28,78,3,195,MINT);
            p.text("02:13  /  ВХОДЯЩЕЕ СООБЩЕНИЕ",49,96,MINT);
            p.text("ПОСЛЕДНИЙ",48,122,WHITE,4);
            p.text("ПАКЕТ",48,158,PINK,5);
            if(time%1<0.7) p.rect(201,187,17,5,PINK);
            button(p,49,222,128,"НАЧАТЬ  >",MINT,this::start);
            p.text("ESC  ВЫХОД",198,231,MUTED);
        } else if(scene==Scene.ROOM) {
            room.draw(this,p);
            clickArea(379,80,105,27,()->room.click(430,169));
        } else if(scene==Scene.INTRO) {
            p.rect(492,331,139,20,INK);
            p.text("ПРОПУСТИТЬ  [ENTER]",504,338,WHITE);
            clickArea(492,331,139,20,()->scene(Scene.DESKTOP));
        } else if(scene==Scene.CREDITS) {
            p.tint(0,0,W,H,INK,211);
            p.center("ПОСЛЕДНИЙ ПАКЕТ",320,94,MINT,2);
            p.center(accepted?"СЛИШКОМ ПОЗДНО":"ТИХАЯ НОЧЬ",320,145,WHITE,3);
            p.center(accepted?"ЗА ОКНОМ УЖЕ ЖДАЛИ.":"ИНОГДА ЛУЧШИЙ ОТВЕТ - МОЛЧАНИЕ.",320,185,MUTED,1);
            button(p,202,225,129,"СЫГРАТЬ ЕЩЁ",MINT,this::start);
            button(p,344,225,94,"ВЫХОД",MUTED,()->quit=true);
        }
    }

    private double smooth(double value) {
        double t=Math.clamp(value,0,1);
        return t*t*(3-2*t);
    }

    private void cinematic(Pixel p) {
        Pixel r=roomFrame;
        r.draw(art.room.image,0,0);
        for(int i=0;i<50;i++) {
            int x=62+(i*61)%192,y=40+(int)(i*31+time*88)%177;
            r.line(x,y,x-2,y+7,0x8973a3);
        }
        boolean off=scene==Scene.REFUSAL || (scene==Scene.CREDITS && !accepted);
        if(!off) {
            desktop.draw(monitor);
            buttons.clear();
            r.g.drawImage(monitor.image,SCREEN_X,SCREEN_Y,SCREEN_W,SCREEN_H,null);
        } else r.rect(SCREEN_X,SCREEN_Y,SCREEN_W,SCREEN_H,INK);
        art.ambient(r,time);
        if(scene!=Scene.TITLE && scene!=Scene.ROOM) art.seatedHero(r);
        if(scene==Scene.OUTRO && age>2) {
            int color=(int)(age*1.6)%2==0?0x387eff:0xff3054;
            int strength=(int)(125*Math.pow(Math.sin(age*1.6*Math.PI),2));
            r.tint(38,38,243,189,color,strength);
            r.tint(0,0,W,H,color,strength/2);
            for(int i=0;i<3;i++) {
                r.g.setColor(new java.awt.Color(color | (strength/2<<24),true));
                int x=50+i*74;
                r.g.fillPolygon(new int[]{x,x+46,x+287,x+205},new int[]{223,223,360,360},4);
            }
            if(age>4) {
                r.rect(192,318,256,26,INK);
                r.center("ПОЛИЦИЯ! ОТКРОЙТЕ ДВЕРЬ!",320,327,WHITE,1);
            }
        }
        double zoom=switch(scene) {
            case INTRO -> smooth((age-.2)/1.15);
            case OUTRO,REFUSAL -> 1-smooth(age/1.9);
            default -> 0;
        };
        int w=(int)Math.round(W-(W-SCREEN_W)*zoom);
        int h=(int)Math.round(H-(H-SCREEN_H)*zoom);
        int x=(int)Math.round(SCREEN_X*zoom), y=(int)Math.round(SCREEN_Y*zoom);
        p.g.drawImage(r.image,0,0,W,H,x,y,x+w,y+h,null);
        if(zoom>0 && !off) {
            int left=(SCREEN_X-x)*W/w,top=(SCREEN_Y-y)*H/h;
            p.g.drawImage(monitor.image,left,top,SCREEN_W*W/w,SCREEN_H*H/h,null);
        }
    }
}
