package com.desktopsticky.service;
import com.desktopsticky.model.*; import com.desktopsticky.repository.*; import java.util.*;
public final class NoteService {
    private final NoteRepository repository; private final List<StickyNote> notes;
    public NoteService(NoteRepository repository){this.repository=repository; this.notes=repository.load();}
    public List<StickyNote> notes(){return notes;} public StickyNote create(){StickyNote n=new StickyNote(); notes.add(n); save(); return n;}
    public StickyNote primaryNote(){return notes.isEmpty()?create():notes.get(0);}
    public void delete(StickyNote n){notes.remove(n); save();} public void save(){repository.save(notes);}
    public void addTask(StickyNote n,String text){if(text==null||text.isBlank())return; n.tasks.add(new Task(text.trim())); save();}
    public void toggle(StickyNote n,Task t){t.completed=!t.completed; t.updatedAt=java.time.LocalDateTime.now(); save();}
    public void removeTask(StickyNote n,Task t){n.tasks.remove(t); save();} public void clearCompleted(StickyNote n){n.tasks.removeIf(t->t.completed); save();}
}
