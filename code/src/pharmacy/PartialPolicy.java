package pharmacy;

/** Dispenses whatever is available, up to the requested amount. */
public class PartialPolicy extends DispensePolicy {
    @Override
    public int amountToDispense(int requested, int inStock) {
        return Math.min(requested, inStock);
    }
}
