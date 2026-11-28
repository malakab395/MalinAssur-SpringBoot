package fr.cytech.malinassur.dto;

import java.math.BigDecimal;

/**
 * Point de statistique prêt pour l'affichage dans les vues JSP
 * (répartitions par type ou évolutions mensuelles).
 */
public class StatPoint {

    private final String label;
    private final long count;
    private final BigDecimal amount;
    private final int percent;

    public StatPoint(String label, long count, BigDecimal amount, int percent) {
        this.label = label;
        this.count = count;
        this.amount = amount != null ? amount : BigDecimal.ZERO;
        this.percent = percent;
    }

    public String getLabel() {
        return label;
    }

    public long getCount() {
        return count;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public int getPercent() {
        return percent;
    }
}
