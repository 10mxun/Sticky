package com.desktopsticky.repository;
import com.desktopsticky.model.StickyNote; import com.fasterxml.jackson.core.type.TypeReference; import com.fasterxml.jackson.databind.*; import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule; import java.io.*; import java.nio.file.*; import java.util.*;
public final class JsonNoteRepository implements NoteRepository {
    private final Path file = Paths.get(System.getenv().getOrDefault("APPDATA", System.getProperty("user.home")), "DesktopSticky", "notes.json");
    private final Path backup = file.resolveSibling("notes.backup.json"); private final ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule()).findAndRegisterModules();
    public List<StickyNote> load(){ try { if(!Files.exists(file)) return new ArrayList<>(); return mapper.readValue(file.toFile(), new TypeReference<>(){}); } catch(Exception e){ try { if(Files.exists(backup)) return mapper.readValue(backup.toFile(), new TypeReference<>(){}); } catch(Exception ignored){} return new ArrayList<>(); } }
    public void save(List<StickyNote> notes){ try { Files.createDirectories(file.getParent()); if(Files.exists(file)) Files.copy(file,backup,StandardCopyOption.REPLACE_EXISTING); Path tmp=file.resolveSibling("notes.tmp"); mapper.writerWithDefaultPrettyPrinter().writeValue(tmp.toFile(),notes); Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING); } catch(IOException e){ throw new IllegalStateException("노트 저장 실패",e); } }
}
