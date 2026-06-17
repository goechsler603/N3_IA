package com.caa.assistant.model;

import jakarta.persistence.*;

@Entity
@Table(name = "pictograms")
public class Pictogram {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String category;
    private String emoji;

    // Histórico de uso (frequência absoluta)
    private int usageCount = 0;

    public Pictogram() {}

    public Pictogram(String name, String category, String emoji) {
        this.name = name;
        this.category = category;
        this.emoji = emoji;
    }

    // ── Getters & Setters ──────────────────────────────────────
    public Long getId()                  { return id; }
    public void setId(Long id)           { this.id = id; }
    public String getName()              { return name; }
    public void setName(String name)     { this.name = name; }
    public String getCategory()          { return category; }
    public void setCategory(String c)    { this.category = c; }
    public String getEmoji()             { return emoji; }
    public void setEmoji(String emoji)   { this.emoji = emoji; }
    public int getUsageCount()           { return usageCount; }
    public void setUsageCount(int c)     { this.usageCount = c; }
    public void incrementUsage()         { this.usageCount++; }
}
