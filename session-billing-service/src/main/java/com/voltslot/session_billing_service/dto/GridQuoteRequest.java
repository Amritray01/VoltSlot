package com.voltslot.session_billing_service.dto;

public record GridQuoteRequest(String driverId, String zoneCode, Integer requestedPowerKw) {}
