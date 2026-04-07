package com.example.medianotesapp;

public class Note {

    private int    id;
    private String title;
    private String description;
    private String imagePath;
    private String date;
    private String priority;   // extra field for roll no 65

    // ─── Constructors ────────────────────────────────────────────────────────

    public Note() {}

    public Note(int id, String title, String description,
                String imagePath, String date, String priority) {
        this.id          = id;
        this.title       = title;
        this.description = description;
        this.imagePath   = imagePath;
        this.date        = date;
        this.priority    = priority;
    }

    // ─── Getters ─────────────────────────────────────────────────────────────

    public int    getId()          { return id; }
    public String getTitle()       { return title; }
    public String getDescription() { return description; }
    public String getImagePath()   { return imagePath; }
    public String getDate()        { return date; }
    public String getPriority()    { return priority; }

    // ─── Setters ─────────────────────────────────────────────────────────────

    public void setId         (int    id)          { this.id          = id; }
    public void setTitle      (String title)        { this.title       = title; }
    public void setDescription(String description)  { this.description = description; }
    public void setImagePath  (String imagePath)    { this.imagePath   = imagePath; }
    public void setDate       (String date)         { this.date        = date; }
    public void setPriority   (String priority)     { this.priority    = priority; }

    // ─── Helper ──────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return "Note{id=" + id +
                ", title='" + title + '\'' +
                ", priority='" + priority + '\'' +
                ", date='" + date + '\'' + '}';
    }
}