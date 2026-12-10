package billing.model;

import java.time.LocalDateTime;

public class Payment {
    private final LocalDateTime time;
    private final double amount;
    private final String method;

    public Payment(LocalDateTime time, double amount, String method) {
        this.time = time;
        this.amount = amount;
        this.method = method;
    }

    public LocalDateTime getTime() { 
        return time; }
    public double getAmount() { 
        return amount; }
    public String getMethod() { 
        return method; }
}
