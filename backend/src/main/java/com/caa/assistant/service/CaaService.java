package com.caa.assistant.service;

import com.caa.assistant.agent.ContextAgent;
import com.caa.assistant.agent.RecommendationAgent;
import com.caa.assistant.agent.RecommendationAgent.ScoredPictogram;
import com.caa.assistant.agent.SearchAgent;
import com.caa.assistant.model.Pictogram;
import com.caa.assistant.model.UsageHistory;
import com.caa.assistant.repository.PictogramRepository;
import com.caa.assistant.repository.UsageHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * ORQUESTRADOR DO SISTEMA
 * ──────────────────────────────────────────────────────────────
 * Coordena os três agentes:
 *   1. ContextAgent   → entende a situação atual
 *   2. SearchAgent    → reduz o espaço de busca
 *   3. RecommendationAgent → ordena por h(n) com Greedy Best-First
 */
@Service
public class CaaService {

    private final PictogramRepository pictogramRepo;
    private final UsageHistoryRepository historyRepo;
    private final SearchAgent searchAgent;
    private final RecommendationAgent recommendationAgent;
    private final ContextAgent contextAgent;

    @Autowired
    public CaaService(PictogramRepository pictogramRepo,
                      UsageHistoryRepository historyRepo,
                      SearchAgent searchAgent,
                      RecommendationAgent recommendationAgent,
                      ContextAgent contextAgent) {
        this.pictogramRepo = pictogramRepo;
        this.historyRepo = historyRepo;
        this.searchAgent = searchAgent;
        this.recommendationAgent = recommendationAgent;
        this.contextAgent = contextAgent;
    }

    // ── PICTOGRAMAS ────────────────────────────────────────────

    public List<Pictogram> getAllPictograms() {
        return pictogramRepo.findAll();
    }

    public Pictogram savePictogram(Pictogram p) {
        return pictogramRepo.save(p);
    }

    public boolean deletePictogram(Long id) {
        if (!pictogramRepo.existsById(id)) return false;
        pictogramRepo.deleteById(id);
        return true;
    }

    // ── RECOMENDAÇÃO PRINCIPAL (pipeline dos 3 agentes) ───────

    /**
     * Pipeline completo de recomendação:
     *  1. ContextAgent avalia o contexto temporal
     *  2. SearchAgent filtra candidatos por categoria/texto
     *  3. RecommendationAgent ordena com Greedy Best-First + Naive Bayes
     *
     * @param category     categoria atual (pode ser null)
     * @param textQuery    texto digitado (pode ser null)
     * @param previousName pictograma anterior selecionado (para Naive Bayes)
     * @param topN         número de sugestões desejadas
     */
    public List<ScoredPictogram> recommend(String category, String textQuery,
                                           String previousName, int topN) {
        // Passo 1: SearchAgent reduz o espaço
        List<Pictogram> candidates = searchAgent.search(category, textQuery);

        // Passo 2: RecommendationAgent aplica Greedy Best-First
        return recommendationAgent.recommend(candidates, previousName, topN);
    }

    // ── HISTÓRICO DE USO ───────────────────────────────────────

    /**
     * Registra que um pictograma foi selecionado.
     * Incrementa usageCount e persiste no histórico para Naive Bayes.
     */
    @Transactional
    public void registerUsage(String selectedName, String previousName) {
        // Atualiza contador no pictograma
        pictogramRepo.findByNameContainingIgnoreCase(selectedName).stream()
            .findFirst()
            .ifPresent(p -> {
                p.incrementUsage();
                pictogramRepo.save(p);
            });

        // Persiste no histórico de sequências
        UsageHistory history = new UsageHistory(
            selectedName, previousName, contextAgent.getCurrentHour()
        );
        historyRepo.save(history);
    }

    public List<Pictogram> getMostUsed() {
        return searchAgent.getMostUsed();
    }

    // ── CONTEXTO ───────────────────────────────────────────────

    public Map<String, Double> getContextWeights() {
        return contextAgent.getAllCategoryWeights();
    }
}
