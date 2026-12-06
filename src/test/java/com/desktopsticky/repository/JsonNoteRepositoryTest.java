package com.desktopsticky.repository;

import com.desktopsticky.model.NoteColor;
import com.desktopsticky.model.StickyNote;
import com.desktopsticky.model.Task;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;

class JsonNoteRepositoryTest {
    @TempDir Path tempDir;

    @Test
    void savesAndRestoresTasksColorAndWindowBounds() {
        JsonNoteRepository repository = new JsonNoteRepository(tempDir.resolve("notes.json"));
        StickyNote note = new StickyNote();
        note.color = NoteColor.BLUE;
        note.x = 240;
        note.y = 180;
        note.width = 420;
        note.height = 500;
        Task task = new Task("시험 공부");
        task.completed = true;
        task.groupDate = "내일";
        note.tasks.add(task);

        repository.save(java.util.List.of(note));
        StickyNote restored = repository.load().get(0);

        assertEquals(NoteColor.BLUE, restored.color);
        assertEquals(240, restored.x);
        assertEquals(180, restored.y);
        assertEquals(420, restored.width);
        assertEquals(500, restored.height);
        assertEquals(1, restored.tasks.size());
        assertEquals(task.id, restored.tasks.get(0).id);
        assertEquals("내일", restored.tasks.get(0).groupDate);
        assertTrue(restored.tasks.get(0).completed);
    }

    @Test
    void keepsTheLastValidBackupWhenCurrentFileIsCorrupt() throws Exception {
        Path file = tempDir.resolve("notes.json");
        JsonNoteRepository repository = new JsonNoteRepository(file);
        StickyNote first = new StickyNote();
        repository.save(java.util.List.of(first));
        StickyNote second = new StickyNote();
        second.color = NoteColor.BLUE;
        repository.save(java.util.List.of(second));
        Files.writeString(file, "{ broken json");

        StickyNote recovered = repository.load().get(0);
        assertEquals(NoteColor.YELLOW, recovered.color);
        repository.save(java.util.List.of(recovered));
        assertEquals(NoteColor.YELLOW, new JsonNoteRepository(tempDir.resolve("notes.backup.json")).load().get(0).color);
    }
}
