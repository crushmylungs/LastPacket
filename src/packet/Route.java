package packet;

import static packet.Pixel.*;

/** В каждом столбце три записи. После верного выбора загорается следующий участок. */
class Route {
    record Node(String name,String time,String data) {}
    private static final Node[][] NODES={
        {new Node("K3","21:14","R-17   M4"),new Node("K8","21:24","R-17   M4"),new Node("A9","21:38","R-17   M7")},
        {new Node("ДОК","21:31","F6   8 МБ"),new Node("РИФ","21:31","F5   48 МБ"),new Node("ПИРС","21:31","F6   48 МБ")},
        {new Node("БУЙ","21:32","F6   48 МБ"),new Node("ПОРТ","21:30","F6   48 МБ"),new Node("РЕЙД","21:32","F1   48 МБ")},
        {new Node("МЫС","21:33","F6   84 МБ"),new Node("МАЯК","21:33","F6   48 МБ"),new Node("БЕРЕГ","21:33","F5   48 МБ")}
    };
    private static final int[] PATH={1,2,0,1};
    private static final String[] HEADER={"ПРИЧАЛ","Отправка","Пересылка","Хранилище"};
    private static final String[] HELP={
        "Выберите сеанс на ПРИЧАЛЕ. Сверьте время и пропуск.",
        "Куда ушёл оригинал из K8? Сверьте метку и размер.",
        "Какой узел принял тот же файл после отправки?",
        "На каком сервере сохранился оригинал?",
        "МАЯК подтвердил приём. Сведений о чтении нет."
    };
    private String error="";
    private int rejected=-1;

    static String move(int step) {
        if(step==4) return "Все узлы подтверждены. Нажмите «Записать маршрут».";
        String[] why={"Вход с M4 в пределах действия пропуска.","И метка F6, и размер 48 МБ совпадают.",
                      "Отправка была в 21:31, значит, запись в 21:30 не подходит.","Здесь подтверждён приём всех 48 МБ с меткой F6."};
        Node next=NODES[step][PATH[step]];
        return "Выберите "+next.name+" в "+next.time+". "+why[step];
    }

    void draw(Game g,Pixel p) {
        int step=g.story.route,dx=(g.right()-27)/4,w=dx-13;
        p.fit(HELP[step],31,66,g.right()-31,GOLD,false);
        String facts="16 мая    /    R-17    M4     •     21:15 – 21:45     •     F6    48 МБ";
        p.fit(g.story.easy?facts:"16 мая   /   Время местное. Условия в документах 04 и 05.",31,83,g.right()-31,WHITE,false);
        for(int col=0;col<4;col++) {
            int x=35+col*dx;
            int color=col==step?GOLD:col<step?MINT:MUTED;
            icon(p,x,99,col,color);
            p.fit(HEADER[col],x+18,104,w-18,color,true);
            if(col>0) {
                int y=140+PATH[col-1]*49;
                if(col<step) {
                    int end=140+PATH[col]*49;
                    p.rect(x-13,y-1,8,3,MINT);
                    p.rect(x-8,Math.min(y,end),3,Math.abs(y-end)+1,MINT);
                    p.rect(x-8,end-1,8,3,MINT);
                    // Светлая точка показывает направление уже проверенной передачи.
                    int dot=y+(int)((end-y)*(g.time%1));
                    p.rect(x-9,dot-2,5,5,WHITE);
                } else if(col==step) {
                    p.rect(x-13,y,7,1,GOLD);
                    p.rect(x-7,140,1,99,GOLD);
                    for(int i=0;i<3;i++) p.rect(x-7,140+i*49,7,1,GOLD);
                }
            }
            for(int row=0;row<3;row++) {
                int y=119+row*49,index=row;
                Node node=NODES[col][row];
                boolean done=col<step && row==PATH[col];
                boolean active=col==step;
                int border=done?MINT:active && row==rejected?PINK:active?GOLD:EDGE;
                int bg=done?0x18544e:active && g.over(x,y,w,42)?EDGE:active?SOFT:INK;
                p.box(x,y,w,42,bg,border);
                p.fit(node.name+"   "+node.time,x+4,y+9,w-8,done || active?WHITE:MUTED,true);
                p.fit(node.data,x+4,y+25,w-8,done || active?border:MUTED,true);
                if(active) g.clickArea(x,y,w,42,()->{if(g.story.route==step) choose(g,index);});
            }
        }
        if(step==4) {
            g.button(p,31,280,167,"Записать маршрут",GOLD,g::next);
            p.fit("K8   →   ПИРС   →   БУЙ   →   МАЯК",207,288,g.right()-207,MINT,false);
        } else {
            g.button(p,31,280,81,"04  Джо",BLUE,()->g.read(3));
            g.button(p,118,280,88,"05  Вход",BLUE,()->g.read(4));
            p.fit(error.isEmpty()?"Нажмите узел в золотой рамке.":error,216,288,g.right()-216,error.isEmpty()?MUTED:PINK,false);
        }
    }

    private void icon(Pixel p,int x,int y,int col,int color) {
        if(col<2) {
            p.rect(x,y+7,16,2,color);
            for(int i=1;i<16;i+=6) p.rect(x+i,y+4,2,10,color);
            if(col==0) p.rect(x+2,y,12,3,color);
        } else if(col==2) {
            p.rect(x+7,y,2,10,color);
            p.rect(x+4,y+2,8,3,color);
            p.rect(x+2,y+9,12,3,color);
        } else {
            p.rect(x+6,y+5,4,8,color);
            p.rect(x+4,y+11,8,3,color);
            p.rect(x+5,y,6,4,color);
            p.line(x,y+4,x+3,y+2,color);
            p.line(x+12,y+2,x+15,y+4,color);
        }
        p.rect(x,y+15,16,1,color);
    }

    private void choose(Game g,int row) {
        int col=g.story.route;
        if(row==rejected) {
            rejected=-1;
            error="";
            return;
        }
        rejected=row;
        if(row==PATH[col]) {
            rejected=-1;
            g.story.route++;
            error="";
            g.sound.success();
            g.save();
        } else if(col==0) error=row==0?"Пропуск ещё не действовал.":"Пропуск не совпал.";
        else if(col==2 && row==1) error="Это раньше отправки.";
        else error=NODES[col][row].data.startsWith("F6")?"Другой размер файла.":"Метка изменилась.";
    }
}
