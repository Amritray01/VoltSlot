package com.voltslot.grid_pricing_service.repository;

import com.voltslot.grid_pricing_service.entity.GridQuoteEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GridQuoteEvaluationRepository extends JpaRepository<GridQuoteEvaluation, Long> {
}
