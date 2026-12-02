package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represente une operation financiere enregistree dans l'historique d'un compte.
 */
public class Transaction {

    private static final DateTimeFormatter FORMAT_DATE =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final TypeTransaction type;
    private final BigDecimal montant;
    private final LocalDateTime date;
    private final String description;

    public Transaction(TypeTransaction type, BigDecimal montant, String description) {
        this(type, montant, LocalDateTime.now(), description);
    }

    public Transaction(TypeTransaction type, BigDecimal montant,
                       LocalDateTime date, String description) {
        if (type == null) {
            throw new IllegalArgumentException("Le type de transaction est obligatoire.");
        }
        if (montant == null) {
            throw new IllegalArgumentException("Le montant de la transaction est obligatoire.");
        }
        if (date == null) {
            throw new IllegalArgumentException("La date de la transaction est obligatoire.");
        }
        this.type = type;
        this.montant = montant;
        this.date = date;
        this.description = description == null ? "" : description;
    }

    public TypeTransaction getType() {
        return type;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }

    public String getDateFormatee() {
        return date.format(FORMAT_DATE);
    }
}
