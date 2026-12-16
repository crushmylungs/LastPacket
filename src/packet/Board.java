package packet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static packet.Story.Step.*;
import static packet.Story.CLUES;
import static packet.Pixel.*;

/** Две карточки улики дают вопрос. В данных первым записан верный ответ. */
class Board {
    record Link(Story.Step step,int a,int b,String question,String correct,String wrong,String other) {}
    static final Link[] LINKS={
        new Link(FIRST,0,1,"С кем Марк планировал встретиться?",
            "Джо. Время и ориентир совпадают со словами Евы.",
            "Евой. Она сама ждала у часов в 20:40.",
            "Ридом. Он предложил принести опись."),
        new Link(FIRST,1,2,"Почему Джо предложила другое место?",
            "Из-за съёмок проход к часам вокзала перекрыт.",
            "Марк уже был в кадре и не хотел, чтобы его узнали.",
            "Вокзал закрыли, они договорились встретиться дома."),
        new Link(SECOND,1,3,"Что подтвердило вложение о переносе встречи?",
            "По просьбе Марка встречу сдвинули на полчаса, к шкафчикам.",
            "Марк подтвердил перенос и пришёл к шкафчикам.",
            "Джо отменила встречу и попросила оставить оригинал охране."),
        new Link(SECOND,3,4,"Почему приглашение подходит для отправки оригинала?",
            "Комната и пропуск из вложения совпали с данными ПРИЧАЛА.",
            "Буква M в пропуске однозначно указывает на Марка.",
            "Адресат приглашения уже скачал 48 МБ."),
        new Link(THIRD,4,5,"Попадает ли вход в срок пропуска?",
            "Да. В Нью-Йорке было ещё 16 мая, 21:24.",
            "Нет. K8 относится к следующему вечеру.",
            "Нет. Пропуск начинал действовать после передачи."),
        new Link(THIRD,3,6,"Какие события подтверждает время передачи?",
            "Файл ушёл позже назначенного часа. Была ли встреча, неизвестно.",
            "Марк точно видел Джо за 21 минуту до передачи.",
            "Передача доказывает, что Марк пропустил встречу."),
        new Link(LAST,6,10,"Как связан доставленный файл с прошлой службой Рида?",
            "Подпись после увольнения подозрительна. Автора подмены мы не знаем.",
            "Сервер подтвердил, что Рид подписал опись в мае.",
            "Файл с описью поступил с личного компьютера Джо."),
        new Link(LAST,0,11,"Что настораживает в письмах с одного адреса?",
            "Об архиве спрашивают без подсказки Рида. Личность стоит проверить.",
            "Ева призналась, что прочитала сообщение брата.",
            "Второе письмо доказывает, что оба отправил Марк.")
    };
    private static final String[] HINTS={
        "Кто слышал первоначальный план, а кто предложил его?",
        "Сравните слова о проходе с тем, что видно на месте.",
        "Сопоставьте первое предложение с окончательным временем.",
        "Сравните реквизиты от коллеги с пропуском сервиса.",
        "Сопоставьте разрешённый интервал с фактическим входом.",
        "Уточните, что произошло после назначенного часа.",
        "Как связаны метка отправления и слова Марка о службе?",
        "Прочитайте просьбы заказчицы в начале и конце дела."
    };
    private static final String[] WHY={
        "Ева пересказала слова Марка. Встречу предложила его коллега.",
        "Надпись объясняет перекрытие. По силуэтам нельзя узнать Марка.",
        "Вложение подтверждает план, но не явку на встречу.",
        "Пропуск указывает на комнату. Он не подтверждает личность или скачивание.",
        "В схеме время местное. Сравните 21:24 с интервалом 21:15–21:45.",
        "Журнал фиксирует отправку файла. О встрече в нём нет записи.",
        "Дата противоречит сроку службы. Кто поставил подпись, пока неизвестно.",
        "Рид не упоминал архив. Это повод проверить, кто прислал письмо."
    };
    private int mistakes;
    int hint;
    int first=-1,second=-1,pair=-1;
    private String note="";
    final List<String> choices=new ArrayList<>();

    void clear() {
        first=second=pair=-1;
        hint=0;
        note="";
    }

    private void pick(int id) {
        note="";
        if(first==id) clear();
        else if(second==id) second=-1;
        else if(first<0 || second>=0) {first=id;second=-1;}
        else second=id;
    }

    private void connect(Story story) {
        for(int i=0;i<LINKS.length;i++) {
            Link l=LINKS[i];
            if((l.a==first && l.b==second || l.b==first && l.a==second)
                && (story.step==l.step || story.linked[i])) {
                pair=i;
                mistakes=0;
                choices.clear();
                choices.addAll(List.of(l.correct,l.wrong,l.other));
                Collections.shuffle(choices);
                return;
            }
        }
        clear();
        Link next=pending(story);
        note=next==null?"Сейчас нет новых связей.":hintFor(next);
    }

    private void answer(Game g,String chosen) {
        if(!chosen.equals(LINKS[pair].correct)) {
            note=WHY[pair];
            mistakes++;
            if(mistakes==3) {
                Missions.shuffleAgain(choices);
                mistakes=0;
                note+="  •  Перемешано";
            }
            return;
        }
        g.story.linked[pair]=true;
        clear();
        note="Вывод записан. Найдите ещё одну связь.";
        for(int i=0;i<LINKS.length;i++) {
            if(LINKS[i].step==g.story.step && !g.story.linked[i]) {
                g.save();
                g.sound.success();
                return;
            }
        }
        g.next();
    }

    // Индекс улики -> ячейка сетки. Каждая доказуемая пара делит одну границу.
    static final int[] CELL={1,2,3,6,5,4,7,8,9,10,11,0};
    static int x(int id,boolean split) {return 31+CELL[id]%4*(split?97:146);}
    static int y(int id) {return 92+CELL[id]/4*48;}

    private void thread(Pixel p,int a,int b,boolean split,int color) {
        int left=Math.min(x(a,split),x(b,split)),top=Math.min(y(a),y(b));
        int width=split?86:135;
        if(y(a)==y(b)) p.rect(left+width,top+17,11,3,color);
        else p.rect(left+width/2-1,top+36,3,12,color);
    }

    static String hintFor(Link link) {return HINTS[List.of(LINKS).indexOf(link)];}

    Link pending(Story s) {
        for(int i=0;i<LINKS.length;i++)
            if(s.step==LINKS[i].step && !s.linked[i]) return LINKS[i];
        return null;
    }

    void draw(Game g,Pixel p) {
        if(pair>=0) {question(g,p);return;}
        Story s=g.story;
        boolean split=g.split();
        int right=g.right(),w=split?86:135;
        int n=0;
        for(boolean done:s.linked) if(done) n++;
        p.fit("Выберите две улики. Повторный клик снимает выбор.",30,66,right-145,MUTED,false);
        g.button(p,right-106,58,106,"Выводы   "+n,GOLD,()->g.open(Game.App.NOTES));
        p.box(24,85,right-18,146,0x49322c,0x8c6441);
        for(int j=90;j<228;j+=6)
            for(int i=27+j%7;i<right;i+=9) p.rect(i,j,2,1,0x593b2e);
        Link next=pending(s);
        for(int i=0;i<LINKS.length;i++) if(s.linked[i]) {
            Link l=LINKS[i];
            thread(p,l.a,l.b,split,l.a==first || l.b==first?MINT:PINK);
        }
        for(int i=0;i<s.count();i++) {
            int id=i, x=x(i,split),y=y(i);
            boolean selected=i==first || i==second;
            int paper=selected?GOLD:g.over(x,y,w,36)?WHITE:0xead8b8;
            p.rect(x,y,w,36,paper);
            p.fit(String.format("%02d",i+1),x+6,y+6,14,0x853724,false);
            p.fit(CLUES[i].title(),x+23,y+6,w-26,INK,false);
            p.fit(CLUES[i].detail(),x+6,y+21,w-10,0x383949,false);
            g.clickArea(x,y,w,36,()->pick(id));
        }
        if(first>=0) {
            String title=CLUES[first].title()+(second>=0?"  +  "+CLUES[second].title():"  /  Выберите вторую улику");
            p.fit(title,31,247,right-31,GOLD,false);
            g.button(p,31,272,119,"Читать первую",BLUE,()->g.read(first));
            if(second>=0) {
                g.button(p,158,272,119,"Читать вторую",BLUE,()->g.read(second));
                g.button(p,right-115,272,115,"Связать",GOLD,()->connect(s));
            }
        } else {
            p.fit(note.isEmpty()?"Красные линии соединяют доказанные пары.":note,31,242,right-31,WHITE,false);
            p.fit(next!=null?next.question:s.step==END?"Все выводы записаны.":"Новые улики появятся по ходу дела.",31,261,right-31,GOLD,false);
            if(next!=null) {
                String label=hint==0?"Намёк":hint==1?"Подсказать пару":"Скрыть";
                g.button(p,31,282,120,label,BLUE,()->{
                    hint=(hint+1)%3;
                    note=switch(hint) {
                        case 1 -> hintFor(next);
                        case 2 -> CLUES[next.a].title()+" + "+CLUES[next.b].title();
                        default -> "";
                    };
                });
                p.fit("Выберите пару и нажмите «Связать».",164,290,right-164,MUTED,false);
            } else g.button(p,31,282,160,"К текущей цели",GOLD,g::objective);
        }
    }

    private void question(Game g,Pixel p) {
        Link l=LINKS[pair];
        int w=g.right()-33;
        p.fit(CLUES[first].title()+"  +  "+CLUES[second].title(),33,76,w,GOLD,false);
        p.fit(l.question,33,106,w,WHITE,false);
        if(g.story.linked[pair]) p.wrap(l.correct,33,150,w/6,15,MINT);
        else {
            int y=146;
            for(String option:choices) {
                g.button(p,33,y,w,option,BLUE,()->answer(g,option));
                y+=34;
            }
        }
        p.wrap(note,33,246,w/6,14,PINK);
        g.button(p,33,281,136,"К карточкам",GOLD,this::clear);
    }
}
