package packet;

import javax.sound.sampled.*;

/** Короткие сигналы и спокойная тема из затухающих нот. Внешних записей нет. */
class Sound {
    private static final int RATE=22050;
    private Clip theme,button,letter,clue;
    boolean music=true,effects=true;
    boolean available;

    void start() {
        try {
            theme=clip(melody());
            button=clip(signal(320,480,0.036));
            letter=clip(signal(660,880,0.42));
            clue=clip(signal(523,784,0.62));
            available=true;
            background(true);
        } catch(Exception ex) {
            close();
            System.err.println("Звук недоступен: "+ex.getMessage());
        }
    }

    private Clip clip(byte[] data) throws LineUnavailableException {
        Clip c=AudioSystem.getClip();
        c.open(new AudioFormat(RATE,16,1,true,false),data,0,data.length);
        return c;
    }

    private void note(byte[] data,double start,double duration,double hz,int volume) {
        int begin=(int)(start*RATE);
        for(int i=0;i<duration*RATE;i++) {
            double t=i/(double)RATE;
            double wave=Math.sin(2*Math.PI*hz*t);
            double fade=Math.min(1,t*150)*Math.pow(1-t/duration,3);
            int k=(begin+i)*2%data.length;
            int value=(data[k]&255)+(data[k+1]<<8)+(int)(volume*fade*wave);
            data[k]=(byte)value;
            data[k+1]=(byte)(value>>8);
        }
    }

    private byte[] signal(int low,int high,double seconds) {
        byte[] data=new byte[(int)(RATE*seconds)*2];
        note(data,0,seconds*.74,low,4100);
        note(data,seconds*.32,seconds*.67,high,3500);
        return data;
    }

    private byte[] melody() {
        byte[] data=new byte[32*RATE*2];
        int[][] chords={{110,165,196,262},{87,131,165,220},{98,147,175,247},{82,123,156,196},
                        {110,165,196,262},{73,110,147,175},{87,131,165,220},{82,123,156,208}};
        for(int i=0;i<chords.length;i++) {
            int[] c=chords[i];
            note(data,i*4,5,c[0],1100);
            for(int j=1;j<=3;j++) note(data,i*4+j*.16,4.4,c[j],560);
            note(data,i*4+1.6,2.5,c[3]*2,590);
            if(i%2==0) note(data,i*4+2.6,2.8,c[2]*2,510);
        }
        return data;
    }

    void background(boolean focused) {
        if(!available) return;
        if(music && focused) theme.loop(Clip.LOOP_CONTINUOUSLY);
        else theme.stop();
    }

    private void play(Clip clip) {
        if(!effects || !available) return;
        clip.stop();
        clip.setFramePosition(0);
        clip.start();
    }

    void close() {
        for(Clip c:new Clip[]{theme,button,letter,clue}) if(c!=null) c.close();
        available=false;
    }

    void click() {play(button);}
    void mail() {play(letter);}
    void success() {play(clue);}
}
