package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import exception.MontantInvalideException;
import exception.SoldeInsuffisantException;
import interfaces.Operation;

/**
 * Classe abstraite representant un compte bancaire.
 *
 * Elle porte les regles communes (montant positif, historique, solde) et laisse
 * a chaque sous-classe le soin de definir sa propre regle de retrait.
 */
public abstract class Compte implements Operation {

    protected final String numero;
    protected BigDecimal solde;
    protected final Client titulaire;
    private final LocalDate dateOuverture;
    private final List<Transaction> transactions;

    protected Compte(String numero, BigDecimal solde, Client titulaire) {
        if (numero == null || numero.isBlank()) {
            throw new IllegalArgumentException("Le numero du compte est obligatoire.");
        }
        if (titulaire == null) {
            throw new IllegalArgumentException("Le titulaire du compte est obligatoire.");
        }
        if (solde == null || solde.signum() < 0) {
            throw new IllegalArgumentException("Le solde initial ne peut pas etre negatif.");
        }
        this.numero = numero;
        this.solde = solde.setScale(2, RoundingMode.HALF_UP);
        this.titulaire = titulaire;
        this.dateOuverture = LocalDate.now();
        this.transactions = new ArrayList<>();
        if (this.solde.signum() > 0) {
            enregistrerTransaction(new Transaction(
                    TypeTransaction.DEPOT, this.solde, "Solde initial"));
        }
    }

    /** Retourne le type lisible du compte (COURANT, EPARGNE...). */
    public abstract String getTypeCompte();

    /** Indique si le compte peut supporter un retrait de ce montant. */
    public abstract boolean peutRetirer(BigDecimal montant);

    @Override
    public void deposer(BigDecimal montant) throws MontantInvalideException {
        BigDecimal montantValide = validerMontant(montant);
        crediter(montantValide, TypeTransaction.DEPOT, "Depot");
    }

    @Override
    public void retirer(BigDecimal montant) throws MontantInvalideException, SoldeInsuffisantException {
        BigDecimal montantValide = validerMontant(montant);
        if (!peutRetirer(montantValide)) {
            throw new SoldeInsuffisantException(
                    "Retrait impossible : solde insuffisant sur le compte " + numero + ".");
        }
        debiter(montantValide, TypeTransaction.RETRAIT, "Retrait");
    }

    /**
     * Valide qu'un montant d'operation est strictement positif et le normalise
     * a deux decimales. Visible au niveau du package pour que Banque puisse
     * valider avant un virement.
     */
    static BigDecimal validerMontant(BigDecimal montant) throws MontantInvalideException {
        if (montant == null || montant.signum() <= 0) {
            throw new MontantInvalideException("Le montant doit etre strictement positif.");
        }
        BigDecimal montantArrondi = montant.setScale(2, RoundingMode.HALF_UP);
        if (montantArrondi.signum() <= 0) {
            throw new MontantInvalideException("Le montant doit etre strictement positif.");
        }
        return montantArrondi;
    }

    /**
     * Credite le compte et enregistre l'operation dans l'historique.
     * Methode interne au package : les operations publiques passent par {@link #deposer}.
     */
    void crediter(BigDecimal montant, TypeTransaction type, String description) {
        BigDecimal montantArrondi = montant.setScale(2, RoundingMode.HALF_UP);
        solde = solde.add(montantArrondi).setScale(2, RoundingMode.HALF_UP);
        enregistrerTransaction(new Transaction(type, montantArrondi, description));
    }

    /**
     * Debite le compte et enregistre l'operation dans l'historique.
     * La verification du solde doit avoir ete faite avant l'appel.
     */
    void debiter(BigDecimal montant, TypeTransaction type, String description) {
        BigDecimal montantArrondi = montant.setScale(2, RoundingMode.HALF_UP);
        solde = solde.subtract(montantArrondi).setScale(2, RoundingMode.HALF_UP);
        enregistrerTransaction(new Transaction(type, montantArrondi, description));
    }

    private void enregistrerTransaction(Transaction transaction) {
        transactions.add(transaction);
    }

    public String getNumero() {
        return numero;
    }

    public BigDecimal getSolde() {
        return solde;
    }

    public Client getTitulaire() {
        return titulaire;
    }

    public LocalDate getDateOuverture() {
        return dateOuverture;
    }

    /** Retourne une vue non modifiable de l'historique. */
    public List<Transaction> getTransactions() {
        return List.copyOf(transactions);
    }
}
