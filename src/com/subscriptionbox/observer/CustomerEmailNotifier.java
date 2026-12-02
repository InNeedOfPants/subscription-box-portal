package com.subscriptionbox.observer;

public class CustomerEmailNotifier implements IDeliveryObserver {
    @Override
    public void onDeliveryUpdate(ShipmentTracker shipment) {
        if (shipment.getRemainingStops() <= 10) {
            System.out.println("[Email Gateway] DISPATCHING EMAIL: 'Delivery drop instructions & entry buzzer codes confirmed for " 
                + shipment.getTrackingNumber() + ".'");
        }
    }
}
