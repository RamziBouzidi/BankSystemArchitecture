package interfaces;

import exception.CompteIntrouvableException;
import exception.MontantInvalideException;
import exception.SoldeInsuffisantException;
import model.Client;
import model.Compte;
import model.Transaction;

import java.math.BigDecimal;
import java.util.List;

/**
 * Contrat de gestion des clients, des comptes et des operations d'une banque.
 */
public interface GestionBanque {

    // --- Clients ---

    void ajouterClient(Client client);

    void modifierClient(String identifiant, String nom, String prenom);

    Client rechercherClient(String identifiant);

    void supprimerClient(String identifiant);

    List<Client> listerClients();

    // --- Comptes ---

    Compte ouvrirCompteCourant(Client client, BigDecimal soldeInitial)
            throws MontantInvalideException;

    Compte ouvrirCompteEpargne(Client client, BigDecimal soldeInitial, BigDecimal tauxInteret)
            throws MontantInvalideException;

    Compte rechercherCompte(String numero) throws CompteIntrouvableException;

    void fermerCompte(String numero) throws CompteIntrouvableException;

    List<Compte> listerComptes();

    List<Compte> listerComptesClient(String identifiantClient);

    // --- Operations ---

    void deposer(String numeroCompte, BigDecimal montant)
            throws CompteIntrouvableException, MontantInvalideException;

    void retirer(String numeroCompte, BigDecimal montant)
            throws CompteIntrouvableException, MontantInvalideException, SoldeInsuffisantException;

    void effectuerVirement(String numeroSource, String numeroDestination, BigDecimal montant)
            throws CompteIntrouvableException, MontantInvalideException, SoldeInsuffisantException;

    void appliquerInterets(String numeroCompte) throws CompteIntrouvableException;

    // --- Consultation ---

    BigDecimal consulterSolde(String numeroCompte) throws CompteIntrouvableException;

    List<Transaction> listerTransactions(String numeroCompte) throws CompteIntrouvableException;

    void afficherSolde(String numeroCompte) throws CompteIntrouvableException;

    void afficherHistorique(String numeroCompte) throws CompteIntrouvableException;
}
