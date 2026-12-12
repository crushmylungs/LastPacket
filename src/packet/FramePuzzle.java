package packet;

import java.awt.image.BufferedImage;
import static packet.Pixel.*;

class FramePuzzle {
    private final int[] tiles={4,0,5,2,1,3};
    int dragged=-1;
    private int offsetX, offsetY;

    private int slot(int x,int y) {
        if(x<167 || x>=473 || y<108 || y>=268) return -1;
        return (y-108)/80*3 + (x-167)/102;
    }

    void press(int x,int y) {
        dragged=slot(x,y);
        offsetX=(x-167)%102;
        offsetY=(y-108)%80;
    }

    boolean release(int x,int y) {
        int target=slot(x,y);
        if(dragged>=0 && target>=0) {
            int tile=tiles[dragged];
            tiles[dragged]=tiles[target];
            tiles[target]=tile;
        }
        dragged=-1;
        return correct()==6;
    }

    private int correct() {
        int count=0;
        for(int i=0;i<tiles.length;i++) if(tiles[i]==i) count++;
        return count;
    }

    private void fragment(Pixel p,BufferedImage photo,int i,int x,int y) {
        int u=tiles[i]%3*100,v=tiles[i]/3*78;
        p.g.drawImage(photo,x,y,x+100,y+78,u,v,u+100,v+78,null);
    }

    void draw(Pixel p,BufferedImage photo,int mx,int my) {
        p.text("НА МЕСТЕ "+correct()+"/6",399,83,MINT);
        for(int i=0;i<6;i++) {
            int x=167+i%3*102,y=108+i/3*80;
            p.box(x,y,102,80,INK,slot(mx,my)==i?WHITE:tiles[i]==i?MINT:EDGE);
            if(i!=dragged) fragment(p,photo,i,x+1,y+1);
        }
        if(dragged>=0) fragment(p,photo,dragged,mx-offsetX,my-offsetY);
    }
}
