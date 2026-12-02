package interfaces;

import java.math.BigDecimal;

/**
 * Contrat des comptes qui produisent des interets.
 */
public interface Remunerable {

    /** Calcule les interets sans modifier le solde. */
    BigDecimal calculerInterets();

    /** Applique les interets au solde du compte. */
    void appliquerInterets();
}
