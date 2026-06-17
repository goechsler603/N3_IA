package com.caa.assistant.repository;

import com.caa.assistant.model.UsageHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UsageHistoryRepository extends JpaRepository<UsageHistory, Long> {

    // Total de ocorrências de um pictograma dado um antecessor (para Naive Bayes)
    @Query("SELECT COUNT(u) FROM UsageHistory u WHERE u.previousPictogram = :prev AND u.selectedPictogram = :sel")
    long countTransition(@Param("prev") String prev, @Param("sel") String sel);

    // Total de transições que partiram de um determinado anterior
    @Query("SELECT COUNT(u) FROM UsageHistory u WHERE u.previousPictogram = :prev")
    long countFromPrevious(@Param("prev") String prev);

    // Todos os pictogramas selecionados após um determinado anterior
    @Query("SELECT DISTINCT u.selectedPictogram FROM UsageHistory u WHERE u.previousPictogram = :prev")
    List<String> findDistinctNextAfter(@Param("prev") String prev);

    // Total de registros para calcular frequência global
    @Query("SELECT COUNT(u) FROM UsageHistory u WHERE u.selectedPictogram = :sel")
    long countGlobalUsage(@Param("sel") String sel);
}
