package billing.model;

import java.time.LocalDateTime; // el tare5 + el time

public class Payment {
    private final LocalDateTime time;
    private final double amount;
    private final String method;

    // kol ma ydfa3 el wa2t w el mabla8 w tare2t el daf3 (Cash/Card)
    // el time mojem 3shan momken ydfa3 kza marah fe el youm 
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
