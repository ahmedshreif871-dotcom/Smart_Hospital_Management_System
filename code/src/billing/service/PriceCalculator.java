package billing.service;

// Decorator Pattern-> invoice total wrapped with discounts
// Decorator 3shan adef ay no3 5asm gded mn 8er ma a8yar fe el class 
public interface PriceCalculator {
    double calculate();

    class BaseTotal implements PriceCalculator {
        private final double subtotal;

        public BaseTotal(double subtotal) {
            this.subtotal = subtotal;
        }

        @Override
        public double calculate() {
            return subtotal;
        }
    }

    // 5asm mabla8 sabet w el result mayenzelsh a2al men 0
    class FixedDiscount implements PriceCalculator {
        private final PriceCalculator inner;
        private final double amount;

        public FixedDiscount(PriceCalculator inner, double amount) {
            this.inner = inner;
            this.amount = amount;
        }

        @Override
        public double calculate() {
            return Math.max(0, inner.calculate() - amount);
        }
    }

    // 5asm nesba men el total
    class PercentDiscount implements PriceCalculator {
        private final PriceCalculator inner;
        private final double percent;

        public PercentDiscount(PriceCalculator inner, double percent) {
            this.inner = inner;
            this.percent = percent;
        }

        @Override
        public double calculate() {
            return inner.calculate() * (1 - percent / 100.0);
        }
    }
}
