package packet;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

/** Координаты всех сцен заданы в пикселях виртуального экрана. */
class Pixel {
    static final int W = 640, H = 360;
    static final int INK = 0x0b1021, PANEL = 0x151d36, SOFT = 0x202c49,
            EDGE = 0x394d70, WHITE = 0xe9f3ff, MUTED = 0x9caecc,
            MINT = 0x64f3ce, PINK = 0xff758e, GOLD = 0xffc478, BLUE = 0x72bcff;
    final BufferedImage image = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
    final Graphics2D g = image.createGraphics();
    private static final Map<Character, int[]> letters = new HashMap<>();

    // Каждая цифра кодирует одну строку символа шириной 5 пикселей.
    static {
        font("ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "EHHVHHH UHHUHHU EHGGGHE UHHHHHU VGGUGGV VGGUGGG EHGNHHE HHHVHHH E44444E 72222IC HIKOKIH GGGGGGV HRLLHHH HPPLJHH EHHHHHE UHHUGGG EHHHLID UHHUKIH FGGE11U V444444 HHHHHHE HHHHHA4 HHHLLLA HHA4AHH HHA4444 V1248GV");
        font("АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ",
            "EHHVHHH VGGUHHU UHHUHHU VGGGGGG 79999VH VGGUGGV A0VGUGV LLA4ALL U11611U HHJLPHH A4HJLPH HIKOKIH 799999H HRLLHHH HHHVHHH EHHHHHE VHHHHHH UHHUGGG EHGGGHE V444444 HHA421U 4ELLLE4 HHA4AHH IIIIIV1 HHHF111 LLLLLLV LLLLLV1 O88E99E HHHTLLT GGGUHHU EH171HE ILLTLLI FHHF59H");
        font("0123456789", "EHJLPHE 4C4444E EH1248V U1161HU 26AIV22 VGGU1HU EGGUHHE V124888 EHHEHHE EHHF11E");
        font(".,:;!?-+/\\()[]<>_=\"%#|*@", "0000066 0000064 0660660 0660664 4444404 EH12404 000V000 004V400 11248GG GG84211 2488842 8422248 E88888E E22222E 1248421 G84248G 000000V 00V0V00 AA00000 HI2489H AAVAVAA 4444444 0AEVEA0 EHLNNGE");
        font("abcdefghijklmnopqrstuvwxyz",
            "00E1FHF GGUHHHU 00EGGGE 11FHHHF 00EHVGE 6898S88 0FHHF1E GGUHHHH 40C444E 20222IC GGIKOKI C44444E 00QLLLL 00UHHHH 00EHHHE 0UHHUGG 0FHHF11 00MOHGG 00FGE1U 88S8886 00HHHHF 00HHHA4 00HHLLA 00HA4AH 0HHHF1E 00V248V");
        font("абвгдеёжзийклмнопрстуфхцчшщъыьэюя",
            "00E1FHF 16GUHHE 00UHUHU 00VGGGG 00EAAVH 00EHVGE A0EHVGE 00LE4EL 00U161U 00HJLPH A4HJLPH 00IKOKI 007999H 00HRLLH 00HHVHH 00EHHHE 00VHHHH 0UHHUGG 00EGGGE 00V4444 0HHHF1E 44ELLE4 00HA4AH 0IIIIV1 00HHF11 00LLLLV 0LLLLV1 00O8E9E 00HTLLT 00GUHHU 00EH71E 00ILTLI 00FHF9H");
        font("{}'&$^~"+(char)96, "3448443 O44244O 4420000 CL8KJID 4FLE5U4 4AH0000 0009M00 8420000");
    }

    private static void font(String symbols, String encoded) {
        String[] glyphs = encoded.split(" ");
        for (int i = 0; i < symbols.length(); i++) {
            letters.put(symbols.charAt(i), glyphs[i].chars().map(c -> Character.digit(c,32)).toArray());
        }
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
    void text(String s,int x,int y,int color) { text(s,x,y,color,1); }
    void text(String s,int x,int y,int color,int scale) {
        g.setColor(new Color(color));
        for (int i=0;i<s.length();i++,x+=6*scale) {
            int[] rows = letters.get(s.charAt(i));
            if (rows == null) rows=letters.get(Character.toUpperCase(s.charAt(i)));
            if (rows == null) continue;
            for (int row=0;row<rows.length;row++) {
                for (int col=0;col<5;col++) {
                    if ((rows[row] & (16 >> col)) != 0)
                        g.fillRect(x+col*scale,y+row*scale,scale,scale);
                }
            }
        }
    }
    void center(String s,int x,int y,int color,int scale) {
        text(s,x-(s.length()*6-1)*scale/2,y,color,scale);
    }
    void draw(BufferedImage img,int x,int y) { g.drawImage(img,x,y,null); }
}
