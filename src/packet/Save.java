package packet;

import java.nio.file.*;
import java.util.Properties;
import java.io.IOException;
import static packet.Story.Step.*;

/** Один файл для двух вариантов запуска. Временный файл защищает старую запись при сбое. */
class Save {
    final Path path;
    boolean failed;
    private boolean legacy;

    Save(Path path) {this.path=path;}

    Story load(Sound sound) {
        Story s=new Story();
        if(path==null || !Files.exists(path)) return s;
        Properties data=new Properties();
        try(var in=Files.newInputStream(path)) {
            data.load(in);
            legacy=data.containsKey("found");
            // Перенос старых сохранений на соответствующие задания нового акта.
            String name=data.getProperty("step","ORDER");
            s.step=switch(name) {
                case "NOTE" -> CHAT;
                case "STUB" -> PHOTO;
                case "INBOX","RECEIPT" -> INVITE;
                case "SESSION","SEND","SERVER" -> ROUTE;
                case "TIMELINE","SEARCH" -> ALBUM;
                default -> Story.Step.valueOf(name);
            };
            s.easy=Boolean.parseBoolean(data.getProperty("easy","true"));
            int oldRoute=name.equals("SEND") || name.equals("SERVER")?1:0;
            s.route=Integer.parseInt(data.getProperty("route",""+oldRoute));
            if(s.route<0 || s.route>4) throw new IllegalArgumentException();
            s.question=Integer.parseInt(data.getProperty("question","-1"));
            s.followUp=Integer.parseInt(data.getProperty("followUp","-1"));
            s.reply=Integer.parseInt(data.getProperty("reply","-1"));
            if(s.question < -1 || s.question>1 || s.followUp < -1 || s.followUp>1 ||
                s.step==END && (s.reply<0 || s.reply>1)) throw new IllegalArgumentException();
            if(s.question<0) s.followUp=-1;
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
        data.setProperty("route",""+s.route);
        data.setProperty("question",""+s.question);
        data.setProperty("followUp",""+s.followUp);
        data.setProperty("reply",""+s.reply);
        data.setProperty("music",""+sound.music);
        data.setProperty("effects",""+sound.effects);
        for(int i=0;i<s.linked.length;i++) data.setProperty("link"+i,""+s.linked[i]);
        Path temp=path.resolveSibling(path.getFileName()+".tmp");
        try {
            if(legacy) {
                Path backup=path.resolveSibling(path.getFileName()+".bak");
                if(!Files.exists(backup)) Files.copy(path,backup);
                legacy=false;
            }
            try(var out=Files.newOutputStream(temp)) {data.store(out,"Unknown Sender / Act I");}
            Files.move(temp,path,StandardCopyOption.REPLACE_EXISTING);
            failed=false;
        } catch(IOException ex) {
            failed=true;
        }
    }
}
