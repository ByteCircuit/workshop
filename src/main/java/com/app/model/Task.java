package com.app.model;

/**
 * Represents a task row from the Supabase `tasks` table.
 */
public class Task {
    private int id;
    private String title;
    private String description;
    private boolean completed;
    private String created_at;

    public Task() {}

    public Task(String title, String description) {
        this.title = title;
        this.description = description;
        this.completed = false;
    }

    // ── Getters & Setters ──────────────────────────────

    public int getId()                        { return id; }
    public void setId(int id)                 { this.id = id; }

    public String getTitle()                  { return title; }
    public void setTitle(String title)        { this.title = title; }

    public String getDescription()            { return description; }
    public void setDescription(String d)      { this.description = d; }

    public boolean isCompleted()              { return completed; }
    public void setCompleted(boolean c)       { this.completed = c; }

    public String getCreatedAt()              { return created_at; }
    public void setCreated_at(String c)       { this.created_at = c; }

    @Override
    public String toString() {
        return title;
    }
}
