package packet;

import java.awt.image.DataBufferInt;
import java.nio.IntBuffer;
import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.opengl.GL;
import static java.awt.event.KeyEvent.*;
import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL12.*;
import static packet.Pixel.*;

public class Main {
    private Game game;
    private Pixel screen;
    private int[] pixels;
    private final IntBuffer buffer = BufferUtils.createIntBuffer(WIDTH*HEIGHT);
    private int width, height;

    public static void main(String[] args) {
        System.setProperty("java.awt.headless","true");
        new Main().run();
    }

    private void run() {
        // Если оконная система не отвечает, сценарий запуска выберет Swing.
        Thread timeout=Thread.ofPlatform().daemon().start(()->{
            try {
                Thread.sleep(10000);
                System.err.println("GLFW не открыл окно за 10 секунд.");
                Runtime.getRuntime().halt(77);
            } catch (InterruptedException ready) {
                // Окно создано.
            }
        });
        GLFWErrorCallback errors = GLFWErrorCallback.createPrint(System.err).set();
        if (!glfwInit()) throw new IllegalStateException("Ошибка GLFW");
        var mode = glfwGetVideoMode(glfwGetPrimaryMonitor());
        int w = Math.min(1280,Math.min(mode.width()-50,(mode.height()-90)*16/9));
        long window = glfwCreateWindow(w,w*9/16,"Неизвестный отправитель",0,0);
        if (window==0) throw new IllegalStateException("Не удалось создать окно OpenGL");
        try {
            glfwMakeContextCurrent(window);
            GL.createCapabilities();
            game=new Game();
            screen=new Pixel();
            pixels=((DataBufferInt)screen.image.getRaster().getDataBuffer()).getData();
            glfwSwapInterval(1);
            glfwSetWindowSizeLimits(window,640,360,GLFW_DONT_CARE,GLFW_DONT_CARE);
            glfwSetWindowAspectRatio(window,16,9);
            int[] x = new int[1], y = new int[1];
            glfwGetWindowSize(window,x,y);
            width=x[0];
            height=y[0];
            double[] cursorX=new double[1],cursorY=new double[1];
            glfwSetWindowSizeCallback(window,(win,a,b)-> {width=a; height=b;});
            glfwGetCursorPos(window,cursorX,cursorY);
            moveCursor(cursorX[0],cursorY[0]);
            glfwSetCursorPosCallback(window,(win,a,b)->moveCursor(a,b));
            glfwSetMouseButtonCallback(window,(win,key,action,mods)-> {
                if(key==GLFW_MOUSE_BUTTON_LEFT) {
                    glfwGetCursorPos(win,cursorX,cursorY);
                    moveCursor(cursorX[0],cursorY[0]);
                    game.mouse(action==GLFW_PRESS);
                }
            });
            glfwSetCharCallback(window,(win,ch)->game.typed(ch));
            glfwSetKeyCallback(window,(win,key,code,action,mods)-> {
                if(action==GLFW_REPEAT) return;
                int mapped=switch(key) {
                    case GLFW_KEY_ENTER, GLFW_KEY_KP_ENTER -> VK_ENTER;
                    case GLFW_KEY_ESCAPE -> VK_ESCAPE;
                    case GLFW_KEY_UP -> VK_UP;
                    case GLFW_KEY_DOWN -> VK_DOWN;
                    case GLFW_KEY_LEFT -> VK_LEFT;
                    case GLFW_KEY_RIGHT -> VK_RIGHT;
                    case GLFW_KEY_TAB -> VK_TAB;
                    case GLFW_KEY_HOME -> VK_HOME;
                    case GLFW_KEY_END -> VK_END;
                    case GLFW_KEY_BACKSPACE -> VK_BACK_SPACE;
                    case GLFW_KEY_DELETE -> VK_DELETE;
                    case GLFW_KEY_H, GLFW_KEY_W, GLFW_KEY_A, GLFW_KEY_S, GLFW_KEY_D, GLFW_KEY_SPACE,
                         GLFW_KEY_E, GLFW_KEY_C, GLFW_KEY_V, GLFW_KEY_X, GLFW_KEY_Z -> key;
                    default -> VK_UNDEFINED;
                };
                if(action==GLFW_RELEASE) game.release(mapped);
                else game.key(mapped,(mods & GLFW_MOD_SHIFT)!=0,(mods & (GLFW_MOD_CONTROL|GLFW_MOD_SUPER))!=0);
            });
            glfwSetWindowFocusCallback(window,(win,focused)->game.setFocused(focused));
            int texture=glGenTextures();
            glEnable(GL_TEXTURE_2D);
            glBindTexture(GL_TEXTURE_2D,texture);
            glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MAG_FILTER,GL_NEAREST);
            glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MIN_FILTER,GL_LINEAR);
            glTexImage2D(GL_TEXTURE_2D,0,GL_RGBA,WIDTH,HEIGHT,0,GL_BGRA,GL_UNSIGNED_BYTE,0L);
            double last=glfwGetTime();
            boolean firstFrame=true;
            while(!glfwWindowShouldClose(window) && !game.quit) {
                glfwPollEvents();
                double now=glfwGetTime();
                game.update(Math.min(now-last,0.1));
                last=now;
                game.render(screen);
                glfwGetFramebufferSize(window,x,y);
                glViewport(0,0,x[0],y[0]);
                present();
                glfwSwapBuffers(window);
                if(firstFrame) {
                    timeout.interrupt();
                    System.out.println("LWJGL / OpenGL "+glGetString(GL_VERSION)+" / audio: "+game.sound.available);
                    firstFrame=false;
                }
            }
            glDeleteTextures(texture);
        } finally {
            org.lwjgl.glfw.Callbacks.glfwFreeCallbacks(window);
            glfwDestroyWindow(window);
            glfwTerminate();
            if(game!=null) game.sound.close();
            errors.free();
        }
    }

    private void moveCursor(double x,double y) {
        game.move((int)(x*W/Math.max(1,width)),(int)(y*H/Math.max(1,height)));
    }

    // Один кадр Java2D передаётся в текстуру, OpenGL масштабирует его без размытия.
    private void present() {
        buffer.clear().put(pixels).flip();
        glTexSubImage2D(GL_TEXTURE_2D,0,0,0,WIDTH,HEIGHT,GL_BGRA,GL_UNSIGNED_BYTE,buffer);
        glBegin(GL_QUADS);
        glTexCoord2f(0,0); glVertex2f(-1,1);
        glTexCoord2f(1,0); glVertex2f(1,1);
        glTexCoord2f(1,1); glVertex2f(1,-1);
        glTexCoord2f(0,1); glVertex2f(-1,-1);
        glEnd();
    }
}
