package packet;

import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.SwingUtilities;
import static java.awt.event.KeyEvent.*;
import static java.awt.event.MouseEvent.*;

public class WindowTest {
    private final Game game=new Game();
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
        click(170,506);
        if(game.scene!=Game.Scene.ROOM) throw new AssertionError("Вертикальные поля");
        click(860,380);
        for(int i=0;i<136;i++) game.update(1.0/60);
        if(game.scene!=Game.Scene.INTRO) throw new AssertionError("Мышь в комнате");
        key(VK_ENTER,true);
        key(VK_ENTER,false);
        panel.setSize(1400,720);
        click(1240,110);
        for(KeyListener listener:panel.getKeyListeners())
            listener.keyTyped(new KeyEvent(panel,KEY_TYPED,0,0,VK_UNDEFINED,'Q'));
        if(!game.editor.text().endsWith("Q")) throw new AssertionError("Ввод символов");
        click(152,104);
        if(game.app!=Game.App.CHAT) throw new AssertionError("Горизонтальные поля");
        click(410,558);
        click(648,238);
        key(VK_SPACE,true);
        key(VK_SPACE,true);
        if(!game.snake.running) throw new AssertionError("Автоповтор клавиши");
        key(VK_SPACE,false);
        key(VK_SPACE,true);
        if(game.snake.running) throw new AssertionError("Пауза");
        draw();
        System.out.println("OK Swing: scaling, mouse, keyboard, pause");
    }

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(()->new WindowTest().test());
    }
}
