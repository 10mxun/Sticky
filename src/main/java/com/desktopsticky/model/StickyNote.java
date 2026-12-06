package com.desktopsticky.model;
import java.util.*; 
public class StickyNote {
    public String id = UUID.randomUUID().toString(); public String title = "오늘 할 일"; public List<Task> tasks = new ArrayList<>();
    public double x=120,y=120,width=380,height=460; public NoteColor color=NoteColor.YELLOW; public boolean alwaysOnTop=true, visible=true;
    public boolean taskListInitialized;
    public StickyNote() {}
}
