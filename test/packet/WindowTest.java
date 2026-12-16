package packet;

import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.SwingUtilities;
import static java.awt.event.KeyEvent.*;
import static java.awt.event.MouseEvent.*;

public class WindowTest {
    private final Game game=new Game(null);
    private final StandardWindow panel=new StandardWindow(game);
    private final BufferedImage frame=new BufferedImage(1400,800,BufferedImage.TYPE_INT_RGB);

    private void draw() {
        var g=frame.createGraphics();
        try { panel.paint(g); } finally { g.dispose(); }
    }

    private void click(int x,int y) {
        draw();
        for(int id:new int[]{MOUSE_PRESSED,MOUSE_RELEASED})
            panel.dispatchEvent(new MouseEvent(panel,id,0,0,x,y,1,false,BUTTON1));
    }

    private void key(int code,boolean press) {
        KeyEvent event=new KeyEvent(panel,press?KEY_PRESSED:KEY_RELEASED,0,0,code,CHAR_UNDEFINED);
        for(KeyListener listener:panel.getKeyListeners()) {
            if(press) listener.keyPressed(event);
            else listener.keyReleased(event);
        }
    }

    private void test() {
        panel.setSize(1280,800);
        click(170,530);
        if(game.scene!=Game.Scene.ROOM) throw new AssertionError("Вертикальные поля");
        click(860,380);
        for(int i=0;i<136;i++) game.update(1.0/60);
        if(game.scene!=Game.Scene.IN) throw new AssertionError("Мышь в комнате");
        key(VK_ENTER,true);
        key(VK_ENTER,false);
        panel.setSize(1400,720);
        click(1240,110);
        if(game.app!=Game.App.BOOK) throw new AssertionError("Открытие блокнота");
        click(202,22);
        if(game.app!=Game.App.MAIL) throw new AssertionError("Горизонтальные поля");
        click(240,584);
        if(game.story.step!=Story.Step.CHAT) throw new AssertionError("Принятие заказа");
        if(game.help!=0) throw new AssertionError("Карточка помощи");
        click(1020,585);
        if(game.help!=-1) throw new AssertionError("Закрытие помощи");
        key(VK_ESCAPE,true);
        key(VK_ESCAPE,true);
        if(game.scene!=Game.Scene.DESKTOP || game.app!=Game.App.NONE)
            throw new AssertionError("Автоповтор клавиши");
        key(VK_ESCAPE,false);
        click(1240,260);
        if(game.app!=Game.App.PAINT) throw new AssertionError("Холст");
        click(340,200);
        draw();
        if((frame.getRGB(340,200)&0xffffff)!=Pixel.MINT) throw new AssertionError("Рисование");
        System.out.println("OK Swing: scaling, mouse, keyboard, notebook, paint");
    }

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(()->new WindowTest().test());
    }
}
