package com.caa.assistant.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Registra cada seleção de pictograma e seu antecessor.
 * Usado pelo Naive Bayes para calcular P(next | previous).
 */
@Entity
@Table(name = "usage_history")
public class UsageHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Pictograma que foi selecionado agora
    private String selectedPictogram;

    // Pictograma selecionado imediatamente antes (pode ser null na 1ª seleção)
    private String previousPictogram;

    private LocalDateTime timestamp;

    // Hora do dia (0-23) para heurística de contexto temporal
    private int hourOfDay;

    public UsageHistory() {}

    public UsageHistory(String selected, String previous, int hourOfDay) {
        this.selectedPictogram = selected;
        this.previousPictogram = previous;
        this.hourOfDay = hourOfDay;
        this.timestamp = LocalDateTime.now();
    }

    // ── Getters & Setters ──────────────────────────────────────
    public Long getId()                          { return id; }
    public String getSelectedPictogram()         { return selectedPictogram; }
    public void setSelectedPictogram(String s)   { this.selectedPictogram = s; }
    public String getPreviousPictogram()         { return previousPictogram; }
    public void setPreviousPictogram(String p)   { this.previousPictogram = p; }
    public LocalDateTime getTimestamp()          { return timestamp; }
    public void setTimestamp(LocalDateTime t)    { this.timestamp = t; }
    public int getHourOfDay()                    { return hourOfDay; }
    public void setHourOfDay(int h)              { this.hourOfDay = h; }
}
