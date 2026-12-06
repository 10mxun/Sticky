package com.desktopsticky.service;

import com.desktopsticky.model.StickyNote;
import com.desktopsticky.repository.NoteRepository;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NoteServiceTest {
    @Test
    void createsAndPersistsPrimaryNoteWhenRepositoryIsEmpty() {
        MemoryRepository repository = new MemoryRepository();
        NoteService service = new NoteService(repository);

        StickyNote note = service.primaryNote();

        assertNotNull(note);
        assertEquals(1, service.notes().size());
        assertEquals(1, repository.saveCount);
    }

    @Test
    void addsTrimmedTaskAndIgnoresBlankInput() {
        MemoryRepository repository = new MemoryRepository();
        NoteService service = new NoteService(repository);
        StickyNote note = service.primaryNote();
        int before = repository.saveCount;

        service.addTask(note, "  과제 제출  ");
        service.addTask(note, "   ");

        assertEquals(1, note.tasks.size());
        assertEquals("과제 제출", note.tasks.get(0).content);
        assertEquals(before + 1, repository.saveCount);
    }

    private static final class MemoryRepository implements NoteRepository {
        private List<StickyNote> notes = new ArrayList<>();
        private int saveCount;

        @Override public List<StickyNote> load() { return new ArrayList<>(notes); }
        @Override public void save(List<StickyNote> updated) {
            notes = new ArrayList<>(updated);
            saveCount++;
        }
    }
}
