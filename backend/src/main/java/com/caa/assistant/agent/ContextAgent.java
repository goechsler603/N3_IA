package com.caa.assistant.agent;

import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.Map;

/**
 * AGENTE DE CONTEXTO
 * ──────────────────────────────────────────────────────────────
 * Responsabilidade: analisar o contexto atual (horário, categoria
 * selecionada) e calcular um multiplicador de relevância contextual
 * para cada categoria de pictograma.
 *
 * Heurística: regras de produção simples baseadas na hora do dia.
 *   - Manhã  (6-9):  alimentação ↑, higiene ↑
 *   - Almoço (11-13): alimentação ↑↑
 *   - Tarde  (14-17): escola ↑, lazer ↑
 *   - Noite  (18-21): alimentação ↑, emoções ↑
 */
@Component
public class ContextAgent {

    /**
     * Retorna o peso contextual (0.0 – 1.0) para uma categoria
     * com base no horário atual.
     */
    public double getCategoryContextWeight(String category) {
        int hour = LocalTime.now().getHour();
        String cat = category.toLowerCase();

        return switch (cat) {
            case "alimentação" -> {
                if (hour >= 6  && hour <= 9)  yield 0.9;
                if (hour >= 11 && hour <= 13) yield 1.0;
                if (hour >= 18 && hour <= 21) yield 0.85;
                yield 0.5;
            }
            case "higiene" -> {
                if (hour >= 6  && hour <= 8)  yield 0.95;
                if (hour >= 20 && hour <= 22) yield 0.85;
                yield 0.4;
            }
            case "escola" -> {
                if (hour >= 7  && hour <= 17) yield 0.9;
                yield 0.2;
            }
            case "lazer" -> {
                if (hour >= 14 && hour <= 20) yield 0.85;
                yield 0.45;
            }
            case "emoções" -> 0.6; // emoções são relevantes em qualquer horário
            default -> 0.5;
        };
    }

    /**
     * Retorna os pesos contextuais para todas as categorias cadastradas.
     */
    public Map<String, Double> getAllCategoryWeights() {
        return Map.of(
            "alimentação", getCategoryContextWeight("alimentação"),
            "higiene",      getCategoryContextWeight("higiene"),
            "escola",       getCategoryContextWeight("escola"),
            "lazer",        getCategoryContextWeight("lazer"),
            "emoções",      getCategoryContextWeight("emoções")
        );
    }

    /** Retorna a hora atual do dia (0-23). */
    public int getCurrentHour() {
        return LocalTime.now().getHour();
    }
}
