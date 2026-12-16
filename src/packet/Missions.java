package packet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static packet.Pixel.*;
import static packet.Story.Step.*;

/** Верные реплики идут по порядку, на экране их перемешиваем. */
class Missions {
    private static final String[] NEXT={
        "Кто предлагает встретиться у часов?",
        "Кто просит перенести встречу?",
        "Полчаса спустя будет 21:10. Кто отвечает?",
        "Время есть. Осталось уточнить место.",
        "Как Джо отвечает на вопрос о месте?"
    };
    private static final String[] AUTHORS={"Джо","Марк"};
    private static final String[] INVITES={
        "16 мая   /   ПРИЧАЛ    •    R-17    /    M4",
        "15 мая   /   ПРИЧАЛ    •    R-17    /    M4",
        "16 мая   /   ПРИЧАЛ    •    R-71    /    M4",
        "16 мая   /   ПРИЧАЛ    •    R-17    /    M7"
    };
    final Station station=new Station();
    private final Route route=new Route();
    final List<Integer> order=new ArrayList<>(),selected=new ArrayList<>();
    private Story.Step prepared;
    String error="",code="";
    boolean reasoning;
    private int mistakes;
    private final int[] sender=new int[Story.LINES.length];

    void draw(Game g,Pixel p) {
        if(prepared!=g.story.step) {
            prepared=g.story.step;
            mistakes=0;
            selected.clear();
            error="";
            order.clear();
            int size=switch(prepared) {
                case CHAT -> Story.LINES.length;
                case INVITE -> INVITES.length;
                case SIGNATURE -> 4;
                default -> 0;
            };
            for(int i=0;i<size;i++) order.add(i);
            Collections.shuffle(order);
        }
        switch(prepared) {
            case CHAT -> chat(g,p);
            case PHOTO -> station.inspect(g,p);
            case INVITE -> invite(g,p);
            case ROUTE -> route.draw(g,p);
            case ALBUM -> station.album(g,p);
            case PASSWORD -> password(g,p);
            case COMPARE -> compare(g,p);
            case SIGNATURE -> signature(g,p);
            default -> throw new IllegalStateException("Нет задания");
        }
    }

    private void chat(Game g,Pixel p) {
        int n=selected.size(),right=g.right();
        p.fit("16 мая   /   Нажимайте имя автора в порядке разговора. Два фрагмента лишние.",31,65,right-31,WHITE,false);
        p.fit("Сверху ваш диалог. Имя меняет автора, ↑ сдвигает реплику вверх, × убирает.",31,81,right-31,MUTED,false);
        int y=99;
        for(int i=0;i<n;i++) {
            int id=selected.get(i),pos=i,who=sender[id];
            p.rect(31,y,right-140,22,who==0?0x204b4c:0x26456d);
            p.fit((i+1)+"   "+Story.LINES[id],36,y+7,right-149,WHITE,false);
            g.row(p,right-104,y,49,22,AUTHORS[who],true,()->{sender[id]=1-who;error="";});
            if(i>0) g.row(p,right-51,y,23,22,"↑",false,()->{Collections.swap(selected,pos,pos-1);error="";});
            g.row(p,right-24,y,24,22,"×",false,()->{selected.remove(pos);error="";});
            y+=25;
        }
        for(int id:order) if(!selected.contains(id)) {
            p.rect(31,y,right-140,22,SOFT);
            p.fit(Story.LINES[id],36,y+7,right-149,WHITE,false);
            for(int i=0;i<2;i++) {
                int who=i;
                g.row(p,right-104+i*54,y,50,22,AUTHORS[i],false,()->{
                    if(selected.size()==5) {error="Уберите лишнюю реплику кнопкой ×.";return;}
                    sender[id]=who;
                    selected.add(id);
                    error="";
                });
            }
            y+=25;
        }
        g.button(p,31,282,123,"Проверить   "+n+" / 5",GOLD,()->checkChat(g));
        String tip=g.story.easy && n==0?NEXT[0]:"Составьте диалог из пяти реплик.";
        p.fit(error.isEmpty()?tip:error,163,290,right-163,error.isEmpty()?MINT:PINK,false);
    }

    // Переставляем только свободные варианты. Выбранные реплики остаются в диалоге.
    private void mistake(String why) {
        error=why;
        mistakes++;
        if(mistakes<3) return;
        mistakes=0;
        order.removeAll(selected);
        shuffleAgain(order);
        order.addAll(selected);
        error+="  •  Перемешано";
    }

    static void shuffleAgain(List<?> cards) {
        Object first=cards.get(0);
        Collections.shuffle(cards);
        // Даже при случайном совпадении первая карточка сменится.
        if(first.equals(cards.get(0))) Collections.swap(cards,0,1);
    }

    String chatMove() {
        String[] why={"Джо обращается к Марку и предлагает встречу.",
            "Марк отвечает, что опоздает.","Полчаса после 20:40 — это 21:10.",
            "Время уже известно, место ещё нет.","Джо отвечает на вопрос о месте."};
        for(int i=0;i<5;i++) {
            String line="Реплика "+(i+1)+" — «"+Story.LINES[i]+"» ";
            if(i>=selected.size() || selected.get(i)!=i)
                return line+"Автор — "+AUTHORS[i%2]+". "+why[i];
            if(sender[i]!=i%2)
                return "В строке "+(i+1)+" нажмите на имя, чтобы сменить автора на «"+AUTHORS[i%2]+"». "+why[i];
        }
        return "Все пять реплик на месте. Нажмите «Проверить», чтобы сохранить разговор.";
    }

    private void checkChat(Game g) {
        for(int i=0;i<5;i++) {
            if(i>=selected.size() || selected.get(i)!=i) {
                if(i==selected.size()) error="Не хватает реплик. Добавьте ещё "+(5-i)+".";
                else if(selected.get(i)>=5) mistake("Строка "+(i+1)+" из другого дня.");
                else mistake(g.story.easy?NEXT[i]:"Реплика "+(i+1)+" идёт в другом месте.");
                return;
            }
            // Джо начинает разговор, дальше собеседники отвечают по очереди.
            if(sender[i]!=i%2) {
                mistake("Проверьте автора реплики "+(i+1)+".");
                return;
            }
        }
        g.next();
    }

    private void invite(Game g,Pixel p) {
        int w=g.right()-31;
        p.fit("ВХОДЯЩИЕ МАРКА   /   Четыре пропуска на 21:15 – 21:45",31,73,w,GOLD,false);
        p.fit("Какой пропуск прислали для встречи? Сверьте дату, комнату и код.",31,95,w,WHITE,false);
        for(int i=0;i<order.size();i++) {
            int id=order.get(i);
            g.row(p,31,119+32*i,w,28,INVITES[id],false,()->{
                if(id==0) g.next();
                else mistake(switch(id) {
                    case 1 -> "Этот пропуск истёк накануне встречи.";
                    case 2 -> "Номер комнаты отличается от указанного Джо.";
                    default -> "Комната верная. Сверьте код пропуска.";
                });
            });
        }
        p.fit(error,31,255,w,PINK,false);
        g.button(p,31,280,185,"04   /   Вложение Джо",BLUE,()->g.read(3));
    }

    void digit(int n) {if(code.length()<6) code+=n;error="";}
    void erase() {if(!code.isEmpty()) code=code.substring(0,code.length()-1);error="";}
    void unlock(Game g) {
        if(code.equals("070635")) g.next();
        else if(!g.story.easy) error="Проверьте порядок по памятке.";
        else if(code.length()!=6) error="Введите все шесть цифр.";
        else if(!code.startsWith("07")) error="Проверьте номер шкафчика.";
        else if(!code.startsWith("0706")) error="Сверьте час на фото.";
        else error="Сверьте минуты на фото.";
    }

    private void password(Game g,Pixel p) {
        int x=g.split()?222:364;
        p.text("МАЯК   /   F6",33,85,GOLD,2);
        p.text("Откройте улики для просмотра",33,119,MUTED);
        int[] clues={7,2,9};
        for(int i=0;i<clues.length;i++) {
            int id=clues[i];
            g.button(p,33,139+i*34,167,Story.CLUES[id].title(),BLUE,()->g.read(id));
        }
        p.text(g.story.easy?"Шкафчик + часы + минуты":"Клавиши 0-9 или кнопки.",33,254,WHITE);
        p.fit(g.story.easy?"По две цифры. Сохраняйте нули.":"Backspace стирает. Enter проверяет.",33,271,x-40,MUTED,false);
        p.fit(error,33,294,x-42,PINK,false);
        p.center(code+"_".repeat(6-code.length()),x+93,87,WHITE,3);
        for(int i=0;i<10;i++) {
            int n=(i+1)%10;
            g.button(p,x+i%3*65,130+i/3*33,56,""+n,BLUE,()->digit(n));
        }
        g.button(p,x+65,229,121,"СТЕРЕТЬ",MUTED,this::erase);
        g.button(p,x,271,186,"ОТКРЫТЬ АРХИВ",GOLD,()->unlock(g));
    }

    private static final String[] FIELD={"Дело","Хранилище","Пломба","Предмет","Дата","Статус","Подпись","Лот"};
    private static final String[] ORIGINAL={"17-205 / лист 2","Бруклин 04","NY-3851","Книга выдачи",
            "28 января","На хранении","Д. Миллер","018-17"};
    private static final String[] COPY={"17-205 / лист 2","Бруклин 04","NY-3581","Книга выдачи",
            "03 мая","Выдано","Н. Рид","018-17"};

    private void compare(Game g,Pixel p) {
        if(reasoning) {conclusion(g,p);return;}
        int gap=12,w=(g.right()-31-gap)/2;
        p.fit("Найдите четыре отличия. Нажмите на поле любого листа, ещё раз — снять отметку.",31,67,g.right()-31,WHITE,false);
        for(int side=0;side<2;side++) {
            int x=31+side*(w+gap);
            p.rect(x+2,91,w,180,INK);
            p.rect(x,89,w,180,0xeee0bf);
            p.rect(x,89,w,23,side==0?0xc1dbce:0xe9b58e);
            p.fit(side==0?"NYPD    /    КОПИЯ ДЖО":"NYPD    /    ХРАНИЛИЩЕ",x+8,97,w-16,INK,false);
            for(int i=0;i<FIELD.length;i++) {
                int id=i,y=113+19*i;
                if(selected.contains(id)) p.rect(x+3,y,w-6,18,GOLD);
                else if(g.over(x,y,w,19)) p.rect(x+3,y,w-6,18,WHITE);
                p.fit(FIELD[i],x+9,y+5,72,0x755243,false);
                p.fit(side==0?ORIGINAL[i]:COPY[i],x+87,y+5,w-93,INK,false);
                p.rect(x+6,y+18,w-12,1,0xd3c09d);
                g.clickArea(x,y,w,19,()->{
                    error="";
                    if(selected.contains(id)) selected.remove(Integer.valueOf(id));
                    else selected.add(id);
                });
            }
        }
        g.button(p,31,282,133,"Сверить   "+selected.size()+" / 4",GOLD,()->{
            for(int i=0;i<FIELD.length;i++) {
                boolean different=!ORIGINAL[i].equals(COPY[i]);
                if(selected.contains(i)!=different) {
                    if(!g.story.easy) error=different?"Пропущено отличие.":"Отмечено совпадение.";
                    else error=FIELD[i]+(different?" — значения разные.":" — значения совпадают.");
                    return;
                }
            }
            reasoning=true;
            error="";
        });
        p.fit(error,175,290,g.right()-175,PINK,false);
    }

    private void conclusion(Game g,Pixel p) {
        int w=g.right()-31;
        p.fit("ЧЕТЫРЕ ИЗМЕНЕНИЯ    /    ЛИСТ 2",31,73,w,GOLD,false);
        p.fit("Пломба NY-3581    •    Выдано    •    03 мая    •    Н. Рид",31,99,w,WHITE,false);
        p.fit("В записи 11 Марк назвал месяц моего ухода. Что подозрительно?",31,126,w,MINT,false);
        g.button(p,31,151,w,"В номере пломбы поменяли местами две цифры.",BLUE,
            ()->error="Возможна описка. Сверьте дату с моей службой.");
        g.button(p,31,184,w,"В мае я уже не мог подписать выдачу от имени NYPD.",BLUE,g::next);
        g.button(p,31,217,w,"На втором листе книга уже выдана.",BLUE,
            ()->error="Статус мог измениться законно. Кто оформил выдачу?");
        p.fit(error,31,258,w,PINK,false);
        g.button(p,209,282,174,"11   /   Запись Марка",BLUE,()->g.read(10));
        g.button(p,31,282,162,"К обеим описям",MUTED,()->{reasoning=false;error="";});
    }

    private void signature(Game g,Pixel p) {
        p.fit("Какой бланк мог стать образцом подписи Рида?",31,68,g.right()-31,GOLD,false);
        p.fit("Сравните кляксу, росчерк и наклон последнего штриха. Найдите совпадение.",31,83,g.right()-31,MUTED,false);
        int middle=g.split()?221:320;
        int w=g.split()?88:130;
        p.center("ОПИСЬ  /  03 МАЯ",middle,106,WHITE,1);
        autograph(p,middle-w/2,120,0,w);
        String[] dates={"18 ЯНВ","27 ЯНВ","09 ФЕВ","22 ДЕК"};
        for(int i=0;i<4;i++) {
            int x=31+i*(g.split()?97:146),id=order.get(i);
            autograph(p,x,195,id,w);
            g.button(p,x,249,w,dates[id],BLUE,()->{
                if(id==0) g.next();
                else mistake(switch(id) {
                    case 1 -> "Клякса сдвинута вправо.";
                    case 2 -> "Последний штрих уходит выше.";
                    default -> "Нижняя линия здесь горизонтальна.";
                });
            });
        }
        p.text(error,31,293,PINK);
    }

    private void autograph(Pixel p,int x,int y,int variant,int w) {
        var original=p.g.getTransform();
        p.g.translate(x,y);
        p.g.scale(w/130.0,1);
        x=0;
        y=0;
        p.rect(x,y,130,48,0xe3ceaa);
        p.rect(x+6,y+35,118,1,0x92755a);
        int[] xs={11,25,24,41,34,52,61,73,59,46,54,76,80,74,89,95,87,111};
        int[] ys={32,9,30,8,26,17,7,10,19,38,21,34,23,32,28,21,32,variant==2?10:21};
        for(int i=1;i<xs.length;i++) {
            p.line(x+xs[i-1],y+ys[i-1],x+xs[i],y+ys[i],0x213566);
            p.line(x+xs[i-1]+1,y+ys[i-1],x+xs[i]+1,y+ys[i],0x213566);
        }
        p.oval(x+(variant==1?70:60),y+28,5,4,0x213566);
        p.line(x+29,y+39,x+116,y+(variant==3?39:30),0x213566);
        p.g.setTransform(original);
    }
}
