package packet;

import static packet.Pixel.*;
import static packet.Story.CLUES;

/** Справа можно листать только уже найденные документы. */
class Reader {
    int id=-1,page;
    void close() {show(-1);}
    void show(int next) {id=next;page=0;}

    void toggle(Story s) {
        if(id>=0) close();
        else show(s.has(11)?11:0);
    }

    void draw(Game g,Pixel p) {
        int count=g.story.count();
        Story.Clue c=CLUES[id];
        p.box(433,30,193,291,0xf3e7d0,0xa88554);
        p.rect(434,31,191,25,0xdac6a0);
        p.fit(c.title(),463,39,133,INK,true);
        if(count>1) {
            g.row(p,436,33,23,20,"‹",false,()->show((id+count-1)%count));
            g.row(p,599,33,23,20,"›",false,()->show((id+1)%count));
        }
        p.text((id+1)+" / "+count+"     "+c.detail(),443,65,0x684d34);
        p.rect(443,80,172,1,0xc0a780);
        var lines=p.lines(c.body(),171);
        int perPage=14;
        int pages=(lines.size()+perPage-1)/perPage;
        for(int i=0;i<perPage && page*perPage+i<lines.size();i++)
            p.text(lines.get(page*perPage+i),443,89+i*13,INK);
        if(page>0) g.button(p,442,284,54,"Назад",BLUE,()->page--);
        p.center((page+1)+" / "+pages,529,292,INK,1);
        if(page+1<pages) g.button(p,562,284,54,"Далее",GOLD,()->page++);
    }
}
