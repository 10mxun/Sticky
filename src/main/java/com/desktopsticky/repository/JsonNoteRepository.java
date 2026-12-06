package com.desktopsticky.repository;
import com.desktopsticky.model.StickyNote; import com.fasterxml.jackson.core.type.TypeReference; import com.fasterxml.jackson.databind.*; import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule; import java.io.*; import java.nio.file.*; import java.util.*;
public final class JsonNoteRepository implements NoteRepository {
    private final Path file;
    private final Path backup;
    private final ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule()).findAndRegisterModules().disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    public JsonNoteRepository(){this(Paths.get(System.getenv().getOrDefault("APPDATA", System.getProperty("user.home")), "DesktopSticky", "notes.json"));}
    public JsonNoteRepository(Path file){this.file=file; this.backup=file.resolveSibling("notes.backup.json");}
    public List<StickyNote> load(){ try { if(!Files.exists(file)) return new ArrayList<>(); return mapper.readValue(file.toFile(), new TypeReference<>(){}); } catch(Exception e){ try { if(Files.exists(backup)) return mapper.readValue(backup.toFile(), new TypeReference<>(){}); } catch(Exception ignored){} return new ArrayList<>(); } }
    public void save(List<StickyNote> notes){ try { Files.createDirectories(file.getParent()); preserveValidBackup(); Path tmp=file.resolveSibling("notes.tmp"); mapper.writerWithDefaultPrettyPrinter().writeValue(tmp.toFile(),notes); Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING); } catch(IOException e){ throw new IllegalStateException("노트 저장 실패",e); } }
    private void preserveValidBackup() throws IOException {
        if(!Files.exists(file)) return;
        try {
            mapper.readValue(file.toFile(), new TypeReference<List<StickyNote>>(){});
        } catch(Exception invalidCurrentFile) {
            return;
        }
        Files.copy(file,backup,StandardCopyOption.REPLACE_EXISTING);
    }
}
