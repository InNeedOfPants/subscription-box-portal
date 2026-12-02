package com.subscriptionbox.state;

public class RetryingPaymentState extends SubscriptionState {
    @Override
    public void pause(SubscriptionInstance context, int months) {
        throw new IllegalStateException("Cannot pause an account with unresolved billing failures.");
    }

    @Override
    public void resume(SubscriptionInstance context) {
        throw new IllegalStateException("Account is not paused.");
    }

    @Override
    public void handlePaymentFailure(SubscriptionInstance context) {
        context.incrementRetryCounter();
        System.out.println("[State: RETRYING_PAYMENT] Automated retry attempt " 
            + context.getRetryCounter() + " failed.");
        
        if (context.getRetryCounter() > 3) {
            context.setState(new SuspendedState());
            System.out.println("[State: RETRYING_PAYMENT -> SUSPENDED] Retry limit exceeded. Account suspended.");
        }
    }

    @Override
    public boolean canCustomize() {
        return false;
    }
}
