package com.subscriptionbox.observer;

public interface ISubject {
    void attach(IDeliveryObserver observer);
    void detach(IDeliveryObserver observer);
    void notifyObservers();
}
