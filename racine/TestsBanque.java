package racine;

import exception.CompteIntrouvableException;
import exception.MontantInvalideException;
import exception.SoldeInsuffisantException;
import model.Banque;
import model.Client;
import model.Compte;
import model.CompteCourant;
import model.Transaction;
import model.TypeTransaction;

import java.math.BigDecimal;

/**
 * Verifications automatiques des regles de gestion du TP.
 *
 * Cette classe n'est pas necessaire au fonctionnement de l'application :
 * elle sert uniquement a produire les resultats de test demandes.
 */
public class TestsBanque {

    private static int passed;
    private static int failed;

    public static void main(String[] args) throws Exception {
        Banque banque = new Banque("Banque Test");
        Client alice = new Client("C1", "Alice", "Martin");
        banque.ajouterClient(alice);

        // 1. Depot de 200 EUR sur un compte vide
        Compte c1 = banque.ouvrirCompteCourant(alice, BigDecimal.ZERO);
        banque.deposer(c1.getNumero(), new BigDecimal("200"));
        verifier("Depot 200 sur compte vide", banque.consulterSolde(c1.getNumero()), "200");

        // 2. Depot de -50 EUR
        try {
            banque.deposer(c1.getNumero(), new BigDecimal("-50"));
            echec("Depot -50 doit lever MontantInvalideException");
        } catch (MontantInvalideException e) {
            reussite("Depot -50 refuse");
        }

        // 3. Retrait de 600 EUR sur un compte courant a 100 EUR
        Compte c2 = banque.ouvrirCompteCourant(alice, new BigDecimal("100"));
        banque.retirer(c2.getNumero(), new BigDecimal("600"));
        verifier("Retrait 600 sur courant a 100", banque.consulterSolde(c2.getNumero()), "-500");

        // 4. Retrait de 300 EUR sur une epargne a 200 EUR
        Compte e1 = banque.ouvrirCompteEpargne(alice, new BigDecimal("200"), new BigDecimal("0.03"));
        try {
            banque.retirer(e1.getNumero(), new BigDecimal("300"));
            echec("Retrait 300 sur epargne a 200 doit lever SoldeInsuffisantException");
        } catch (SoldeInsuffisantException e) {
            verifier("Retrait 300 sur epargne a 200 refuse", banque.consulterSolde(e1.getNumero()), "200");
        }

        // 5. Virement vers un compte inexistant
        BigDecimal soldeAvant = banque.consulterSolde(c2.getNumero());
        try {
            banque.effectuerVirement(c2.getNumero(), "INEXISTANT", new BigDecimal("10"));
            echec("Virement vers compte inexistant doit lever CompteIntrouvableException");
        } catch (CompteIntrouvableException e) {
            verifier("Virement vers compte inexistant refuse, solde inchange",
                    banque.consulterSolde(c2.getNumero()), soldeAvant.toPlainString());
        }

        // 6. Fermeture d'un compte au solde non nul
        try {
            banque.fermerCompte(c2.getNumero());
            echec("Fermeture d'un compte non nul doit etre refusee");
        } catch (IllegalStateException e) {
            reussite("Fermeture d'un compte non nul refusee");
        }

        // 7. Interets de l'epargne
        banque.appliquerInterets(e1.getNumero());
        verifier("Application des interets (3 % de 200)", banque.consulterSolde(e1.getNumero()), "206");
        Transaction derniere = banque.listerTransactions(e1.getNumero())
                .get(banque.listerTransactions(e1.getNumero()).size() - 1);
        verifier("Derniere transaction = INTERETS", derniere.getType() == TypeTransaction.INTERETS);

        // 8. Virement entre deux comptes
        banque.effectuerVirement(c1.getNumero(), e1.getNumero(), new BigDecimal("50"));
        verifier("Virement : solde source", banque.consulterSolde(c1.getNumero()), "150");
        verifier("Virement : solde destination", banque.consulterSolde(e1.getNumero()), "256");

        // 9. Decouvert superieur a 500 EUR refuse
        try {
            new CompteCourant("CC-TEST", BigDecimal.ZERO, alice, new BigDecimal("501"));
            echec("Un decouvert de 501 EUR doit etre refuse");
        } catch (IllegalArgumentException e) {
            reussite("Decouvert superieur a 500 EUR refuse");
        }

        // 10. Fermeture d'un compte a solde nul
        Compte vide = banque.ouvrirCompteCourant(alice, BigDecimal.ZERO);
        banque.fermerCompte(vide.getNumero());
        verifier("Fermeture d'un compte a solde nul", !banque.listerComptes().contains(vide));

        // 11. Unicite des numeros de compte
        boolean uniques = banque.listerComptes().stream()
                .map(Compte::getNumero)
                .distinct()
                .count() == banque.listerComptes().size();
        verifier("Numeros de compte uniques", uniques);

        System.out.println();
        System.out.println(passed + " test(s) reussi(s), " + failed + " echec(s).");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void verifier(String nom, BigDecimal reel, String attendu) {
        if (reel.compareTo(new BigDecimal(attendu)) == 0) {
            reussite(nom + " -> " + reel.toPlainString());
        } else {
            echec(nom + " : attendu " + attendu + ", obtenu " + reel.toPlainString());
        }
    }

    private static void verifier(String nom, boolean condition) {
        if (condition) {
            reussite(nom);
        } else {
            echec(nom);
        }
    }

    private static void reussite(String nom) {
        passed++;
        System.out.println("[OK]   " + nom);
    }

    private static void echec(String nom) {
        failed++;
        System.out.println("[FAIL] " + nom);
    }
}
