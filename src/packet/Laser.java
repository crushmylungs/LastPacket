package packet;

import java.awt.Point;
import java.util.ArrayList;
import static packet.Pixel.*;

class Laser {
    // 0 — пустая клетка, 1 — зеркало /, -1 — зеркало обратного наклона.
    private final int[][] grid=new int[6][10];
    private final ArrayList<Point> ray=new ArrayList<>();
    boolean solved;

    Laser() {
        grid[4][2]=-1;
        grid[1][2]=-1;
        grid[1][5]=1;
        grid[5][5]=-1;
        grid[5][8]=-1;
        grid[2][8]=-1;
        grid[0][4]=1;
        grid[3][6]=-1;
        grid[2][0]=1;
        grid[0][9]=-1;
        trace();
    }

    void click(int mx,int my) {
        if(mx<170 || mx>=470 || my<99 || my>=279) return;
        int x=(mx-170)/30,y=(my-99)/30;
        grid[y][x]*=-1;
        trace();
    }

    private void trace() {
        int x=0,y=4,dx=1,dy=0;
        ray.clear();
        ray.add(new Point(158,234));
        while(x>=0 && x<10 && y>=0 && y<6) {
            int mirror=grid[y][x];
            if(mirror!=0) {
                ray.add(new Point(185+30*x,114+30*y));
                int oldX=dx;
                dx=-mirror*dy;
                dy=-mirror*oldX;
            }
            x+=dx;
            y+=dy;
        }
        solved=x==10 && y==2;
        ray.add(new Point(Math.clamp(185+30*x,169,471),Math.clamp(114+30*y,98,279)));
    }

    void draw(Pixel p,int mx,int my) {
        for(int y=0;y<6;y++) for(int x=0;x<10;x++) {
            int left=170+30*x,top=99+30*y;
            int m=grid[y][x];
            boolean hover=mx>=left && mx<left+30 && my>=top && my<top+30;
            p.rect(left,top,29,29,hover && m!=0?EDGE:SOFT);
            p.rect(left+14,top+14,1,1,EDGE);
            if(m!=0) {
                int a=top+15+10*m,b=top+15-10*m;
                for(int i=-2;i<=2;i++) p.line(left+5,a+i,left+25,b+i,i==0?WHITE:BLUE);
            }
        }
        p.box(151,226,16,17,PINK,WHITE);
        p.box(473,166,16,17,solved?MINT:INK,MINT);
        p.text("IN",153,215,PINK);
        p.text("OUT",472,155,MINT);
        for(int i=1;i<ray.size();i++) {
            Point a=ray.get(i-1),b=ray.get(i);
            for(int j=-2;j<=2;j++) {
                int offsetX=a.x==b.x?j:0,offsetY=a.y==b.y?j:0;
                p.line(a.x+offsetX,a.y+offsetY,b.x+offsetX,b.y+offsetY,j==0?WHITE:PINK);
            }
        }
    }
}
