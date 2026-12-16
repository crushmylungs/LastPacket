package packet;

import java.nio.file.*;
import java.util.Properties;
import java.io.IOException;
import static packet.Story.Step.*;

/** Один файл для двух вариантов запуска. Временный файл защищает старую запись при сбое. */
class Save {
    final Path path;
    boolean failed;

    Save(Path path) {this.path=path;}

    Story load(Sound sound) {
        Story s=new Story();
        if(path==null || !Files.exists(path)) return s;
        Properties data=new Properties();
        try(var in=Files.newInputStream(path)) {
            data.load(in);
            s.step=Story.Step.valueOf(data.getProperty("step","ORDER"));
            s.easy=Boolean.parseBoolean(data.getProperty("easy","true"));
            s.found=Integer.parseInt(data.getProperty("found","0"));
            s.reply=Integer.parseInt(data.getProperty("reply","-1"));
            if(s.found<0 || s.found>3 || s.step==SEARCH && s.found==3 ||
                s.step==END && (s.reply<0 || s.reply>1)) throw new IllegalArgumentException();
            for(int i=0;i<s.linked.length;i++) {
                Story.Step stage=Board.LINKS[i].step();
                s.linked[i]=stage.ordinal()<s.step.ordinal() ||
                    stage==s.step && Boolean.parseBoolean(data.getProperty("link"+i));
            }
            sound.music=Boolean.parseBoolean(data.getProperty("music","true"));
            sound.effects=Boolean.parseBoolean(data.getProperty("effects","true"));
            return s;
        } catch(IOException | IllegalArgumentException ex) {
            failed=true;
            return new Story();
        }
    }

    void write(Story s,Sound sound) {
        if(path==null) return;
        Properties data=new Properties();
        data.setProperty("step",s.step.name());
        data.setProperty("easy",""+s.easy);
        data.setProperty("found",""+s.found);
        data.setProperty("reply",""+s.reply);
        data.setProperty("music",""+sound.music);
        data.setProperty("effects",""+sound.effects);
        for(int i=0;i<s.linked.length;i++) data.setProperty("link"+i,""+s.linked[i]);
        Path temp=path.resolveSibling(path.getFileName()+".tmp");
        try {
            try(var out=Files.newOutputStream(temp)) {data.store(out,"Unknown Sender / Act I");}
            Files.move(temp,path,StandardCopyOption.REPLACE_EXISTING);
            failed=false;
        } catch(IOException ex) {
            failed=true;
        }
    }
}
