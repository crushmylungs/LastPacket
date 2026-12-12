package packet;

import java.awt.Point;
import java.util.ArrayDeque;
import java.util.Random;
import static java.awt.event.KeyEvent.*;
import static packet.Pixel.*;

class Snake {
    private final ArrayDeque<Point> body = new ArrayDeque<>();
    private final Random random = new Random();
    private Point food;
    private final ArrayDeque<Point> turns=new ArrayDeque<>();
    private int dx,dy;
    private double elapsed;
    boolean running, crashed, started;
    int score;

    Snake() { reset(); }

    private void reset() {
        body.clear();
        for(int x=5;x>=3;x--) body.add(new Point(x,4));
        dx=1;
        dy=0;
        food=new Point(10,4);
        pause();
        score=0;
        started=false;
    }

    void pause() {
        turns.clear();
        elapsed=0;
        running=false;
    }

    void key(int key) {
        if(key==VK_SPACE) {
            if(running) {
                pause();
                return;
            }
        } else {
            int x=0,y=0;
            switch(key) {
                case VK_UP, VK_W -> y=-1;
                case VK_DOWN, VK_S -> y=1;
                case VK_LEFT, VK_A -> x=-1;
                case VK_RIGHT, VK_D -> x=1;
                default -> {return;}
            }
            // Два быстрых поворота выполняются на двух соседних клетках.
            Point last=turns.peekLast();
            int prevX=last==null?dx:last.x, prevY=last==null?dy:last.y;
            if(x==-prevX && y==-prevY) return;
            if((x!=prevX || y!=prevY) && turns.size()<2) turns.addLast(new Point(x,y));
        }
        running=started=true;
        crashed=false;
    }

    boolean update(double dt) {
        if(!running) return false;
        elapsed+=dt;
        while(elapsed>=0.205-score*0.012) {
            elapsed-=0.205-score*0.012;
            if(step()) return true;
        }
        return false;
    }

    private boolean step() {
        if(!turns.isEmpty()) {
            Point turn=turns.removeFirst();
            dx=turn.x;
            dy=turn.y;
        }
        Point head=body.getFirst();
        Point next=new Point(head.x+dx,head.y+dy);
        boolean eat=next.equals(food);
        if(!eat) body.removeLast();
        if(next.x<0 || next.y<0 || next.x>=16 || next.y>=9 || body.contains(next)) {
            reset();
            crashed=true;
            return false;
        }
        body.addFirst(next);
        if(eat) {
            score++;
            if(score==5) {
                running=false;
                return true;
            }
            do {
                food=new Point(random.nextInt(16),random.nextInt(9));
            } while(body.contains(food));
        }
        return false;
    }

    void draw(Pixel p,double time) {
        for(int y=0;y<9;y++) for(int x=0;x<16;x++)
            p.rect(160+x*20,99+y*20,19,19,(x+y)%2==0?0x17233c:0x192740);
        int i=0;
        for(Point cell:body) {
            int x=160+cell.x*20,y=99+cell.y*20;
            p.rect(x+1,y+1,17,17,i==0?WHITE:i%2==0?0x37bfae:MINT);
            if(i==0) {
                for(int sign:new int[]{-1,1})
                    p.rect(x+8+dx*5+dy*sign*4,y+8+dy*5+dx*sign*4,3,3,INK);
            }
            i++;
        }
        if(score<5) {
            int x=160+food.x*20,y=99+food.y*20;
            p.tint(x,y,19,19,PINK,(int)(75+50*Math.sin(time*6)));
            p.box(x+4,y+4,11,11,PINK,WHITE);
            p.rect(x+8,y+6,3,7,INK);
            p.rect(x+6,y+8,7,3,INK);
        }
        p.text("ПАКЕТЫ "+score+"/5",408,83,MINT);
        if(!started) {
            p.rect(174,227,292,32,INK);
            p.center(crashed?"СТОЛКНОВЕНИЕ! ПОПРОБУЙ СНОВА":"СОБЕРИ ПЯТЬ ПАКЕТОВ",320,233,crashed?PINK:WHITE,1);
            p.center("СТРЕЛКИ ИЛИ ПРОБЕЛ ДЛЯ СТАРТА",320,246,MINT,1);
        }
    }
}
