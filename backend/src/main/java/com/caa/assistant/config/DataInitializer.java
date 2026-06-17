package com.caa.assistant.config;

import com.caa.assistant.model.Pictogram;
import com.caa.assistant.model.UsageHistory;
import com.caa.assistant.repository.PictogramRepository;
import com.caa.assistant.repository.UsageHistoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Popula o banco com dados iniciais para demonstração.
 * Inclui pictogramas e histórico simulado para que o Naive Bayes
 * já tenha dados suficientes na primeira execução.
 */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(PictogramRepository pictogramRepo,
                               UsageHistoryRepository historyRepo) {
        return args -> {
            // ── Alimentação ────────────────────────────────────
            Pictogram agua    = new Pictogram("Água",    "Alimentação", "💧");
            Pictogram suco    = new Pictogram("Suco",    "Alimentação", "🥤");
            Pictogram leite   = new Pictogram("Leite",   "Alimentação", "🥛");
            Pictogram comer   = new Pictogram("Comer",   "Alimentação", "🍽️");
            Pictogram maca    = new Pictogram("Maçã",    "Alimentação", "🍎");
            Pictogram pao     = new Pictogram("Pão",     "Alimentação", "🍞");

            // ── Emoções ────────────────────────────────────────
            Pictogram feliz   = new Pictogram("Feliz",   "Emoções", "😊");
            Pictogram triste  = new Pictogram("Triste",  "Emoções", "😢");
            Pictogram bravo   = new Pictogram("Bravo",   "Emoções", "😠");
            Pictogram medo    = new Pictogram("Medo",    "Emoções", "😨");

            // ── Higiene ────────────────────────────────────────
            Pictogram banho   = new Pictogram("Banho",     "Higiene", "🛁");
            Pictogram banheiro= new Pictogram("Banheiro",  "Higiene", "🚽");
            Pictogram escovar = new Pictogram("Escovar dentes", "Higiene", "🪥");
            Pictogram lavar   = new Pictogram("Lavar mãos", "Higiene", "🧼");

            // ── Escola ────────────────────────────────────────
            Pictogram estudar = new Pictogram("Estudar",   "Escola", "📚");
            Pictogram escrever= new Pictogram("Escrever",  "Escola", "✏️");
            Pictogram ler     = new Pictogram("Ler",       "Escola", "📖");
            Pictogram ajuda   = new Pictogram("Ajuda",     "Escola", "🙋");

            // ── Lazer ─────────────────────────────────────────
            Pictogram brincar = new Pictogram("Brincar",   "Lazer", "⚽");
            Pictogram tv      = new Pictogram("Assistir TV","Lazer", "📺");
            Pictogram musica  = new Pictogram("Música",    "Lazer", "🎵");
            Pictogram dormir  = new Pictogram("Dormir",    "Lazer", "😴");

            // ── Comunicação ────────────────────────────────────
            Pictogram quero   = new Pictogram("Quero",  "Comunicação", "🙏");
            Pictogram nao     = new Pictogram("Não",    "Comunicação", "🚫");
            Pictogram sim     = new Pictogram("Sim",    "Comunicação", "✅");
            Pictogram oi      = new Pictogram("Oi",     "Comunicação", "👋");

            // Salvar todos
            pictogramRepo.saveAll(java.util.List.of(
                agua, suco, leite, comer, maca, pao,
                feliz, triste, bravo, medo,
                banho, banheiro, escovar, lavar,
                estudar, escrever, ler, ajuda,
                brincar, tv, musica, dormir,
                quero, nao, sim, oi
            ));

            // ── Ajuste de usageCount inicial ──────────────────
            agua.setUsageCount(50);    banheiro.setUsageCount(35);
            brincar.setUsageCount(27); comer.setUsageCount(22);
            feliz.setUsageCount(18);   suco.setUsageCount(15);
            leite.setUsageCount(12);   tv.setUsageCount(10);
            quero.setUsageCount(40);   sim.setUsageCount(30);
            pictogramRepo.saveAll(java.util.List.of(
                agua, banheiro, brincar, comer, feliz, suco, leite, tv, quero, sim
            ));

            // ── Histórico simulado para Naive Bayes ───────────
            // Padrão: Quero → Água (60x), Quero → Comer (20x), Quero → Brincar (10x)
            for (int i = 0; i < 60; i++) historyRepo.save(new UsageHistory("Água",    "Quero", 8));
            for (int i = 0; i < 20; i++) historyRepo.save(new UsageHistory("Comer",   "Quero", 12));
            for (int i = 0; i < 10; i++) historyRepo.save(new UsageHistory("Brincar", "Quero", 15));
            for (int i = 0; i < 15; i++) historyRepo.save(new UsageHistory("Banheiro","Quero", 7));
            // Padrão: Comer → Água (30x), Comer → Suco (10x)
            for (int i = 0; i < 30; i++) historyRepo.save(new UsageHistory("Água",  "Comer", 12));
            for (int i = 0; i < 10; i++) historyRepo.save(new UsageHistory("Suco",  "Comer", 12));
            // Padrão: Feliz → Brincar (8x)
            for (int i = 0; i <  8; i++) historyRepo.save(new UsageHistory("Brincar", "Feliz", 14));

            System.out.println("✅  CAA Smart Assistant iniciado com " +
                pictogramRepo.count() + " pictogramas e " +
                historyRepo.count() + " registros de histórico.");
        };
    }
}
