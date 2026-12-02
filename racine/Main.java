package racine;

import exception.CompteIntrouvableException;
import exception.MontantInvalideException;
import exception.SoldeInsuffisantException;
import model.Banque;
import model.Client;
import model.Compte;
import model.CompteCourant;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Scanner;

/**
 * Application console de gestion bancaire.
 */
public class Main {

    private static final Scanner SCANNER = new Scanner(System.in);

    public static void main(String[] args) {
        Banque banque = new Banque("Banque du TP");
        boolean continuer = true;

        System.out.println("==========================================");
        System.out.println("     GESTION BANCAIRE - " + banque.getNom());
        System.out.println("==========================================");

        while (continuer) {
            afficherMenu();
            int choix = lireEntier("Votre choix : ");

            try {
                switch (choix) {
                    case 1 -> ajouterClient(banque);
                    case 2 -> modifierClient(banque);
                    case 3 -> rechercherClient(banque);
                    case 4 -> ouvrirCompteCourant(banque);
                    case 5 -> ouvrirCompteEpargne(banque);
                    case 6 -> deposer(banque);
                    case 7 -> retirer(banque);
                    case 8 -> effectuerVirement(banque);
                    case 9 -> afficherSolde(banque);
                    case 10 -> afficherHistorique(banque);
                    case 11 -> appliquerInterets(banque);
                    case 12 -> fermerCompte(banque);
                    case 13 -> listerBanque(banque);
                    case 0 -> {
                        continuer = false;
                        System.out.println("Au revoir.");
                    }
                    default -> System.out.println("Choix invalide. Veuillez saisir un numero du menu.");
                }
            } catch (CompteIntrouvableException | MontantInvalideException | SoldeInsuffisantException e) {
                System.out.println("Erreur : " + e.getMessage());
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
    }

    private static void afficherMenu() {
        System.out.println();
        System.out.println("--- MENU ---");
        System.out.println(" 1. Ajouter un client");
        System.out.println(" 2. Modifier un client");
        System.out.println(" 3. Rechercher un client");
        System.out.println(" 4. Ouvrir un compte courant");
        System.out.println(" 5. Ouvrir un compte epargne");
        System.out.println(" 6. Deposer de l'argent");
        System.out.println(" 7. Retirer de l'argent");
        System.out.println(" 8. Effectuer un virement");
        System.out.println(" 9. Consulter le solde d'un compte");
        System.out.println("10. Consulter l'historique d'un compte");
        System.out.println("11. Appliquer les interets d'un compte epargne");
        System.out.println("12. Fermer un compte");
        System.out.println("13. Lister les clients et les comptes");
        System.out.println(" 0. Quitter");
    }

    // ------------------------------------------------------------------
    // Actions du menu
    // ------------------------------------------------------------------

    private static void ajouterClient(Banque banque) {
        String identifiant = lireTexte("Identifiant : ");
        String nom = lireTexte("Nom : ");
        String prenom = lireTexte("Prenom : ");

        banque.ajouterClient(new Client(identifiant, nom, prenom));
        System.out.println("Client ajoute avec succes.");
    }

    private static void modifierClient(Banque banque) {
        String identifiant = lireTexte("Identifiant du client a modifier : ");
        String nom = lireTexte("Nouveau nom : ");
        String prenom = lireTexte("Nouveau prenom : ");

        banque.modifierClient(identifiant, nom, prenom);
        System.out.println("Client modifie avec succes.");
    }

    private static void rechercherClient(Banque banque) {
        String identifiant = lireTexte("Identifiant du client : ");
        Client client = banque.rechercherClient(identifiant);

        if (client == null) {
            System.out.println("Aucun client trouve avec l'identifiant " + identifiant + ".");
            return;
        }
        afficherClient(client);
    }

    private static void ouvrirCompteCourant(Banque banque) throws MontantInvalideException {
        Client client = lireClient(banque);
        if (client == null) {
            return;
        }
        BigDecimal soldeInitial = lireMontant("Solde initial (EUR) : ");

        Compte compte = banque.ouvrirCompteCourant(client, soldeInitial);
        System.out.println("Compte courant ouvert : " + compte.getNumero()
                + " (decouvert autorise : " + formaterMontant(compteCourantDecouvert(compte)) + ").");
    }

    private static void ouvrirCompteEpargne(Banque banque) throws MontantInvalideException {
        Client client = lireClient(banque);
        if (client == null) {
            return;
        }
        BigDecimal soldeInitial = lireMontant("Solde initial (EUR) : ");
        BigDecimal taux = lireMontant("Taux d'interet (ex. 0.03 pour 3 %) : ");

        Compte compte = banque.ouvrirCompteEpargne(client, soldeInitial, taux);
        System.out.println("Compte epargne ouvert : " + compte.getNumero() + ".");
    }

    private static void deposer(Banque banque) throws CompteIntrouvableException, MontantInvalideException {
        String numero = lireTexte("Numero du compte : ");
        BigDecimal montant = lireMontant("Montant du depot (EUR) : ");

        banque.deposer(numero, montant);
        System.out.println("Depot effectue.");
        banque.afficherSolde(numero);
    }

    private static void retirer(Banque banque)
            throws CompteIntrouvableException, MontantInvalideException, SoldeInsuffisantException {
        String numero = lireTexte("Numero du compte : ");
        BigDecimal montant = lireMontant("Montant du retrait (EUR) : ");

        banque.retirer(numero, montant);
        System.out.println("Retrait effectue.");
        banque.afficherSolde(numero);
    }

    private static void effectuerVirement(Banque banque)
            throws CompteIntrouvableException, MontantInvalideException, SoldeInsuffisantException {
        String source = lireTexte("Numero du compte source : ");
        String destination = lireTexte("Numero du compte destination : ");
        BigDecimal montant = lireMontant("Montant du virement (EUR) : ");

        banque.effectuerVirement(source, destination, montant);
        System.out.println("Virement effectue.");
        banque.afficherSolde(source);
        banque.afficherSolde(destination);
    }

    private static void afficherSolde(Banque banque) throws CompteIntrouvableException {
        String numero = lireTexte("Numero du compte : ");
        banque.afficherSolde(numero);
    }

    private static void afficherHistorique(Banque banque) throws CompteIntrouvableException {
        String numero = lireTexte("Numero du compte : ");
        banque.afficherHistorique(numero);
    }

    private static void appliquerInterets(Banque banque) throws CompteIntrouvableException {
        String numero = lireTexte("Numero du compte epargne : ");
        banque.appliquerInterets(numero);
        System.out.println("Interets appliques.");
        banque.afficherSolde(numero);
    }

    private static void fermerCompte(Banque banque) throws CompteIntrouvableException {
        String numero = lireTexte("Numero du compte a fermer : ");
        banque.fermerCompte(numero);
        System.out.println("Compte " + numero + " ferme avec succes.");
    }

    private static void listerBanque(Banque banque) {
        List<Client> clients = banque.listerClients();
        List<Compte> comptes = banque.listerComptes();

        System.out.println("Clients (" + clients.size() + ") :");
        if (clients.isEmpty()) {
            System.out.println("  Aucun client.");
        } else {
            for (Client client : clients) {
                afficherClient(client);
            }
        }

        System.out.println("Comptes (" + comptes.size() + ") :");
        if (comptes.isEmpty()) {
            System.out.println("  Aucun compte.");
        } else {
            for (Compte compte : comptes) {
                System.out.printf("  %s (%s) - %s %s - solde : %s%n",
                        compte.getNumero(),
                        compte.getTypeCompte(),
                        compte.getTitulaire().getNom(),
                        compte.getTitulaire().getPrenom(),
                        formaterMontant(compte.getSolde()));
            }
        }
    }

    // ------------------------------------------------------------------
    // Helpers d'affichage et de saisie
    // ------------------------------------------------------------------

    private static void afficherClient(Client client) {
        System.out.println("Client " + client.getIdentifiant() + " : "
                + client.getNom() + " " + client.getPrenom());
        if (client.getComptes().isEmpty()) {
            System.out.println("  Aucun compte.");
            return;
        }
        for (Compte compte : client.getComptes()) {
            System.out.printf("  %s (%s) - solde : %s%n",
                    compte.getNumero(),
                    compte.getTypeCompte(),
                    formaterMontant(compte.getSolde()));
        }
    }

    private static Client lireClient(Banque banque) {
        String identifiant = lireTexte("Identifiant du client : ");
        Client client = banque.rechercherClient(identifiant);
        if (client == null) {
            System.out.println("Aucun client trouve avec l'identifiant " + identifiant + ".");
        }
        return client;
    }

    private static String lireTexte(String message) {
        System.out.print(message);
        return SCANNER.nextLine().trim();
    }

    private static int lireEntier(String message) {
        System.out.print(message);
        String saisie = SCANNER.nextLine().trim();
        try {
            return Integer.parseInt(saisie);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static BigDecimal lireMontant(String message) throws MontantInvalideException {
        System.out.print(message);
        String saisie = SCANNER.nextLine().trim().replace(',', '.');
        try {
            return new BigDecimal(saisie);
        } catch (NumberFormatException e) {
            throw new MontantInvalideException("Montant invalide : " + saisie);
        }
    }

    private static String formaterMontant(BigDecimal montant) {
        return montant.setScale(2, RoundingMode.HALF_UP).toPlainString() + " EUR";
    }

    private static BigDecimal compteCourantDecouvert(Compte compte) {
        return compte instanceof CompteCourant compteCourant
                ? compteCourant.getDecouvertAutorise()
                : BigDecimal.ZERO;
    }
}
