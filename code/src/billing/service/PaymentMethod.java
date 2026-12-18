package billing.service;

import billing.model.Invoice;
import billing.util.Helpers;

// Strategy: kol tari2et daf3 laha qawa3edha (Cash / Card)
public interface PaymentMethod {
    String getName();

    String validate(Invoice invoice, double amount);

    class CashPayment implements PaymentMethod {
        @Override
        public String getName() { return "Cash"; }

        @Override
        public String validate(Invoice invoice, double amount) {
            return null;
        }
    }

    class CardPayment implements PaymentMethod {
        private static final double MINIMUM = 10;

        @Override
        public String getName() {
             return "Card"; }

        @Override
        public String validate(Invoice invoice, double amount) {
            boolean settlesInvoice = amount >= invoice.getRemaining();
            if (amount < MINIMUM && !settlesInvoice) {
                return "Card payments must be at least " + Helpers.formatMoney(MINIMUM)
                        + " unless they settle the remaining balance.";
            }
            return null;
        }
    }

    // Factory Method->each concrete factory decides which payment object to create
    abstract class Factory {
        public abstract PaymentMethod create();
    }

    class CashFactory extends Factory {
        @Override
        public PaymentMethod create() {
             return new CashPayment(); }
    }

    class CardFactory extends Factory {
        @Override
        public PaymentMethod create() {
             return new CardPayment(); }
    }
}
