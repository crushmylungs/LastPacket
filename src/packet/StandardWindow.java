package packet;

import java.awt.*;
import java.awt.event.*;
import java.util.HashSet;
import javax.swing.*;
import static packet.Pixel.*;

/** Запасной вывод того же кадра, когда GLFW не удалось открыть окно. */
public class StandardWindow extends JPanel {
    private final Game game;
    private final Pixel screen=new Pixel();
    private final HashSet<Integer> heldKeys=new HashSet<>();
    private long previous=System.nanoTime();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(()->{
            JFrame frame=new JFrame("Неизвестный отправитель");
            StandardWindow panel=new StandardWindow(new Game());
            Dimension size=Toolkit.getDefaultToolkit().getScreenSize();
            double scale=Math.max(1,Math.min(2,Math.min((size.width-50.0)/W,(size.height-95.0)/H)));
            panel.setPreferredSize(new Dimension((int)(W*scale),(int)(H*scale)));
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(panel);
            frame.setMinimumSize(new Dimension(W,H));
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            panel.requestFocusInWindow();
            new Timer(16,event->panel.tick()).start();
        });
    }

    StandardWindow(Game game) {
        this.game=game;
        setBackground(Color.BLACK);
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        addFocusListener(new FocusAdapter() {
            public void focusLost(FocusEvent e) {
                heldKeys.clear();
                game.setFocused(false);
            }
            public void focusGained(FocusEvent e) {
                previous=System.nanoTime();
                game.setFocused(true);
            }
        });
        addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent event) {
                heldKeys.remove(event.getKeyCode());
                game.release(event.getKeyCode());
            }
            public void keyTyped(KeyEvent event) {
                if(!event.isControlDown() && !event.isMetaDown()) game.typed(event.getKeyChar());
            }
            public void keyPressed(KeyEvent event) {
                if(!heldKeys.add(event.getKeyCode())) return;
                game.key(event.getKeyCode(),event.isShiftDown(),event.isControlDown() || event.isMetaDown());
            }
        });
        MouseAdapter mouse=new MouseAdapter() {
            public void mouseMoved(MouseEvent e) {
                int w=(int)(W*scale()),h=(int)(H*scale());
                game.move((e.getX()-(getWidth()-w)/2)*W/Math.max(1,w),
                          (e.getY()-(getHeight()-h)/2)*H/Math.max(1,h));
            }
            public void mouseDragged(MouseEvent e) {mouseMoved(e);}
            public void mousePressed(MouseEvent e) {
                mouseMoved(e);
                if(SwingUtilities.isLeftMouseButton(e)) game.mouse(true);
            }
            public void mouseReleased(MouseEvent e) {
                mouseMoved(e);
                if(SwingUtilities.isLeftMouseButton(e)) game.mouse(false);
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    private void tick() {
        long now=System.nanoTime();
        game.update(Math.min(0.1,(now-previous)/1e9));
        previous=now;
        if(game.quit) System.exit(0);
        repaint();
    }

    private double scale() {return Math.min(getWidth()/(double)W,getHeight()/(double)H);}

    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        game.render(screen);
        int width=(int)(W*scale()),height=(int)(H*scale());
        ((Graphics2D)graphics).setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                width<Pixel.WIDTH?RenderingHints.VALUE_INTERPOLATION_BILINEAR:
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        graphics.drawImage(screen.image,(getWidth()-width)/2,(getHeight()-height)/2,width,height,null);
    }
}
