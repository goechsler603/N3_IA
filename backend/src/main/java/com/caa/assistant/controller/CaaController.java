package com.caa.assistant.controller;

import com.caa.assistant.agent.RecommendationAgent.ScoredPictogram;
import com.caa.assistant.model.Pictogram;
import com.caa.assistant.service.CaaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class CaaController {

    private final CaaService caaService;

    @Autowired
    public CaaController(CaaService caaService) {
        this.caaService = caaService;
    }

    // ── PICTOGRAMAS ────────────────────────────────────────────

    @GetMapping("/pictograms")
    public List<Pictogram> listAll() {
        return caaService.getAllPictograms();
    }

    @PostMapping("/pictograms")
    public ResponseEntity<Pictogram> create(@RequestBody Pictogram p) {
        return ResponseEntity.ok(caaService.savePictogram(p));
    }

    @DeleteMapping("/pictograms/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return caaService.deletePictogram(id)
            ? ResponseEntity.noContent().build()
            : ResponseEntity.notFound().build();
    }

    // ── RECOMENDAÇÃO (pipeline dos 3 agentes) ─────────────────

    /**
     * GET /api/recommend?category=alimentação&query=á&previous=Quero&top=5
     *
     * Retorna lista de sugestões ordenadas pela heurística Greedy Best-First.
     */
    @GetMapping("/recommend")
    public List<Map<String, Object>> recommend(
        @RequestParam(required = false) String category,
        @RequestParam(required = false) String query,
        @RequestParam(required = false) String previous,
        @RequestParam(defaultValue = "6") int top
    ) {
        List<ScoredPictogram> results = caaService.recommend(category, query, previous, top);

        return results.stream().map(sp -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id",       sp.pictogram().getId());
            m.put("name",     sp.pictogram().getName());
            m.put("category", sp.pictogram().getCategory());
            m.put("emoji",    sp.pictogram().getEmoji());
            m.put("score",    Math.round(sp.score() * 10.0) / 10.0);
            m.put("usageCount", sp.pictogram().getUsageCount());
            return m;
        }).toList();
    }

    // ── HISTÓRICO ──────────────────────────────────────────────

    @PostMapping("/usage")
    public ResponseEntity<Void> registerUsage(@RequestBody Map<String, String> body) {
        String selected = body.get("selected");
        String previous = body.get("previous");
        if (selected == null || selected.isBlank()) return ResponseEntity.badRequest().build();
        caaService.registerUsage(selected, previous);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/history/top")
    public List<Pictogram> topUsed() {
        return caaService.getMostUsed();
    }

    // ── CONTEXTO ───────────────────────────────────────────────

    @GetMapping("/context")
    public Map<String, Object> getContext() {
        Map<String, Object> ctx = new LinkedHashMap<>();
        ctx.put("categoryWeights", caaService.getContextWeights());
        ctx.put("hour", java.time.LocalTime.now().getHour());
        return ctx;
    }
}
