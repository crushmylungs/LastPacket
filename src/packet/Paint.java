package packet;

import java.util.ArrayDeque;
import static packet.Pixel.*;

class Paint {
    private static final int[] COLORS={MINT,BLUE,0xaa99ff,PINK,GOLD,WHITE,0x21365b,INK};
    private static final int X=126,Y=85,W=32,H=21,S=10;
    private int[] cells=new int[W*H];
    private final ArrayDeque<int[]> history=new ArrayDeque<>();
    private int color=1,lastX,lastY;
    private boolean drawing;

    private void save() {
        if(history.size()==30) history.removeFirst();
        history.addLast(cells.clone());
    }

    private boolean inside(int x,int y) {return x>=X && x<X+W*S && y>=Y && y<Y+H*S;}
    void press(int x,int y) {
        if(!inside(x,y)) return;
        save(); drawing=true;
        lastX=(x-X)/S; lastY=(y-Y)/S;
        drag(x,y);
    }
    void release() {drawing=false;}
    void drag(int x,int y) {
        if(!drawing) return;
        if(!inside(x,y)) {lastX=-1;return;}
        int cx=(x-X)/S,cy=(y-Y)/S;
        if(lastX<0) {lastX=cx;lastY=cy;}
        int n=Math.max(1,Math.max(Math.abs(cx-lastX),Math.abs(cy-lastY)));
        for(int i=0;i<=n;i++) {
            int u=lastX+(cx-lastX)*i/n,v=lastY+(cy-lastY)*i/n;
            cells[v*W+u]=color;
        }
        lastX=cx;lastY=cy;
    }
    void draw(Pixel p,Game game) {
        p.rect(X-1,Y-1,W*S+2,H*S+2,EDGE);
        for(int i=0;i<cells.length;i++) {
            int x=i%W,y=i/W;
            int c=cells[i]==0?((x+y)%2==0?0x27334d:0x202a41):COLORS[cells[i]-1];
            p.rect(X+x*S,Y+y*S,S,S,c);
        }
        if(inside(game.mx,game.my)) {
            int x=X+(game.mx-X)/S*S,y=Y+(game.my-Y)/S*S;
            p.tint(x,y,S,S,color==0?WHITE:COLORS[color-1],150);
        }
        for(int i=0;i<COLORS.length;i++) {
            int k=i+1,x=459+i%2*30,y=85+i/2*28;
            p.box(x,y,25,24,COLORS[i],color==k?WHITE:INK);
            if(color==k) p.rect(x+9,y+9,7,6,i>5?WHITE:INK);
            game.clickArea(x,y,25,24,()->color=k);
        }
        game.button(p,459,205,55,"ЛАСТИК",color==0?MINT:MUTED,()->color=0);
        game.button(p,459,237,55,"НАЗАД",BLUE,()->{if(!history.isEmpty()) cells=history.removeLast();});
        game.button(p,459,269,55,"СТЕРЕТЬ",PINK,()->{save();cells=new int[W*H];});
        p.text("32 X 21   /   РИСУЙ С ЗАЖАТОЙ ЛЕВОЙ КНОПКОЙ",126,302,MUTED);
    }
}
