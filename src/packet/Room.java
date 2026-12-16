package packet;

import java.util.HashSet;
import static java.awt.event.KeyEvent.*;
import static packet.Pixel.*;

/** Ходьба по комнате с клавиатуры или к выбранной мышью точке. */
class Room {
    private enum Target { FLOOR, PC, WINDOW, CAT, CABINET }
    final HashSet<Integer> held=new HashSet<>();
    double x=103,y=319;
    private double tx=x,ty=y,phase,notice;
    boolean left;
    private boolean moving;
    private Target target=Target.FLOOR;
    private String message="";

    void stop() {
        held.clear();
        tx=x;
        ty=y;
        moving=false;
        target=Target.FLOOR;
    }

    private boolean down(int a,int b) {return held.contains(a)||held.contains(b);}

    private Target nearby() {
        if(Math.abs(x-403)<66 && y<336) return Target.PC;
        if(Math.abs(x-223)<46) return Target.CAT;
        if(x>513) return Target.CABINET;
        if(x<172) return Target.WINDOW;
        return Target.FLOOR;
    }

    void press(int key,Game game) {
        switch(key) {
            case VK_W,VK_S,VK_A,VK_D,VK_UP,VK_DOWN,VK_LEFT,VK_RIGHT -> {
                held.add(key);
                target=Target.FLOOR;
                notice=0;
            }
            case VK_E,VK_ENTER,VK_SPACE -> interact(nearby(),game);
        }
    }

    void click(int mx,int my) {
        held.clear();
        notice=0;
        if(mx>=525 && mx<631 && my>36 && my<300) {
            target=Target.CABINET; tx=573; ty=324;
        } else if(mx>=351 && mx<510 && my>=78 && my<310) {
            target=Target.PC;
            tx=403; ty=311;
        } else if(mx>=190 && mx<=248 && my>=190 && my<235) {
            target=Target.CAT;
            tx=218; ty=318;
        } else if(mx>=35 && mx<283 && my>=35 && my<229) {
            target=Target.WINDOW;
            tx=130; ty=314;
        } else {
            target=Target.FLOOR;
            tx=Math.clamp(mx,32,604);
            ty=Math.clamp(my,306,344);
        }
    }

    private void interact(Target what,Game game) {
        stop();
        if(what==Target.PC) {game.sit();return;}
        message=switch(what) {
            case CABINET -> "NYPD. В ФЕВРАЛЕ Я СДАЛ ЖЕТОН. ПАПКИ ОСТАЛИСЬ.";
            case CAT -> "МУР... ХОТЬ КТО-ТО СЕГОДНЯ СПИТ.";
            case WINDOW -> "ДОЖДЬ С САМОГО ВЕЧЕРА. ПОСЛЕДНИЙ ПОЕЗД УШЁЛ.";
            default -> "НУЖНО ПОДОЙТИ К КРЕСЛУ ПОБЛИЖЕ.";
        };
        notice=2.8;
    }

    void update(double dt,Game game) {
        notice-=dt;
        double ox=x,oy=y;
        if(!held.isEmpty()) {
            int dx=(down(VK_D,VK_RIGHT)?1:0)-(down(VK_A,VK_LEFT)?1:0);
            int dy=(down(VK_S,VK_DOWN)?1:0)-(down(VK_W,VK_UP)?1:0);
            double distance=146*dt/Math.max(1,Math.hypot(dx,dy));
            tx=x=Math.clamp(x+distance*dx,32,604);
            ty=y=Math.clamp(y+distance*dy*.61,306,344);
        } else {
            double length=Math.hypot(tx-x,ty-y);
            if(length<=146*dt) {
                x=tx; y=ty;
                if(target!=Target.FLOOR) {interact(target,game);return;}
            } else {
                x+=(tx-x)*146*dt/length;
                y+=(ty-y)*146*dt/length;
            }
        }
        moving=ox!=x || oy!=y;
        if(ox!=x) left=x<ox;
        phase+=Math.hypot(x-ox,y-oy)*.125;
    }

    void draw(Game game,Pixel p) {
        int cx=(int)x,feet=(int)y;
        if(moving && held.isEmpty()) {
            p.oval((int)tx-7,(int)ty-3,15,6,MINT);
            p.oval((int)tx-5,(int)ty-2,11,4,INK);
        }
        game.art.walk(p,cx,feet,moving?phase:0,left,game.time);
        p.tint(12,10,382,21,INK,230);
        p.text("WASD / СТРЕЛКИ   E  ДЕЙСТВИЕ   ИЛИ КЛИК ПО МОНИТОРУ",23,17,WHITE);
        boolean active=nearby()==Target.PC;
        int offset=(int)(2*Math.sin(game.time*4));
        p.box(379,83+offset,105,20,INK,active?MINT:BLUE);
        p.center(active?"[E] СЕСТЬ":"КОМПЬЮТЕР",431,90+offset,active?MINT:WHITE,1);
        p.rect(428,103+offset,7,2,MINT);
        p.rect(430,105+offset,3,2,MINT);
        if(notice>0) {
            int w=message.length()*8+24;
            p.box(320-w/2,42,w,23,INK,GOLD);
            p.center(message,320,50,WHITE,1);
        } else if(!moving && !active && nearby()!=Target.FLOOR) {
            String hint=nearby()==Target.CABINET?"[E] ШКАФ":nearby()==Target.CAT?"[E] КОТ":"[E] ОКНО";
            p.box(cx-33,feet-147,66,17,INK,EDGE);
            p.fit(hint,cx-31,feet-142,62,GOLD,true);
        }
    }
}
