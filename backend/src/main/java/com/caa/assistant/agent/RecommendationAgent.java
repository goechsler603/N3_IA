package com.caa.assistant.agent;

import com.caa.assistant.model.Pictogram;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * AGENTE DE RECOMENDAÇÃO — Greedy Best-First Search
 * ──────────────────────────────────────────────────────────────
 * Responsabilidade: ordenar uma lista de pictogramas candidatos
 * aplicando a função heurística h(n) e retornar os melhores.
 *
 * Função Heurística h(n):
 * ┌──────────────────────────────────────────────────────┐
 * │  h(n) = w1·freq + w2·bayesProb + w3·contextWeight   │
 * │                                                       │
 * │  freq          = usageCount normalizado (0-100)       │
 * │  bayesProb     = P(n | anterior) × 100               │
 * │  contextWeight = peso temporal da categoria (0-100)   │
 * │                                                       │
 * │  Pesos padrão: w1=0.40, w2=0.35, w3=0.25            │
 * └──────────────────────────────────────────────────────┘
 *
 * O algoritmo Greedy Best-First expande sempre o nó com maior h(n),
 * sem considerar o custo acumulado g(n) — adequado aqui porque
 * queremos a sugestão mais rápida possível, não o caminho ótimo.
 */
@Component
public class RecommendationAgent {

    private static final double W_FREQ    = 0.40;
    private static final double W_BAYES   = 0.35;
    private static final double W_CONTEXT = 0.25;

    private final NaiveBayesAgent naiveBayesAgent;
    private final ContextAgent contextAgent;

    @Autowired
    public RecommendationAgent(NaiveBayesAgent naiveBayesAgent, ContextAgent contextAgent) {
        this.naiveBayesAgent = naiveBayesAgent;
        this.contextAgent = contextAgent;
    }

    /**
     * Aplica Greedy Best-First Search para ordenar pictogramas por h(n).
     *
     * @param candidates    lista de pictogramas candidatos
     * @param previousName  nome do pictograma anterior (para Naive Bayes)
     * @param topN          número máximo de sugestões a retornar
     * @return lista ordenada por relevância decrescente, com pontuação
     */
    public List<ScoredPictogram> recommend(List<Pictogram> candidates,
                                           String previousName,
                                           int topN) {
        if (candidates == null || candidates.isEmpty()) return Collections.emptyList();

        // Normalizar frequência de uso
        int maxUsage = candidates.stream()
            .mapToInt(Pictogram::getUsageCount).max().orElse(1);
        if (maxUsage == 0) maxUsage = 1;

        // Calcular probabilidades Naive Bayes para todos os candidatos
        List<String> names = candidates.stream().map(Pictogram::getName).toList();
        Map<String, Double> bayesProbs = naiveBayesAgent.getProbabilities(previousName, names);

        // Calcular h(n) para cada candidato
        PriorityQueue<ScoredPictogram> openSet = new PriorityQueue<>(
            Comparator.comparingDouble(ScoredPictogram::score).reversed()
        );

        for (Pictogram p : candidates) {
            double freqScore    = (double) p.getUsageCount() / maxUsage * 100.0;
            double bayesScore   = bayesProbs.getOrDefault(p.getName(), 0.0) * 100.0;
            double contextScore = contextAgent.getCategoryContextWeight(p.getCategory()) * 100.0;

            double heuristic = W_FREQ * freqScore
                             + W_BAYES * bayesScore
                             + W_CONTEXT * contextScore;

            openSet.add(new ScoredPictogram(p, heuristic));
        }

        // Greedy: retira sempre o de maior h(n)
        List<ScoredPictogram> result = new ArrayList<>();
        while (!openSet.isEmpty() && result.size() < topN) {
            result.add(openSet.poll());
        }
        return result;
    }

    /** DTO para retornar pictograma + pontuação calculada */
    public record ScoredPictogram(Pictogram pictogram, double score) {}
}
