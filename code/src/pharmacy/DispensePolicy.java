package pharmacy;

/** Strategy pattern: decides how many units may be dispensed. */
public abstract class DispensePolicy {
    /** @param requested units still needed, @param inStock units on the shelf. */
    public abstract int amountToDispense(int requested, int inStock);
}
