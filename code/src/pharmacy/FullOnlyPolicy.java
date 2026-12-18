package pharmacy;

/** Dispenses the full amount or nothing. */
public class FullOnlyPolicy extends DispensePolicy {
    @Override
    public int amountToDispense(int requested, int inStock) {
        return inStock >= requested ? requested : 0;
    }
}
