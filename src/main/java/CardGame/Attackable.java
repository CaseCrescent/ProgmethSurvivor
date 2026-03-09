package CardGame;

import character.Character;

/**
 * Interface for objects that are capable of performing an attack.
 * <p>
 * Any class that implements this interface must define the {@link #attack(Character)} method.
 * </p>
 */
public interface Attackable {
    /**
     * Performs an attack against the specified target.
     * @param target The {@link Character} to attack.
     */
    public void attack(Character target);
}
