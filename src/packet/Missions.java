package packet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static packet.Pixel.*;
import static packet.Story.Step.*;

/** У каждого задания фиксированный ответ. Меняется только порядок строк. */
class Missions {
    // Соседние блоки стыкуются по меткам слева и справа.
    static final String[][] BLOCKS={
        {"СТАРТ   Джо, в отделе              B2","B2      о подмене пока             R5",
         "R5      ни слова. Сегодня          E3","E3      к 20:40 подойду            C8",
         "C8      к часам.                   КОНЕЦ","R5      в среду встречу            L9",
         "A3      у входа.                   КОНЕЦ","B7      не сообщай                 E3"},
        {"СТАРТ   Выезд М. Лейна             J4","J4      16 мая. Объект:            F1",
         "F1      старый вокзал,             H6","H6      главный зал, часы          K2",
         "K2      над кассами.               D9","D9      Доступ до 22:00.           КОНЕЦ",
         "J4      17 мая. Выход              Z3","H6      зал ожидания               N1",
         "T7      Доступ до 20:00.           КОНЕЦ"}
    };
    record Letter(String header,String text) {}
    static final Letter[] LETTERS={
        new Letter("16.05  Джо / Кино","У часов сегодня снимают кино. Встречу переношу на 21:10 к шкафчикам на старом вокзале. Я возьму бумажный экземпляр. Приглашение придёт отдельно. Наша комната R-17. Отправь туда оригинал, ровно 48 МБ."),
        new Letter("16.05  Доставка M4","ПРИЧАЛ. Комната R-17, разовый пропуск M4. Вход 16 мая с 21:15 до 21:45 по Нью-Йорку. Загрузки доступны до конца сеанса."),
        new Letter("15.05  Джо / Смена","Марк, на завтра заявка одобрена. В 20:40 встретимся у часов. Я принесу опись из хранилища. На ней стоит подпись Рида. Помнишь того детектива, что уволился в феврале?"),
        new Letter("16.05  Киноклуб","Встречу киноклуба переносим на 21:10. Вход в зал через южные двери. Билеты продают в старом здании вокзала, касса под часами."),
        new Letter("16.05  Доставка M7","ПРИЧАЛ. Комната R-71. Пропуск M7. Вход 16 мая с 21:15 до 21:45. Для превью используйте файл объёмом не более 8 МБ."),
        new Letter("16.05  Джо / Обед","В 14:00 ждём тебя у шкафчиков отдела. Принеси старую опись. И да, я нашла номер Рида в справочнике частных детективов."),
        new Letter("15.05  Доставка M4","ПРИЧАЛ. Комната R-17. Вчерашний сеанс закрыт, 15 мая в 21:45 истёк срок приглашения. Для повторного входа потребуется новый пропуск."),
        new Letter("16.05  Ева / Дом","Я дома с семи. Нашла тот снимок с вокзала. Приезжай посмотреть. Купила апельсины, прямо как тогда.")
    };

    record Table(String task,String help,String header,String[] rows) {}
    static final Table[] LOG={
        new Table("Найдите вход по приглашению из переписки.",
            "16 мая, R-17, M4, 21:15-21:45 местного времени. UTC на 4 часа впереди.",
            "ДАТА      UTC       КОМНАТА      ПРОПУСК      СЕАНС",new String[]{
            "17.05     01:24     R-17         M4           K8",
            "16.05     21:24     R-17         M4           S2",
            "17.05     01:14     R-17         M4           K3",
            "17.05     01:25     R-71         M4           P6",
            "17.05     01:38     R-17         M7           A9",
            "17.05     01:46     R-17         M4           B4",
            "16.05     01:26     R-17         M4           H1"}),
        new Table("Найдите завершённую отправку оригинала.",
            "Сеанс K8. Объём просила Джо. Стрелка > означает отправку, < означает приём.",
            "UTC       СЕАНС     ОБЪЁМ      ХОД      РЕЗУЛЬТАТ      МЕТКА",new String[]{
            "01:31     K8        48 МБ       >       ГОТОВО         F6",
            "01:25     K8         8 МБ       >       ГОТОВО         F1",
            "01:28     K8        48 МБ       >       ОБРЫВ          F4",
            "01:29     K8        48 МБ       <       ГОТОВО         C5",
            "01:31     K3        48 МБ       >       ГОТОВО         A3",
            "01:30     K8        48 МБ       >       ОТМЕНА         F5",
            "01:34     K8        84 МБ       >       ГОТОВО         F7"}),
        new Table("Куда дошла отправка F6? Проследите маршрут от K8.",
            "Начните с K8. Переходите по узлам с меткой F6. Выберите строку приёма в хранилище.",
            "UTC       ОТКУДА     КУДА        МЕТКА     ТИП",new String[]{
            "01:33     БУЙ        МАЯК        F6        ХРАНЕНИЕ",
            "01:31     K8         ПИРС        F6        ПЕРЕСЫЛКА",
            "01:32     ПИРС       БУЙ         F6        ПЕРЕСЫЛКА",
            "01:32     ПИРС       ПОРТ        F5        ХРАНЕНИЕ",
            "01:33     БУЙ        БЕРЕГ       F1        ХРАНЕНИЕ",
            "01:33     ДОК        РИФ         F6        ХРАНЕНИЕ",
            "01:31     K3         ДОК         F6        ПЕРЕСЫЛКА"})
    };
    static final Letter[][] FILES={
        {new Letter("F6 / МАЯК","Резервная копия. Номер арендованного Марком шкафчика на день встречи, затем время на часах с детского снимка. Шесть цифр с нулями."),
         new Letter("F5 / ПОРТ","Рабочая копия. Код из номера комнаты и четырёх цифр начала смены. Обновляется каждый понедельник."),
         new Letter("F6 / РИФ","Сеанс K3. Доступ по времени отправки и номеру ряда. Клиент отдела кадров."),
         new Letter("F1 / МАЯК","Пробная выгрузка. Введите последние шесть цифр номера телефона владельца.")},
        {new Letter("Договор 514","Старый вокзал. Марк Лейн. Шкафчик 07, ряд Б. Оплачено с 14 по 20 мая."),
         new Letter("Договор 518","Старый вокзал. Джо Ортис. Шкафчик 14, ряд А. Договор с 15 по 18 мая."),
         new Letter("Договор 221","Старый вокзал. Марк Лейн. Шкафчик 19, ряд Б. Срок с 7 по 13 мая. Закрыт."),
         new Letter("Договор 612","Старый вокзал. М. Лейн. С 21 мая арендован шкафчик 23 вместо прежнего.")},
        {new Letter("Снимок 27","Двое детей под часами вокзала. Подпись: «Марк и Ева, дождь. Шесть тридцать пять утра». Отсканировано в 15:20."),
         new Letter("Снимок 08","Вокзальные часы в 20:40. Под ними рабочие разбирают декорации. Вчерашнее фото из газеты."),
         new Letter("Снимок 32","Взрослые Марк и Ева на вокзале. В отражении стекла видны часы, 17:45. Подпись: «Вернулись»."),
         new Letter("Снимок 11","На причале маленький Марк с отцом. Цифры на борту катера: 0632. Время на обороте: 12:05.")}
    };

    final List<Integer> order=new ArrayList<>(),selected=new ArrayList<>();
    int preview=-1;
    String error="",code="";
    private Story.Step prepared;
    private int folder=-1;

    private void prepare(Story.Step step,int page,int size) {
        if(step==prepared && page==folder) return;
        prepared=step;
        folder=page;
        preview=-1;
        error="";
        code="";
        selected.clear();
        order.clear();
        for(int i=0;i<size;i++) order.add(i);
        Collections.shuffle(order);
    }

    void draw(Game g,Pixel p) {
        switch(g.story.step) {
            case NOTE,STUB -> blocks(g,p);
            case INBOX,RECEIPT,SEARCH -> letters(g,p);
            case SESSION,SEND,SERVER -> log(g,p);
            case PASSWORD -> password(g,p);
            case TIMELINE -> timeline(g,p);
            case COMPARE -> compare(g,p);
            case SIGNATURE -> signature(g,p);
            default -> throw new IllegalStateException("Нет задания");
        }
    }

    void difficultyChanged() {
        if(prepared==NOTE || prepared==STUB) {
            prepared=null;
            selected.clear();
        }
    }

    private void blocks(Game g,Pixel p) {
        boolean draft=g.story.step==NOTE;
        String[] parts=BLOCKS[draft?0:1];
        int need=draft?5:6;
        prepare(g.story.step,0,g.story.easy?need+1:parts.length);
        int right=g.right(),w=g.split()?213:285,x=g.split()?255:343;
        p.fit("Соберите "+need+" блоков. Правая метка ведёт к следующей левой.",31,68,right-31,WHITE,false);
        p.fit("Начните со СТАРТА. Клик по выбранному отменяет его и следующие.",31,83,right-31,MUTED,false);
        int y=101;
        for(int id:order) {
            int position=selected.indexOf(id);
            g.row(p,31,y,w,18,"",position>=0,()->{
                error="";
                if(position>=0) selected.subList(position,selected.size()).clear();
                else if(selected.size()<need) selected.add(id);
            });
            int c=position>=0?INK:WHITE;
            // Метки отделены от текста двумя и более пробелами.
            String[] fields=parts[id].split("  +");
            if(position>=0) p.text(""+(position+1),35,y+5,INK);
            p.fit(fields[0],46,y+5,36,c,false);
            p.fit(fields[1],86,y+5,w-101,c,false);
            p.fit(fields[2],31+w-41,y+5,39,c,false);
            y+=20;
        }
        p.text("Сборка   "+selected.size()+" / "+need,x,106,GOLD);
        if(selected.isEmpty()) {
            p.wrap(g.story.easy?"Сначала найдите СТАРТ. Справа будет код начала следующего блока. Один блок лишний.":"Три блока лишние. Найдите цепочку до КОНЦА.",x,133,(right-x)/6,15,WHITE);
        }
        for(int i=0;i<selected.size();i++)
            p.fit(parts[selected.get(i)].substring(8).strip(),x,126+i*16,right-x,WHITE,false);
        int by=g.split()?226:248;
        g.button(p,x,by,g.split()?150:111,"Проверить",GOLD,()->{
            if(selected.size()!=need) {error="Нужно выбрать "+need+" блоков.";return;}
            for(int i=0;i<need;i++) if(selected.get(i)!=i) {
                error="Разрыв у блока "+(i+1)+". Сверьте обе метки.";
                return;
            }
            g.next();
        });
        g.button(p,g.split()?x:466,g.split()?256:248,g.split()?150:130,"Перемешать",BLUE,()->{
            selected.clear();Collections.shuffle(order);error="";
        });
        p.text(error,31,293,PINK);
    }

    private void letters(Game g,Pixel p) {
        boolean search=g.story.step==SEARCH;
        int page=search?g.story.found:0;
        Letter[] items=search?FILES[page]:LETTERS;
        prepare(g.story.step,page,items.length);
        String task=switch(g.story.step) {
            case INBOX -> "Какое письмо коллеги меняет место встречи из черновика?";
            case RECEIPT -> "Найдите действующее приглашение для встречи из правки Джо.";
            default -> new String[]{"Выберите памятку по метке файла и серверу из журнала.",
                "Найдите нужную аренду по памятке и дате встречи.","Найдите снимок из памятки. Сравните место и возраст."}[page];
        };
        p.fit(task,31,69,g.right()-31,GOLD,false);
        p.fit("Выберите документ слева. Сверьте его с уликами в досье.",31,85,g.right()-31,MUTED,false);
        int x=g.split()?169:229;
        int y=104;
        for(int id:order) {
            g.row(p,31,y,x-45,22,items[id].header,preview==id,()->{preview=id;error="";});
            y+=25;
        }
        if(preview<0) p.text("Выберите документ",x,118,WHITE);
        else {
            p.text(items[preview].header,x,118,BLUE);
            p.wrap(items[preview].text,x,141,(g.right()-x)/6,14,WHITE);
            g.button(p,x,249,176,search?"ДОБАВИТЬ К УЛИКАМ":"ОТМЕТИТЬ ПИСЬМО",GOLD,()->{
                int answer=g.story.step==RECEIPT?1:0;
                if(preview!=answer) {
                    error=search?"Сверьте владельца, дату и описание.":"Проверьте дату, автора и детали письма.";
                    return;
                }
                if(search) {
                    g.story.found++;
                    if(page<2) {g.save();g.sound.success();g.read(7+page);return;}
                }
                g.next();
            });
        }
        p.fit(error,x,288,g.right()-x,PINK,false);
    }

    private void log(Game g,Pixel p) {
        int page=g.story.step.ordinal()-SESSION.ordinal();
        Table t=LOG[page];
        prepare(g.story.step,page,t.rows.length);
        p.text(t.task,31,67,GOLD);
        p.fit(t.help,31,84,g.right()-31,WHITE,false);
        p.mono(t.header,40,102,MUTED);
        int y=117;
        for(int id:order) {
            g.row(p,31,y,g.right()-31,18,"",preview==id,()->{preview=id;error="";});
            p.mono(t.rows[id],40,y+5,preview==id?INK:WHITE);
            y+=20;
        }
        p.text(error,31,267,PINK);
        g.button(p,31,283,150,"ВЫБРАТЬ СТРОКУ",GOLD,()->{
            if(preview==0) g.next();
            else error=new String[]{"Проверьте дату после полуночи UTC, комнату и пропуск.",
                "Сравните сеанс, размер, направление и результат.",
                "Идите от K8 по F6. У другого сеанса своя цепочка."}[page];
        });
    }

    void digit(int n) {if(code.length()<6) code+=n;error="";}
    void erase() {if(!code.isEmpty()) code=code.substring(0,code.length()-1);error="";}
    void unlock(Game g) {
        if(code.equals("070635")) g.next();
        else if(!g.story.easy) error="Код не подошёл.";
        else if(code.length()!=6) error="Введите все шесть цифр.";
        else if(!code.startsWith("07")) error="Проверьте номер шкафчика.";
        else if(!code.startsWith("0706")) error="Сверьте час на фото.";
        else error="Сверьте минуты на фото.";
    }

    private void password(Game g,Pixel p) {
        prepare(PASSWORD,0,0);
        int x=g.split()?222:364;
        p.text("МАЯК   /   F6",33,85,GOLD,2);
        p.text("Откройте улики для просмотра",33,119,MUTED);
        for(int i=7;i<=9;i++) {
            int id=i;
            g.button(p,33,139+(i-7)*34,167,Story.CLUES[id].title(),BLUE,()->g.read(id));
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
    // События упорядочены по местному времени. В интерфейсе строки перемешаны.
    static final String[] EVENTS={
        "Марк пишет черновик коллеге",
        "Ева получает синий накопитель",
        "Джо отправляет правку",
        "Наступает новый час встречи",
        "Вход K8  /  17 мая, 01:24 UTC",
        "Передача оригинала  /  F6"
    };

    private void timeline(Game g,Pixel p) {
        prepare(TIMELINE,0,EVENTS.length);
        int x=g.split()?226:328,w=g.split()?185:276;
        p.fit("Расставьте события от раннего к позднему. Время смотрите в досье.",31,69,g.right()-31,GOLD,false);
        p.fit("Слева добавляйте события. Справа убирайте их повторным кликом.",31,86,g.right()-31,MUTED,false);
        p.text("СОБЫТИЯ",39,111,BLUE);
        p.text("16 МАЯ   /   НЬЮ-ЙОРК",x+8,111,BLUE);
        for(int i=0;i<order.size();i++) {
            int id=order.get(i), y=126+i*24;
            g.row(p,31,y,w,21,EVENTS[id],selected.contains(id),()->{
                if(!selected.contains(id)) selected.add(id);
                error="";
            });
            if(i<selected.size()) {
                int pos=i;
                g.row(p,x,y,w,21,(i+1)+"  "+EVENTS[selected.get(i)],false,()->{
                    selected.remove(pos);
                    error="";
                });
            }
        }
        g.button(p,31,282,123,"ПРОВЕРИТЬ",GOLD,()->{
            if(selected.size()<EVENTS.length) {error="Добавьте все события.";return;}
            for(int i=0;i<selected.size();i++) if(selected.get(i)!=i) {
                error="Проверьте позицию "+(i+1)+". В Нью-Йорке время на 4 ч меньше UTC.";
                return;
            }
            g.next();
        });
        p.wrap(error,170,282,(g.right()-170)/6,13,PINK);
    }

    private static final String[] ORIGINAL={"Дело      17-205 / лист 2","Хранилище   Бруклин 04",
        "Пломба    NY-3851","Предмет   Книга выдачи","Дата      03.05",
        "Статус    На хранении","Подпись   Д. Миллер","Лот       018-17"};
    private static final String[] COPY={"Дело      17-205 / лист 2","Хранилище   Бруклин 04",
        "Пломба    NY-3581","Предмет   Книга выдачи","Дата      03.05",
        "Статус    Выдано","Подпись   Н. Рид","Лот       018-17"};

    private void compare(Game g,Pixel p) {
        prepare(COMPARE,0,0);
        int x=g.split()?226:326,w=g.split()?185:278;
        p.fit("Отметьте три изменённые строки справа. Повторный клик снимает выбор.",30,68,g.right()-30,WHITE,false);
        p.fit("СКАН ДЖО   /   ПЕРВАЯ ВЕРСИЯ",39,93,w-16,GOLD,false);
        p.fit("ХРАНИЛИЩЕ   /   НОВАЯ ВЕРСИЯ",x+8,93,w-16,GOLD,false);
        for(int i=0;i<ORIGINAL.length;i++) {
            int y=109+i*20,id=i;
            p.rect(30,y,w,18,0xd4c4a4);
            p.fit(ORIGINAL[i],38,y+5,w-16,INK,false);
            g.row(p,x,y,w,18,COPY[i],selected.contains(i),()->{
                error="";
                if(selected.contains(id)) selected.remove(Integer.valueOf(id));
                else if(selected.size()<3) selected.add(id);
                else error="Уберите лишнюю строку повторным нажатием.";
            });
        }
        g.button(p,30,282,147,"СВЕРИТЬ   "+selected.size()+" / 3",GOLD,()->{
            for(int i=0;i<COPY.length;i++) {
                if(selected.contains(i)==COPY[i].equals(ORIGINAL[i])) {
                    error="Сверьте цифры пломбы, статус и фамилию.";
                    return;
                }
            }
            g.next();
        });
        p.fit(error,193,290,g.right()-193,PINK,false);
    }

    private void signature(Game g,Pixel p) {
        prepare(SIGNATURE,0,4);
        p.text("Рид ушёл в феврале. С какого бланка могли взять его подпись?",31,68,GOLD);
        p.fit("Сравните кляксу, росчерк и наклон последнего штриха. Найдите копию.",31,83,g.right()-31,MUTED,false);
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
                else error="Есть отличие. Сверьте точки и линии в обеих подписях.";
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
