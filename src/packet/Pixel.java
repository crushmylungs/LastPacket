package packet;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

/** Координаты всех сцен заданы в пикселях виртуального экрана. */
class Pixel {
    static final int W = 640, H = 360;
    static final int INK = 0x09131f, PANEL = 0x112237, SOFT = 0x1b344c,
            EDGE = 0x39536a, WHITE = 0xf6edd9, MUTED = 0xabc0cd,
            MINT = 0x7dd5be, PINK = 0xf77760, GOLD = 0xf4ba62, BLUE = 0x72bcff;
    // Один игровой пиксель занимает 2 на 2 точки. Буквы рисуем в полном разрешении.
    static final int WIDTH=W*2, HEIGHT=H*2;
    final BufferedImage image=new BufferedImage(WIDTH,HEIGHT,BufferedImage.TYPE_INT_ARGB);
    final Graphics2D g=image.createGraphics();
    private static final Font BODY=new Font(Font.SANS_SERIF,Font.PLAIN,11);
    private static final Font MONO=new Font(Font.MONOSPACED,Font.PLAIN,10);

    Pixel() {
        g.scale(2,2);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,RenderingHints.VALUE_FRACTIONALMETRICS_ON);
    }

    void rect(int x,int y,int w,int h,int color) {
        g.setColor(new Color(color));
        g.fillRect(x,y,w,h);
    }
    void tint(int x,int y,int w,int h,int color,int alpha) {
        g.setColor(new Color((color & 0xffffff) | (Math.clamp(alpha,0,255) << 24),true));
        g.fillRect(x,y,w,h);
    }
    void box(int x,int y,int w,int h,int fill,int border) {
        rect(x,y,w,h,border);
        rect(x+1,y+1,w-2,h-2,fill);
    }
    void line(int x,int y,int u,int v,int color) {
        g.setColor(new Color(color));
        g.drawLine(x,y,u,v);
    }
    void oval(int x,int y,int w,int h,int color) {
        g.setColor(new Color(color));
        g.fillOval(x,y,w,h);
    }
    void gradient(int x,int y,int w,int h,int a,int b) {
        g.setPaint(new GradientPaint(x,y,new Color(a),x,y+h,new Color(b)));
        g.fillRect(x,y,w,h);
    }
    private Font font(int scale) {
        return scale==1?BODY:BODY.deriveFont(Font.BOLD,scale*9f);
    }

    private float width(String s,Font font) {
        return (float)font.getStringBounds(s,g.getFontRenderContext()).getWidth();
    }

    void text(String s,int x,int y,int color) {text(s,x,y,color,1);}

    void text(String s,int x,int y,int color,int scale) {
        drawText(s,x,y,color,font(scale));
    }

    private void drawText(String s,float x,int y,int color,Font font) {
        g.setColor(new Color(color));
        g.setFont(font);
        g.drawString(s,x,y+font.getSize2D()*.72f);
    }

    void center(String s,int x,int y,int color,int scale) {
        Font f=font(scale);
        drawText(s,x-width(s,f)/2,y,color,f);
    }

    // Заголовки и кнопки ограничены шириной своего поля.
    void fit(String s,int x,int y,int max,int color,boolean centered) {
        Font f=BODY;
        float w=width(s,f);
        if(w>max) f=f.deriveFont(f.getSize2D()*max/w);
        drawText(s,centered?x+(max-width(s,f))/2:x,y,color,f);
    }

    void mono(String s,int x,int y,int color) {
        drawText(s,x,y,color,MONO);
    }

    ArrayList<String> lines(String text,int maxWidth) {
        ArrayList<String> result=new ArrayList<>();
        for(String paragraph:text.split("\n")) {
            String line="";
            for(String word:paragraph.split(" ")) {
                String candidate=line.isEmpty()?word:line+" "+word;
                if(width(candidate,BODY)>maxWidth && !line.isEmpty()) {
                    result.add(line);
                    line=word;
                } else line=candidate;
            }
            result.add(line);
        }
        return result;
    }

    void wrap(String text,int x,int y,int columns,int spacing,int color) {
        for(String line:lines(text,columns*6)) {
            text(line,x,y,color);
            y+=spacing;
        }
    }

    void draw(BufferedImage img,int x,int y) {g.drawImage(img,x,y,W,H,null);}
}
