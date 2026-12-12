package packet;

import java.util.ArrayDeque;
import java.util.Set;
import static java.awt.event.KeyEvent.*;
import static packet.Pixel.*;

/** Три независимых буфера с курсором, выделением и отменой правок. */
class CodeEditor {
    private static final String[] NAMES={"main.py","Main.java","app.js"};
    private static final Set<String> WORDS=Set.of("def","return","import","from","if","else","elif",
        "for","in","while","class","public","private","static","void","int","new","const","let",
        "var","function","true","false","True","False","None","null","try","except","catch","break","this");
    private static final int COLS=61,ROWS=12,LEFT=148,TOP=108;
    private record State(String text,int pos) {}
    private static class Buffer {
        String text;
        int pos,anchor,top,left;
        final ArrayDeque<State> undo=new ArrayDeque<>();
        Buffer(String text) {this.text=text;pos=anchor=text.length();}
    }
    private final Buffer[] docs={
        new Buffer("def hello(name):\n    print(\"Hello, \" + name)\n\nhello(\"Night OS\")\n"),
        new Buffer("public class Main {\n    public static void main(String[] args) {\n        System.out.println(\"Hello, Night OS!\");\n    }\n}\n"),
        new Buffer("const city = \"Night OS\";\nconsole.log(city);\n")
    };
    private Buffer b=docs[0];
    private String clipboard="";
    private boolean full;
    String text() {return b.text;}

    private void replace(String insert) {
        int from=Math.min(b.pos,b.anchor),end=Math.max(b.pos,b.anchor);
        full=b.text.length()-end+from+insert.length()>16000;
        if(full || from==end && insert.isEmpty()) return;
        if(b.undo.size()==80) b.undo.removeFirst();
        b.undo.addLast(new State(b.text,b.pos));
        b.text=b.text.substring(0,from)+insert+b.text.substring(end);
        b.pos=b.anchor=from+insert.length();
    }

    void type(char c) {
        if(c>=32 && c<=126 || c>='А' && c<='я' || c=='Ё' || c=='ё') replace(String.valueOf(c));
    }

    private int start(int pos) {return b.text.lastIndexOf('\n',pos-1)+1;}
    private int end(int pos) {
        int end=b.text.indexOf('\n',pos);
        return end<0?b.text.length():end;
    }

    void key(int key,boolean shift,boolean shortcut) {
        if(shortcut) {
            switch(key) {
                case VK_A -> {b.anchor=0;b.pos=b.text.length();}
                case VK_C,VK_X -> {
                    if(b.pos!=b.anchor) {
                        clipboard=b.text.substring(Math.min(b.anchor,b.pos),Math.max(b.anchor,b.pos));
                        if(key==VK_X) replace("");
                    }
                }
                case VK_V -> {if(!clipboard.isEmpty()) replace(clipboard);}
                case VK_Z -> {
                    if(!b.undo.isEmpty()) {
                        State old=b.undo.removeLast();
                        b.text=old.text; b.pos=b.anchor=old.pos; full=false;
                    }
                }
            }
            return;
        }
        int first=start(b.pos),last=end(b.pos),column=b.pos-first;
        switch(key) {
            case VK_TAB -> replace("    ");
            case VK_ENTER -> {
                String line=b.text.substring(first,b.pos);
                String indent=" ".repeat(line.length()-line.stripLeading().length());
                if(line.stripTrailing().endsWith(":") || line.stripTrailing().endsWith("{")) indent+="    ";
                replace("\n"+indent);
            }
            case VK_BACK_SPACE,VK_DELETE -> {
                if(b.pos==b.anchor) b.anchor=Math.clamp(b.pos+(key==VK_DELETE?1:-1),0,b.text.length());
                replace("");
                b.anchor=b.pos;
            }
            case VK_HOME,VK_END,VK_UP,VK_DOWN,VK_LEFT,VK_RIGHT -> {
                switch(key) {
                    case VK_HOME -> b.pos=first;
                    case VK_END -> b.pos=last;
                    case VK_LEFT -> b.pos=shift?Math.max(0,b.pos-1):
                        b.pos==b.anchor?Math.max(0,b.pos-1):Math.min(b.pos,b.anchor);
                    case VK_RIGHT -> b.pos=shift?Math.min(b.text.length(),b.pos+1):
                        b.pos==b.anchor?Math.min(b.text.length(),b.pos+1):Math.max(b.pos,b.anchor);
                    case VK_UP -> b.pos=first==0?0:Math.min(first-1,start(first-1)+column);
                    case VK_DOWN -> b.pos=last==b.text.length()?last:Math.min(end(last+1),last+1+column);
                }
                if(!shift) b.anchor=b.pos;
            }
        }
    }

    void click(int x,int y) {
        if(x<118 || x>=522 || y<TOP-2 || y>=TOP+ROWS*13) return;
        int row=b.top+(y-TOP+2)/13,offset=0;
        for(int i=0;i<row;i++) {
            int nl=b.text.indexOf('\n',offset);
            if(nl<0) {offset=b.text.length();break;}
            offset=nl+1;
        }
        b.pos=b.anchor=Math.min(end(offset),offset+b.left+Math.max(0,(x-LEFT+3)/6));
    }

    private void syntax(Pixel p,String s,int y) {
        for(int i=0;i<s.length() && i<b.left+COLS;) {
            int begin=i,color=WHITE;
            char c=s.charAt(i++);
            if((b==docs[0] && c=='#') || (b!=docs[0] && c=='/' && i<s.length() && s.charAt(i)=='/')) {
                color=MUTED; i=s.length();
            } else if(c=='\'' || c=='"' || c==96) {
                color=GOLD;
                while(i<s.length()) {
                    char next=s.charAt(i++);
                    if(next==c) break;
                    if(next=='\\' && i<s.length()) i++;
                }
            } else if(Character.isJavaIdentifierStart(c)) {
                while(i<s.length() && Character.isJavaIdentifierPart(s.charAt(i))) i++;
                if(WORDS.contains(s.substring(begin,i))) color=PINK;
                else if(i<s.length() && s.charAt(i)=='(') color=MINT;
            } else if(Character.isDigit(c)) color=BLUE;
            int a=Math.max(begin,b.left),z=Math.min(i,b.left+COLS);
            if(a<z) p.text(s.substring(a,z),LEFT+6*(a-b.left),y,color);
        }
    }

    void draw(Pixel p,Game game) {
        for(int i=0;i<3;i++) {
            int k=i,x=119+i*105;
            boolean selected=docs[i]==b;
            p.rect(x,74,101,21,selected?EDGE:SOFT);
            p.text(NAMES[i],x+12,81,selected?WHITE:MUTED);
            if(selected) p.rect(x,94,101,2,MINT);
            game.clickArea(x,74,101,22,()->{b=docs[k]; full=false;});
        }
        p.text("ОТМЕНИТЬ",455,81,b.undo.isEmpty()?MUTED:MINT);
        game.clickArea(444,74,77,22,()->key(VK_Z,false,true));
        int row=0,col=b.pos-start(b.pos);
        for(int i=0;i<b.pos;i++) if(b.text.charAt(i)=='\n') row++;
        b.top=Math.clamp(b.top,row-ROWS+1,row);
        b.left=Math.clamp(b.left,col-COLS+1,col);
        p.rect(117,100,406,168,INK);
        int offset=0;
        for(int i=0;i<b.top+ROWS;i++) {
            int next=end(offset);
            if(i>=b.top) {
                int y=TOP+13*(i-b.top);
                if(i==row) p.rect(118,y-3,404,13,SOFT);
                p.text(""+(i+1),121,y,i==row?MINT:MUTED);
                int a=Math.max(offset+b.left,Math.min(b.pos,b.anchor));
                int z=Math.min(Math.min(next+1,offset+b.left+COLS),Math.max(b.pos,b.anchor));
                if(a<z) p.rect(LEFT+(a-offset-b.left)*6,y-2,(z-a)*6,11,0x405684);
                syntax(p,b.text.substring(offset,next),y);
                if(i==row && game.time%1<.66) p.rect(LEFT+(col-b.left)*6-1,y-2,1,11,MINT);
            }
            if(next==b.text.length()) break;
            offset=next+1;
        }
        p.text(full?"ЛИМИТ 16000 СИМВОЛОВ":"СТР "+(row+1)+"  /  СТОЛБЕЦ "+(col+1),120,276,full?PINK:MINT);
        p.text("В ПАМЯТИ СЕАНСА",429,276,MUTED);
        p.text("TAB  ОТСТУП     SHIFT + СТРЕЛКИ  ВЫДЕЛИТЬ     CTRL/CMD + Z  ОТМЕНА",120,297,MUTED);
    }
}
