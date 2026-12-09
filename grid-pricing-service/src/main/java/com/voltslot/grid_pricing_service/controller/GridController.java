package com.voltslot.grid_pricing_service.controller;

import com.voltslot.grid_pricing_service.dto.GridQuoteRequest;
import com.voltslot.grid_pricing_service.dto.GridQuoteResponse;
import com.voltslot.grid_pricing_service.dto.SubstationResponse;
import com.voltslot.grid_pricing_service.dto.UpdateLoadRequest;
import com.voltslot.grid_pricing_service.service.GridPricingService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/grid")
public class GridController {

    private final GridPricingService gridPricingService;

    public GridController(GridPricingService gridPricingService) {
        this.gridPricingService = gridPricingService;
    }

    @GetMapping("/substations")
    public List<SubstationResponse> listSubstations() {
        return gridPricingService.listSubstations();
    }

    @PostMapping("/substations/{zoneCode}/load")
    public SubstationResponse updateLoad(
            @PathVariable String zoneCode,
            @Valid @RequestBody UpdateLoadRequest request) {
        return gridPricingService.updateLoad(zoneCode, request.currentLoadKw());
    }

    @PostMapping("/quote")
    public GridQuoteResponse evaluateQuote(@Valid @RequestBody GridQuoteRequest request) {
        return gridPricingService.evaluateQuote(request);
    }
}
