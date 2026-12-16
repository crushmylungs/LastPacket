package packet;

import static packet.Pixel.*;
import static packet.Story.Step.*;

/** Меню для защиты. Обычная партия остаётся в памяти, демонстрация не пишет на диск. */
class Demo {
    boolean menu;
    private Story original;
    private Missions tasks;
    private Board board;
    private int document,page,help;
    private boolean music,effects;

    boolean active() {return original!=null;}

    void toggle(Game g) {
        menu=!menu;
        g.buttons.clear();
        g.room.stop();
        g.paint.release();
    }

    void show(Game g,Story.Step step) {
        if(!active()) {
            original=g.story;
            music=g.sound.music;
            effects=g.sound.effects;
            tasks=g.missions;
            help=g.help;
            board=g.board;
            document=g.reader.id;
            page=g.reader.page;
        }
        Story s=new Story();
        s.step=step;
        s.easy=g.story.easy;
        if(step==END) {s.question=0; s.followUp=0; s.reply=0;}
        for(int i=0;i<Board.LINKS.length;i++)
            s.linked[i]=Board.LINKS[i].step().ordinal()<step.ordinal();
        g.story=s;
        g.missions=new Missions();
        g.board=new Board();
        g.reader.close();
        menu=false;
        g.scene(Game.Scene.DESKTOP);
        g.objective();
    }

    void leave(Game g) {
        g.story=original;
        g.sound.effects=effects;
        if(g.sound.music!=music) {
            g.sound.music=music;
            g.sound.background(g.focused);
        }
        g.missions=tasks;
        g.board=board;
        g.reader.id=document;
        g.reader.page=page;
        original=null;
        tasks=null;
        board=null;
        menu=false;
        g.scene(Game.Scene.DESKTOP);
        g.objective();
        g.help=help;
    }

    void draw(Game g,Pixel p) {
        p.rect(0,0,W,H,INK);
        p.text("Показ для защиты",20,13,GOLD,2);
        p.text("Выберите этап. Основная партия сохранится без изменений.",21,41,MUTED);
        Story.Step[] steps=Story.Step.values();
        for(int i=0;i<steps.length;i++) {
            Story.Step step=steps[i];
            String label=step.goal.substring(step.goal.indexOf('/')+1).strip();
            g.row(p,20+i/9*304,60+i%9*27,296,24,(i+1)+".  "+label,step==g.story.step,()->show(g,step));
        }
        g.button(p,20,317,130,"Закрыть  /  Esc",BLUE,()->toggle(g));
        if(active()) g.button(p,164,317,200,"Вернуться к своей партии",GOLD,()->leave(g));
        p.text("Ctrl + Shift + D",527,325,MUTED);
    }
}
