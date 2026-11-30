package com.desktopsticky.repository;
import com.desktopsticky.model.StickyNote; import java.util.List;
public interface NoteRepository { List<StickyNote> load(); void save(List<StickyNote> notes); }
