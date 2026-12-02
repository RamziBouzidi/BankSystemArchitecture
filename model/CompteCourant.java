package model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Compte bancaire classique, autorise a passer en decouvert dans la limite de 500 EUR.
 */
public class CompteCourant extends Compte {

    public static final BigDecimal DECOUVERT_MAX = new BigDecimal("500.00");

    private final BigDecimal decouvertAutorise;

    public CompteCourant(String numero, BigDecimal solde, Client titulaire) {
        this(numero, solde, titulaire, DECOUVERT_MAX);
    }

    public CompteCourant(String numero, BigDecimal solde, Client titulaire, BigDecimal decouvertAutorise) {
        super(numero, solde, titulaire);
        if (decouvertAutorise == null
                || decouvertAutorise.signum() < 0
                || decouvertAutorise.compareTo(DECOUVERT_MAX) > 0) {
            throw new IllegalArgumentException(
                    "Le decouvert autorise doit etre compris entre 0 et 500 EUR.");
        }
        this.decouvertAutorise = decouvertAutorise.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getTypeCompte() {
        return "COURANT";
    }

    /**
     * Un retrait est possible tant que le solde ne descend pas sous -decouvertAutorise.
     */
    @Override
    public boolean peutRetirer(BigDecimal montant) {
        if (montant == null) {
            return false;
        }
        BigDecimal nouveauSolde = solde.subtract(montant);
        return nouveauSolde.compareTo(decouvertAutorise.negate()) >= 0;
    }

    public BigDecimal getDecouvertAutorise() {
        return decouvertAutorise;
    }
}
