package com.voltslot.session_billing_service.client;

import com.voltslot.session_billing_service.dto.ChargerLockRequest;
import com.voltslot.session_billing_service.dto.ChargerLockResponse;
import com.voltslot.session_billing_service.dto.ChargerPortDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "charger-slot-service")
public interface ChargerSlotClient {

    @GetMapping("/api/chargers/{portId}")
    ChargerPortDto getCharger(@PathVariable("portId") Long portId);

    @PostMapping("/api/chargers/lock")
    ChargerLockResponse lockCharger(@RequestBody ChargerLockRequest request);

    @PostMapping("/api/chargers/locks/{lockToken}/release")
    ChargerLockResponse releaseLock(@PathVariable("lockToken") String lockToken);
}
