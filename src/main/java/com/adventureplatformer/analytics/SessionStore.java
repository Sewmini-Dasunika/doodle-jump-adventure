package com.adventureplatformer.analytics;
import java.nio.file.*;
import java.io.IOException;
import java.util.*;

/** Local durable source for offline analytics and idempotent MySQL synchronization. */
public final class SessionStore {
    private final Path file;
    public SessionStore(Path file){this.file=file.toAbsolutePath();}
    public List<Session> load() throws IOException {
        if(!Files.exists(file))return List.of();
        Map<UUID,Session> result=new LinkedHashMap<>();
        int n=0;
        for(String line:Files.readAllLines(file)){
            n++; if(line.isBlank())continue;
            try{Session s=Session.decode(line);result.put(s.id(),s);}
            catch(RuntimeException e){System.err.println("Skipping invalid analytics row "+n);}
        }
        return List.copyOf(result.values());
    }
    public void append(Session session) throws IOException {
        Files.createDirectories(file.getParent());
        Files.writeString(file,session.encode()+"\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);
    }
}
