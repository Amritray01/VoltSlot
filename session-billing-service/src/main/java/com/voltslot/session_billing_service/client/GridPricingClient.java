package com.voltslot.session_billing_service.client;

import com.voltslot.session_billing_service.dto.GridQuoteRequest;
import com.voltslot.session_billing_service.dto.GridQuoteResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "grid-pricing-service")
public interface GridPricingClient {

    @PostMapping("/api/grid/quote")
    GridQuoteResponse evaluateQuote(@RequestBody GridQuoteRequest request);
}
