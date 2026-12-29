package com.subscriptionbox.observer;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LogisticsAuditObserver implements IDeliveryObserver {
    private final List<String> auditLog = new ArrayList<>();

    @Override
    public void onDeliveryUpdate(ShipmentTracker shipment) {
        String entry = String.format(
            "[AUDIT] %s | tracking=%s | status=%s | remainingStops=%d",
            Instant.now(),
            shipment.getTrackingNumber(),
            shipment.getStatus(),
            shipment.getRemainingStops()
        );
        auditLog.add(entry);
        System.out.println(entry);
    }

    public List<String> getAuditLog() {
        return Collections.unmodifiableList(auditLog);
    }
}
