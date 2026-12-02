# TP Java - Application back-end de gestion bancaire

Application console Java 17+ (sans framework) qui gere les clients, leurs comptes
et les operations bancaires. Tous les montants sont manipules avec `BigDecimal`.

## Structure

```
src/
├── racine/
│   ├── Main.java              # menu console
│   └── TestsBanque.java       # verification automatique des regles
├── interfaces/
│   ├── Operation.java         # deposer / retirer
│   ├── Remunerable.java       # calculerInterets / appliquerInterets
│   └── GestionBanque.java     # contrat de la banque
├── model/
│   ├── Client.java
│   ├── Banque.java
│   ├── Compte.java            # classe abstraite
│   ├── CompteCourant.java
│   ├── CompteEpargne.java
│   ├── Transaction.java
│   └── TypeTransaction.java
└── exception/
    ├── SoldeInsuffisantException.java
    ├── CompteIntrouvableException.java
    └── MontantInvalideException.java
```

## Compilation et execution

Sous PowerShell, depuis le dossier `src` :

```powershell
javac --release 17 -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java).FullName
java -cp out racine.Main
```

Pour lancer les tests automatises :

```powershell
java -cp out racine.TestsBanque
```

## Regles de gestion implementees

| Regle | Implementation |
|---|---|
| Plusieurs comptes par client | `Client` contient une `List<Compte>` |
| Numero de compte unique | numeros generes par `Banque` et stockes dans une `Map` |
| Montant strictement positif | `MontantInvalideException` dans `Compte.validerMontant` |
| Decouvert courant limite a 500 EUR | `CompteCourant.DECOUVERT_MAX` |
| Epargne jamais negative | `CompteEpargne.peutRetirer` |
| Virement atomique | validations completes avant debit et credit |
| Fermeture seulement si solde nul | controle dans `Banque.fermerCompte` |
| Historique des operations | chaque operation reussie ajoute une `Transaction` |
| Interets de l'epargne | `CompteEpargne implements Remunerable` |

## Resultats des tests

| Test | Resultat |
|---|---|
| Deposer 200 EUR sur un compte vide | solde de 200,00 EUR |
| Deposer -50 EUR | `MontantInvalideException` |
| Retirer 600 EUR d'un compte courant a 100 EUR | accepte, solde de -500,00 EUR |
| Retirer 300 EUR d'une epargne a 200 EUR | `SoldeInsuffisantException` |
| Virer vers un compte inexistant | `CompteIntrouvableException`, soldes inchanges |
| Fermer un compte au solde non nul | refus avec message |
| Appliquer les interets | 3 % de 200 EUR = 6 EUR |
| Virement entre comptes | soldes source et destination corrects |
| Decouvert superieur a 500 EUR | refuse a la construction |
| Fermer un compte a solde nul | accepte |
| Unicite des numeros de compte | verifiee |

Resultat de l'execution : **13 tests reussis, 0 echec**.

## Diagramme de classes

```mermaid
classDiagram
    class Operation {
        <<interface>>
        +deposer(BigDecimal montant)
        +retirer(BigDecimal montant)
    }

    class Remunerable {
        <<interface>>
        +calculerInterets() BigDecimal
        +appliquerInterets()
    }

    class GestionBanque {
        <<interface>>
        +ajouterClient(Client client)
        +modifierClient(String id, String nom, String prenom)
        +rechercherClient(String id) Client
        +ouvrirCompteCourant(Client, BigDecimal) Compte
        +ouvrirCompteEpargne(Client, BigDecimal, BigDecimal) Compte
        +fermerCompte(String numero)
        +deposer(String numero, BigDecimal montant)
        +retirer(String numero, BigDecimal montant)
        +effectuerVirement(String source, String destination, BigDecimal montant)
        +afficherSolde(String numero)
        +afficherHistorique(String numero)
    }

    class Client {
        -String identifiant
        -String nom
        -String prenom
        -List~Compte~ comptes
    }

    class Banque {
        -String nom
        -Map~String, Client~ clients
        -Map~String, Compte~ comptes
    }

    class Compte {
        <<abstract>>
        #String numero
        #BigDecimal solde
        #Client titulaire
        -List~Transaction~ transactions
        +deposer(BigDecimal montant)
        +retirer(BigDecimal montant)
        +peutRetirer(BigDecimal montant)*
    }

    class CompteCourant {
        -BigDecimal decouvertAutorise
        +peutRetirer(BigDecimal montant)
    }

    class CompteEpargne {
        -BigDecimal tauxInteret
        +calculerInterets() BigDecimal
        +appliquerInterets()
        +peutRetirer(BigDecimal montant)
    }

    class Transaction {
        -TypeTransaction type
        -BigDecimal montant
        -LocalDateTime date
        -String description
    }

    class TypeTransaction {
        <<enumeration>>
        DEPOT
        RETRAIT
        VIREMENT
        INTERETS
    }

    Operation <|.. Compte
    Remunerable <|.. CompteEpargne
    GestionBanque <|.. Banque
    Compte <|-- CompteCourant
    Compte <|-- CompteEpargne
    Client "1" o-- "*" Compte
    Banque "1" o-- "*" Client
    Banque "1" o-- "*" Compte
    Compte "1" *-- "*" Transaction
    Transaction "*" --> "1" TypeTransaction
```

## Questions de reflexion

### 1. Pourquoi la classe `Compte` est-elle abstraite ?

Parce qu'un compte generique ne possede pas de regle de retrait unique : un compte
courant autorise un decouvert limite alors qu'une epargne refuse tout solde negatif.
`Compte` factorise l'etat et les traitements communs (numero, solde, historique,
validation des montants) et impose aux sous-classes de definir `peutRetirer` et
`getTypeCompte`. Cela rend le code polymorphe et empeche l'instanciation d'un compte
sans regle metier.

### 2. Pourquoi eviter `double` pour les montants ?

`double` utilise une representation binaire approximative : certains nombres
decimaux, comme `0.10`, ne sont pas representables exactement. Les calculs repetes
accumulent des erreurs d'arrondi, inacceptables pour des soldes bancaires.
`BigDecimal` offre une precision decimale arbitraire et un controle explicite de
l'arrondi (`setScale(2, RoundingMode.HALF_UP)`).

### 3. Comment garantir qu'un virement n'est jamais execute a moitie ?

Toutes les verifications sont effectuees avant la moindre mutation : montant
strictement positif, compte source existant, compte destination existant, comptes
differents, et solde source suffisant (regle du compte courant ou de l'epargne).
Une fois ces controles passes, le debit et le credit ne peuvent plus echouer. Pour
une version persistee en base, il faudrait en plus entourer les deux ecritures d'une
transaction JDBC (`setAutoCommit(false)`, `commit`, `rollback` en cas d'erreur).
