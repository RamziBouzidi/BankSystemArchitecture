package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represente un client de la banque.
 */
public class Client {

    private final String identifiant;
    private String nom;
    private String prenom;
    private final List<Compte> comptes;

    public Client(String identifiant, String nom, String prenom) {
        if (identifiant == null || identifiant.isBlank()) {
            throw new IllegalArgumentException("L'identifiant du client est obligatoire.");
        }
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du client est obligatoire.");
        }
        if (prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException("Le prenom du client est obligatoire.");
        }
        this.identifiant = identifiant;
        this.nom = nom;
        this.prenom = prenom;
        this.comptes = new ArrayList<>();
    }

    public void ajouterCompte(Compte compte) {
        if (compte != null && !comptes.contains(compte)) {
            comptes.add(compte);
        }
    }

    public void retirerCompte(Compte compte) {
        comptes.remove(compte);
    }

    public String getIdentifiant() {
        return identifiant;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du client est obligatoire.");
        }
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        if (prenom == null || prenom.isBlank()) {
            throw new IllegalArgumentException("Le prenom du client est obligatoire.");
        }
        this.prenom = prenom;
    }

    public List<Compte> getComptes() {
        return List.copyOf(comptes);
    }
}
