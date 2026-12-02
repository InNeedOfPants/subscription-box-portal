package com.subscriptionbox.observer;

import java.util.ArrayList;
import java.util.List;

public class ShipmentTracker implements ISubject {
    private final List<IDeliveryObserver> observers = new ArrayList<>();
    private final String trackingNumber;
    private String status;
    private int remainingStops;

    public ShipmentTracker(String trackingNumber) {
        this.trackingNumber = trackingNumber;
        this.status = "OUT_FOR_DELIVERY";
    }

    @Override
    public void attach(IDeliveryObserver observer) {
        observers.add(observer);
    }

    @Override
    public void detach(IDeliveryObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        for (IDeliveryObserver observer : observers) {
            observer.onDeliveryUpdate(this);
        }
    }

    public void updateTelemetry(int stopsAway, String newStatus) {
        this.remainingStops = stopsAway;
        this.status = newStatus;
        notifyObservers(); // Automatically triggers all registered listeners
    }

    public int getRemainingStops() { return remainingStops; }
    public String getTrackingNumber() { return trackingNumber; }
    public String getStatus() { return status; }
}
