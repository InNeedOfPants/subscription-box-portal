package com.subscriptionbox.observer;

public class ProximitySMSNotifier implements IDeliveryObserver {
    @Override
    public void onDeliveryUpdate(ShipmentTracker shipment) {
        if (shipment.getRemainingStops() <= 10) {
            System.out.println("[SMS Gateway] DISPATCHING SMS: 'Your delivery driver is " 
                + shipment.getRemainingStops() + " stops away! (Tracking: " 
                + shipment.getTrackingNumber() + ")'");
        }
    }
}
