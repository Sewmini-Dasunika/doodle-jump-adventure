package com.adventureplatformer.engine;
import java.nio.file.*;
import java.io.IOException;

/** Small versioned local save; call outside Swing EDT. */
public final class ProgressStore {
    private final Path path;
    public ProgressStore(Path path){this.path=path.toAbsolutePath();}
    public int load() throws IOException {
        if(!Files.exists(path))return 0;
        String s=Files.readString(path).trim();
        if(!s.matches("v1:[0-4]"))throw new IOException("Invalid campaign save");
        return Integer.parseInt(s.substring(3));
    }
    public void save(int completed) throws IOException {
        if(completed<0||completed>4)throw new IllegalArgumentException("Invalid progress");
        Files.createDirectories(path.getParent());
        Path tmp=Files.createTempFile(path.getParent(),"progress-",".tmp");
        try {Files.writeString(tmp,"v1:"+completed+"\n");
            try {Files.move(tmp,path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
            catch(AtomicMoveNotSupportedException e){Files.move(tmp,path,StandardCopyOption.REPLACE_EXISTING);}
        }finally{Files.deleteIfExists(tmp);}
    }
}
