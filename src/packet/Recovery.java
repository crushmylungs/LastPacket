package packet;

import static packet.Pixel.*;
import static java.awt.event.KeyEvent.*;
import java.util.concurrent.ThreadLocalRandom;

/** Две локальные головоломки с данными вымышленной камеры. */
class Recovery {
    private final int units=ThreadLocalRandom.current().nextInt(1,5);
    private final int tens=units+ThreadLocalRandom.current().nextInt(1,5);
    private final int[] digits={0,0,0};
    private int selected;
    private boolean wrong;
    private int fragment=-1;

    int sum() {return 1+tens+units;}
    int difference() {return tens-units;}

    void key(int key,Game game) {
        if(key==VK_LEFT || key==VK_RIGHT) selected=(selected+(key==VK_LEFT?2:1))%3;
        if(key==VK_UP || key==VK_DOWN) change(selected,key==VK_UP?1:-1);
        if(key==VK_ENTER) verify(game);
        if(key==VK_BACK_SPACE) {
            if(digits[selected]==0 && selected>0) selected--;
            digits[selected]=0;
            wrong=false;
        }
    }

    void digit(int n) {
        digits[selected]=n;
        selected=Math.min(selected+1,2);
        wrong=false;
    }

    private void change(int i,int delta) {
        selected=i;
        digits[i]=Math.floorMod(digits[i]+delta,10);
        wrong=false;
    }

    private void verify(Game game) {
        wrong=digits[0]!=1 || digits[1]!=tens || digits[2]!=units;
        if(!wrong) game.solve();
        else selected=0;
    }

    void address(Pixel p,Game game) {
        p.text("ЖУРНАЛ  /  CAM07",127,106,BLUE);
        p.text("ПЕРВАЯ ЦИФРА 1. СУММА ТРЁХ ЦИФР "+sum()+".",127,122,WHITE);
        p.text("ВТОРАЯ БОЛЬШЕ ТРЕТЬЕЙ НА "+difference()+".",127,136,WHITE);
        p.text("192.0.2.",155,182,MINT,3);
        for(int i=0;i<3;i++) {
            int x=309+i*45,k=i;
            p.box(x,153,39,76,SOFT,selected==i?MINT:EDGE);
            p.center("+",x+19,159,MINT,1);
            p.center(""+digits[i],x+19,181,WHITE,3);
            p.center("-",x+19,215,MINT,1);
            game.clickArea(x,153,39,22,()->change(k,1));
            game.clickArea(x,175,39,32,()->selected=k);
            game.clickArea(x,207,39,22,()->change(k,-1));
        }
        game.button(p,126,249,129,"ПРОВЕРИТЬ",MINT,()->verify(game));
        p.text(wrong?"НЕ СХОДИТСЯ. СВЕРЬ ЦИФРЫ.":"ИЗМЕНИ ПОСЛЕДНИЙ БЛОК",272,258,wrong?PINK:MUTED);
    }

    private static final String[] PARTS={"data[1:]","data[::-1]","data[:2]","sorted(data)"};
    private static final String[] RESULTS={"[1, 4, 2]","[2, 4, 1, 3]","[3, 1]","[1, 2, 3, 4]"};

    void code(Pixel p,Game game) {
        p.text("ВСТАВЬ СТРОКУ, КОТОРАЯ РАЗВЕРНЁТ СПИСОК.",126,107,WHITE);
        p.box(125,124,390,67,INK,EDGE);
        p.text("01   data = [3, 1, 4, 2]",137,134,BLUE);
        p.text("02   frame = ",137,151,MUTED);
        p.text(fragment<0?"___________":PARTS[fragment],215,151,GOLD);
        p.text("03   print(frame)",137,168,MINT);
        p.text("НУЖНО  [2, 4, 1, 3]",347,168,WHITE);
        for(int i=0;i<4;i++) {
            int k=i,x=126+i%2*199,y=200+i/2*28;
            game.button(p,x,y,188,PARTS[i],i==fragment?GOLD:BLUE,()->{
                fragment=k;
                if(k==1) game.solve();
            });
        }
        if(fragment>=0) p.text("ВЫВОД  "+RESULTS[fragment],128,265,fragment==1?MINT:PINK);
        else p.text("PYTHON  /  ВЫБЕРИ ФРАГМЕНТ",128,265,MUTED);
    }
}
