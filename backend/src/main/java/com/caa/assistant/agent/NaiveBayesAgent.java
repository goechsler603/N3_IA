package com.caa.assistant.agent;

import com.caa.assistant.repository.UsageHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AGENTE NAIVE BAYES
 * ──────────────────────────────────────────────────────────────
 * Responsabilidade: calcular a probabilidade condicional do próximo
 * pictograma dado o pictograma anterior.
 *
 * Fórmula (Naive Bayes com Laplace Smoothing):
 *   P(next | prev) = (count(prev → next) + 1) / (count(prev) + V)
 *   onde V = número total de pictogramas distintos (vocabulário)
 *
 * Isso evita probabilidade zero para transições nunca observadas.
 */
@Component
public class NaiveBayesAgent {

    private final UsageHistoryRepository historyRepository;

    @Autowired
    public NaiveBayesAgent(UsageHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    /**
     * Calcula P(candidato | anterior) para um pictograma candidato.
     *
     * @param previousName  nome do pictograma anterior (contexto)
     * @param candidateName nome do candidato a avaliar
     * @param vocabulary    tamanho total do vocabulário (nº de pictogramas)
     * @return probabilidade estimada entre 0.0 e 1.0
     */
    public double conditionalProbability(String previousName, String candidateName, long vocabulary) {
        if (previousName == null || previousName.isBlank()) {
            // Sem antecessor → usar frequência global como prior
            long globalCount = historyRepository.countGlobalUsage(candidateName);
            long total = historyRepository.count();
            if (total == 0) return 1.0 / vocabulary; // distribuição uniforme
            return (double)(globalCount + 1) / (total + vocabulary);
        }

        long transitionCount = historyRepository.countTransition(previousName, candidateName);
        long fromPreviousTotal = historyRepository.countFromPrevious(previousName);

        // Laplace Smoothing: +1 no numerador, +V no denominador
        return (double)(transitionCount + 1) / (fromPreviousTotal + vocabulary);
    }

    /**
     * Retorna um mapa de probabilidades para todos os candidatos
     * dado um pictograma antecessor.
     */
    public Map<String, Double> getProbabilities(String previousName, List<String> candidates) {
        long vocab = Math.max(candidates.size(), 1);
        Map<String, Double> probs = new HashMap<>();
        for (String candidate : candidates) {
            probs.put(candidate, conditionalProbability(previousName, candidate, vocab));
        }
        return probs;
    }
}
