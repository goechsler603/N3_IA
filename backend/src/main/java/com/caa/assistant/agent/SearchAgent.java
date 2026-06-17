package com.caa.assistant.agent;

import com.caa.assistant.model.Pictogram;
import com.caa.assistant.repository.PictogramRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * AGENTE DE BUSCA
 * ──────────────────────────────────────────────────────────────
 * Responsabilidade: localizar pictogramas relevantes dentro da base
 * de dados, reduzindo o espaço de busca antes que o Agente de
 * Recomendação aplique a heurística Greedy Best-First.
 *
 * Estratégias de busca:
 *  1. Por texto livre (substring no nome)
 *  2. Por categoria
 *  3. Todos (quando não há filtro)
 */
@Component
public class SearchAgent {

    private final PictogramRepository pictogramRepository;

    @Autowired
    public SearchAgent(PictogramRepository pictogramRepository) {
        this.pictogramRepository = pictogramRepository;
    }

    /**
     * Busca pictogramas por texto livre no nome.
     * Retorna lista não-ordenada para o agente de recomendação processar.
     */
    public List<Pictogram> searchByText(String query) {
        if (query == null || query.isBlank()) return pictogramRepository.findAll();
        return pictogramRepository.findByNameContainingIgnoreCase(query.trim());
    }

    /**
     * Retorna todos os pictogramas de uma categoria específica.
     */
    public List<Pictogram> searchByCategory(String category) {
        if (category == null || category.isBlank()) return pictogramRepository.findAll();
        return pictogramRepository.findByCategory(category);
    }

    /**
     * Busca combinada: categoria + texto.
     */
    public List<Pictogram> search(String category, String textQuery) {
        List<Pictogram> pool;

        if (category != null && !category.isBlank()) {
            pool = pictogramRepository.findByCategory(category);
        } else {
            pool = pictogramRepository.findAll();
        }

        if (textQuery != null && !textQuery.isBlank()) {
            String q = textQuery.toLowerCase().trim();
            pool = pool.stream()
                .filter(p -> p.getName().toLowerCase().contains(q))
                .collect(Collectors.toList());
        }

        return pool;
    }

    /** Retorna o ranking global por frequência de uso (histórico). */
    public List<Pictogram> getMostUsed() {
        return pictogramRepository.findAllByOrderByUsageCountDesc();
    }
}
