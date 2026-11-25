package com.example.notes;

import java.util.Objects;

public class Note {
    private String title;
    private String content;

    public Note(String title, String content) {
        setTitle(title);
        setContent(content);
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = Objects.requireNonNull(title, "title");
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = Objects.requireNonNull(content, "content");
    }

    @Override
    public String toString() {
        String preview = content.replaceAll("\\s+", " ").trim();
        if (preview.length() > 70) {
            preview = preview.substring(0, 67) + "...";
        }
        return title + System.lineSeparator() + preview;
    }
}
