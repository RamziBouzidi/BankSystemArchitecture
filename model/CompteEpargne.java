package model;

import java.math.BigDecimal;
import java.math.RoundingMode;

import interfaces.Remunerable;

/**
 * Compte d'epargne : le solde ne peut jamais devenir negatif et le compte produit des interets.
 */
public class CompteEpargne extends Compte implements Remunerable {

    private final BigDecimal tauxInteret;

    public CompteEpargne(String numero, BigDecimal solde, Client titulaire, BigDecimal tauxInteret) {
        super(numero, solde, titulaire);
        if (tauxInteret == null || tauxInteret.signum() < 0) {
            throw new IllegalArgumentException("Le taux d'interet ne peut pas etre negatif.");
        }
        this.tauxInteret = tauxInteret;
    }

    @Override
    public String getTypeCompte() {
        return "EPARGNE";
    }

    /**
     * Un compte d'epargne ne peut pas avoir un solde negatif.
     */
    @Override
    public boolean peutRetirer(BigDecimal montant) {
        if (montant == null) {
            return false;
        }
        return solde.compareTo(montant) >= 0;
    }

    @Override
    public BigDecimal calculerInterets() {
        return solde.multiply(tauxInteret).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public void appliquerInterets() {
        BigDecimal interets = calculerInterets();
        if (interets.signum() > 0) {
            crediter(interets, TypeTransaction.INTERETS, "Interets crediteurs");
        }
    }

    public BigDecimal getTauxInteret() {
        return tauxInteret;
    }
}
