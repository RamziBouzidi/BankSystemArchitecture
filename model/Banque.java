package model;

import exception.CompteIntrouvableException;
import exception.MontantInvalideException;
import exception.SoldeInsuffisantException;
import interfaces.GestionBanque;
import interfaces.Remunerable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementation de la gestion bancaire.
 *
 * Les clients sont indexes par identifiant et les comptes par numero, ce qui
 * garantit l'unicite des numeros de compte et des identifiants clients.
 */
public class Banque implements GestionBanque {

    private final String nom;
    private final Map<String, Client> clients;
    private final Map<String, Compte> comptes;
    private int compteurComptes;

    public Banque(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de la banque est obligatoire.");
        }
        this.nom = nom;
        this.clients = new LinkedHashMap<>();
        this.comptes = new LinkedHashMap<>();
        this.compteurComptes = 0;
    }

    // ------------------------------------------------------------------
    // Clients
    // ------------------------------------------------------------------

    @Override
    public void ajouterClient(Client client) {
        if (client == null) {
            throw new IllegalArgumentException("Le client est obligatoire.");
        }
        if (clients.containsKey(client.getIdentifiant())) {
            throw new IllegalArgumentException(
                    "Un client avec l'identifiant " + client.getIdentifiant() + " existe deja.");
        }
        clients.put(client.getIdentifiant(), client);
    }

    @Override
    public void modifierClient(String identifiant, String nom, String prenom) {
        Client client = clients.get(identifiant);
        if (client == null) {
            throw new IllegalArgumentException("Aucun client trouve avec l'identifiant " + identifiant + ".");
        }
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du client est obligatoire.");
        }
        if (prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException("Le prenom du client est obligatoire.");
        }
        client.setNom(nom);
        client.setPrenom(prenom);
    }

    @Override
    public Client rechercherClient(String identifiant) {
        return clients.get(identifiant);
    }

    @Override
    public void supprimerClient(String identifiant) {
        Client client = clients.get(identifiant);
        if (client == null) {
            throw new IllegalArgumentException("Aucun client trouve avec l'identifiant " + identifiant + ".");
        }
        if (!client.getComptes().isEmpty()) {
            throw new IllegalStateException(
                    "Impossible de supprimer un client qui possede encore des comptes.");
        }
        clients.remove(identifiant);
    }

    @Override
    public List<Client> listerClients() {
        return List.copyOf(clients.values());
    }

    // ------------------------------------------------------------------
    // Comptes
    // ------------------------------------------------------------------

    @Override
    public Compte ouvrirCompteCourant(Client client, BigDecimal soldeInitial)
            throws MontantInvalideException {
        Client clientEnregistre = verifierClient(client);
        BigDecimal solde = validerSoldeInitial(soldeInitial);

        Compte compte = new CompteCourant(genererNumeroCompte("CC"), solde, clientEnregistre);
        comptes.put(compte.getNumero(), compte);
        clientEnregistre.ajouterCompte(compte);
        return compte;
    }

    @Override
    public Compte ouvrirCompteEpargne(Client client, BigDecimal soldeInitial, BigDecimal tauxInteret)
            throws MontantInvalideException {
        Client clientEnregistre = verifierClient(client);
        BigDecimal solde = validerSoldeInitial(soldeInitial);

        if (tauxInteret == null || tauxInteret.signum() < 0) {
            throw new MontantInvalideException("Le taux d'interet ne peut pas etre negatif.");
        }

        Compte compte = new CompteEpargne(genererNumeroCompte("CE"), solde, clientEnregistre, tauxInteret);
        comptes.put(compte.getNumero(), compte);
        clientEnregistre.ajouterCompte(compte);
        return compte;
    }

    @Override
    public Compte rechercherCompte(String numero) throws CompteIntrouvableException {
        Compte compte = comptes.get(numero);
        if (compte == null) {
            throw new CompteIntrouvableException(
                    "Aucun compte trouve avec le numero " + numero + ".");
        }
        return compte;
    }

    @Override
    public void fermerCompte(String numero) throws CompteIntrouvableException {
        Compte compte = rechercherCompte(numero);
        if (compte.getSolde().signum() != 0) {
            throw new IllegalStateException(
                    "Fermeture impossible : le solde du compte " + numero + " doit etre nul.");
        }
        comptes.remove(numero);
        compte.getTitulaire().retirerCompte(compte);
    }

    @Override
    public List<Compte> listerComptes() {
        return List.copyOf(comptes.values());
    }

    @Override
    public List<Compte> listerComptesClient(String identifiantClient) {
        Client client = clients.get(identifiantClient);
        return client == null ? List.of() : client.getComptes();
    }

    // ------------------------------------------------------------------
    // Operations
    // ------------------------------------------------------------------

    @Override
    public void deposer(String numeroCompte, BigDecimal montant)
            throws CompteIntrouvableException, MontantInvalideException {
        Compte compte = rechercherCompte(numeroCompte);
        compte.deposer(montant);
    }

    @Override
    public void retirer(String numeroCompte, BigDecimal montant)
            throws CompteIntrouvableException, MontantInvalideException, SoldeInsuffisantException {
        Compte compte = rechercherCompte(numeroCompte);
        compte.retirer(montant);
    }

    /**
     * Virement atomique : toutes les verifications sont faites avant la moindre
     * modification des soldes. Une fois les controles passes, le debit et le credit
     * ne peuvent plus echouer.
     */
    @Override
    public void effectuerVirement(String numeroSource, String numeroDestination, BigDecimal montant)
            throws CompteIntrouvableException, MontantInvalideException, SoldeInsuffisantException {
        BigDecimal montantValide = Compte.validerMontant(montant);

        Compte source = rechercherCompte(numeroSource);
        Compte destination = rechercherCompte(numeroDestination);

        if (source.getNumero().equals(destination.getNumero())) {
            throw new MontantInvalideException(
                    "Le compte source et le compte destination doivent etre differents.");
        }
        if (!source.peutRetirer(montantValide)) {
            throw new SoldeInsuffisantException(
                    "Virement impossible : solde insuffisant sur le compte " + numeroSource + ".");
        }

        source.debiter(montantValide, TypeTransaction.VIREMENT,
                "Virement vers le compte " + destination.getNumero());
        destination.crediter(montantValide, TypeTransaction.VIREMENT,
                "Virement depuis le compte " + source.getNumero());
    }

    @Override
    public void appliquerInterets(String numeroCompte) throws CompteIntrouvableException {
        Compte compte = rechercherCompte(numeroCompte);
        if (compte instanceof Remunerable remunerable) {
            remunerable.appliquerInterets();
        } else {
            throw new IllegalArgumentException(
                    "Le compte " + numeroCompte + " ne produit pas d'interets.");
        }
    }

    // ------------------------------------------------------------------
    // Consultation
    // ------------------------------------------------------------------

    @Override
    public BigDecimal consulterSolde(String numeroCompte) throws CompteIntrouvableException {
        return rechercherCompte(numeroCompte).getSolde();
    }

    @Override
    public List<Transaction> listerTransactions(String numeroCompte) throws CompteIntrouvableException {
        return rechercherCompte(numeroCompte).getTransactions();
    }

    @Override
    public void afficherSolde(String numeroCompte) throws CompteIntrouvableException {
        Compte compte = rechercherCompte(numeroCompte);
        System.out.println("Compte " + compte.getNumero()
                + " (" + compte.getTypeCompte() + ") - "
                + compte.getTitulaire().getNom() + " " + compte.getTitulaire().getPrenom());
        System.out.println("Solde : " + formaterMontant(compte.getSolde()));
    }

    @Override
    public void afficherHistorique(String numeroCompte) throws CompteIntrouvableException {
        Compte compte = rechercherCompte(numeroCompte);
        List<Transaction> transactions = compte.getTransactions();

        System.out.println("Historique du compte " + numeroCompte + " :");
        if (transactions.isEmpty()) {
            System.out.println("  Aucune transaction enregistree.");
            return;
        }
        for (Transaction transaction : transactions) {
            System.out.printf("  %-10s %14s   %s   %s%n",
                    transaction.getType(),
                    formaterMontant(transaction.getMontant()),
                    transaction.getDateFormatee(),
                    transaction.getDescription());
        }
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private Client verifierClient(Client client) {
        if (client == null) {
            throw new IllegalArgumentException("Le client est obligatoire.");
        }
        Client clientEnregistre = clients.get(client.getIdentifiant());
        if (clientEnregistre == null) {
            throw new IllegalArgumentException(
                    "Le client " + client.getIdentifiant() + " n'est pas enregistre dans la banque.");
        }
        return clientEnregistre;
    }

    private BigDecimal validerSoldeInitial(BigDecimal soldeInitial) throws MontantInvalideException {
        if (soldeInitial == null || soldeInitial.signum() < 0) {
            throw new MontantInvalideException("Le solde initial ne peut pas etre negatif.");
        }
        return soldeInitial.setScale(2, RoundingMode.HALF_UP);
    }

    private String genererNumeroCompte(String prefixe) {
        compteurComptes++;
        return String.format("%s-%05d", prefixe, compteurComptes);
    }

    private static String formaterMontant(BigDecimal montant) {
        return montant.setScale(2, RoundingMode.HALF_UP).toPlainString() + " EUR";
    }

    public String getNom() {
        return nom;
    }
}
