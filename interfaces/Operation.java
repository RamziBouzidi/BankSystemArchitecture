package interfaces;

import exception.MontantInvalideException;
import exception.SoldeInsuffisantException;

import java.math.BigDecimal;

/**
 * Contrat commun aux comptes bancaires pour les operations de credit et de debit.
 */
public interface Operation {

    /** Credite le compte du montant indique. */
    void deposer(BigDecimal montant) throws MontantInvalideException;

    /** Debite le compte du montant indique. */
    void retirer(BigDecimal montant) throws MontantInvalideException, SoldeInsuffisantException;
}
