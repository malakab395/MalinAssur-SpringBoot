package fr.cytech.malinassur.dao;

import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.hibernate.Session;

import fr.cytech.malinassur.model.ClaimStatus;
import fr.cytech.malinassur.model.ContractStatus;
import fr.cytech.malinassur.model.PaymentStatus;
import fr.cytech.malinassur.model.UserRole;
import fr.cytech.malinassur.util.HibernateUtil;

/**
 * DAO dédié aux requêtes d'agrégation (COUNT, SUM, GROUP BY) pour les statistiques.
 * Toutes les opérations sont strictement en lecture seule.
 */
@Repository
public class StatisticsDao {

    private <R> R read(Function<Session, R> work) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            session.setDefaultReadOnly(true);
            return work.apply(session);
        }
    }

    // =====================================================================
    // STATISTIQUES CLIENTS
    // =====================================================================

    public long countClients() {
        return read(s -> s.createQuery(
                        "SELECT COUNT(u) FROM AppUser u WHERE u.role = :role", Long.class)
                .setParameter("role", UserRole.CLIENT)
                .uniqueResult());
    }

    public long countNewClientsBetween(OffsetDateTime startInclusive, OffsetDateTime endExclusive) {
        return read(s -> s.createQuery(
                        "SELECT COUNT(u) FROM AppUser u WHERE u.role = :role "
                                + "AND u.createdAt >= :start AND u.createdAt < :end", Long.class)
                .setParameter("role", UserRole.CLIENT)
                .setParameter("start", startInclusive)
                .setParameter("end", endExclusive)
                .uniqueResult());
    }

    /**
     * Compte le nombre de clients distincts par type d'assurance
     * (un client ayant plusieurs contrats du même type n'est compté qu'une fois).
     */
    public Map<String, Long> countDistinctClientsByInsuranceType() {
        return read(s -> {
            List<Object[]> rows = s.createQuery(
                            "SELECT t.name, COUNT(DISTINCT c.clientId) "
                                    + "FROM Contract c JOIN c.insuranceType t "
                                    + "GROUP BY t.id, t.name "
                                    + "ORDER BY COUNT(DISTINCT c.clientId) DESC, t.name ASC",
                            Object[].class)
                    .getResultList();
            Map<String, Long> result = new LinkedHashMap<>();
            for (Object[] row : rows) {
                result.put((String) row[0], ((Number) row[1]).longValue());
            }
            return result;
        });
    }

    // =====================================================================
    // STATISTIQUES CONTRATS
    // =====================================================================

    /** Contrats actifs : statut ACTIF et date de fin non dépassée. */
    public long countActiveContracts(LocalDate today) {
        return read(s -> s.createQuery(
                        "SELECT COUNT(c) FROM Contract c "
                                + "WHERE c.status = :actif AND c.endDate >= :today", Long.class)
                .setParameter("actif", ContractStatus.ACTIF)
                .setParameter("today", today)
                .uniqueResult());
    }

    /**
     * Contrats expirés : statut EXPIRE en base ou statut ACTIF dont la date de fin est dépassée,
     * sans modifier la base de données.
     */
    public long countExpiredContracts(LocalDate today) {
        return read(s -> s.createQuery(
                        "SELECT COUNT(c) FROM Contract c "
                                + "WHERE c.status = :expire OR (c.status = :actif AND c.endDate < :today)",
                        Long.class)
                .setParameter("expire", ContractStatus.EXPIRE)
                .setParameter("actif", ContractStatus.ACTIF)
                .setParameter("today", today)
                .uniqueResult());
    }

    public long countTerminatedContracts() {
        return read(s -> s.createQuery(
                        "SELECT COUNT(c) FROM Contract c WHERE c.status = :resilie", Long.class)
                .setParameter("resilie", ContractStatus.RESILIE)
                .uniqueResult());
    }

    public Map<String, Long> countContractsByInsuranceType() {
        return read(s -> {
            List<Object[]> rows = s.createQuery(
                            "SELECT t.name, COUNT(c) "
                                    + "FROM Contract c JOIN c.insuranceType t "
                                    + "GROUP BY t.id, t.name "
                                    + "ORDER BY COUNT(c) DESC, t.name ASC",
                            Object[].class)
                    .getResultList();
            Map<String, Long> result = new LinkedHashMap<>();
            for (Object[] row : rows) {
                result.put((String) row[0], ((Number) row[1]).longValue());
            }
            return result;
        });
    }

    public Map<YearMonth, Long> countMonthlyCreatedContracts(OffsetDateTime startInclusive, OffsetDateTime endExclusive) {
        return read(s -> {
            List<Object[]> rows = s.createQuery(
                            "SELECT YEAR(c.createdAt), MONTH(c.createdAt), COUNT(c) "
                                    + "FROM Contract c "
                                    + "WHERE c.createdAt >= :start AND c.createdAt < :end "
                                    + "GROUP BY YEAR(c.createdAt), MONTH(c.createdAt) "
                                    + "ORDER BY YEAR(c.createdAt) ASC, MONTH(c.createdAt) ASC",
                            Object[].class)
                    .setParameter("start", startInclusive)
                    .setParameter("end", endExclusive)
                    .getResultList();
            Map<YearMonth, Long> result = new LinkedHashMap<>();
            for (Object[] row : rows) {
                int year = ((Number) row[0]).intValue();
                int month = ((Number) row[1]).intValue();
                long count = ((Number) row[2]).longValue();
                result.put(YearMonth.of(year, month), count);
            }
            return result;
        });
    }

    // =====================================================================
    // STATISTIQUES FINANCIÈRES & INDICATEURS SINISTRES / PAIEMENTS
    // =====================================================================

    /** Chiffre d'affaires encaissé : somme des paiements ayant le statut EFFECTUE. */
    public BigDecimal sumCollectedRevenue() {
        return read(s -> {
            BigDecimal sum = s.createQuery(
                            "SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.status = :status",
                            BigDecimal.class)
                    .setParameter("status", PaymentStatus.EFFECTUE)
                    .uniqueResult();
            return sum != null ? sum : BigDecimal.ZERO;
        });
    }

    /** Montant total des primes annuelles des contrats actuellement actifs. */
    public BigDecimal sumActiveContractsPremium(LocalDate today) {
        return read(s -> {
            BigDecimal sum = s.createQuery(
                            "SELECT COALESCE(SUM(c.premiumAmount), 0) FROM Contract c "
                                    + "WHERE c.status = :actif AND c.endDate >= :today",
                            BigDecimal.class)
                    .setParameter("actif", ContractStatus.ACTIF)
                    .setParameter("today", today)
                    .uniqueResult();
            return sum != null ? sum : BigDecimal.ZERO;
        });
    }

    /** Montant total des indemnisations des sinistres au statut INDEMNISE. */
    public BigDecimal sumIndemnitiesPaid() {
        return read(s -> {
            BigDecimal sum = s.createQuery(
                            "SELECT COALESCE(SUM(c.indemnityAmount), 0) FROM Claim c WHERE c.status = :status",
                            BigDecimal.class)
                    .setParameter("status", ClaimStatus.INDEMNISE)
                    .uniqueResult();
            return sum != null ? sum : BigDecimal.ZERO;
        });
    }

    /** Évolution mensuelle des paiements encaissés (statut EFFECTUE). */
    public Map<YearMonth, BigDecimal> sumMonthlyCollectedRevenue(LocalDateTime startInclusive, LocalDateTime endExclusive) {
        return read(s -> {
            List<Object[]> rows = s.createQuery(
                            "SELECT YEAR(COALESCE(p.paymentDate, p.createdAt)), "
                                    + "MONTH(COALESCE(p.paymentDate, p.createdAt)), "
                                    + "COALESCE(SUM(p.amount), 0) "
                                    + "FROM Payment p "
                                    + "WHERE p.status = :status "
                                    + "AND COALESCE(p.paymentDate, p.createdAt) >= :start "
                                    + "AND COALESCE(p.paymentDate, p.createdAt) < :end "
                                    + "GROUP BY YEAR(COALESCE(p.paymentDate, p.createdAt)), "
                                    + "MONTH(COALESCE(p.paymentDate, p.createdAt)) "
                                    + "ORDER BY YEAR(COALESCE(p.paymentDate, p.createdAt)) ASC, "
                                    + "MONTH(COALESCE(p.paymentDate, p.createdAt)) ASC",
                            Object[].class)
                    .setParameter("status", PaymentStatus.EFFECTUE)
                    .setParameter("start", startInclusive)
                    .setParameter("end", endExclusive)
                    .getResultList();
            Map<YearMonth, BigDecimal> result = new LinkedHashMap<>();
            for (Object[] row : rows) {
                int year = ((Number) row[0]).intValue();
                int month = ((Number) row[1]).intValue();
                BigDecimal total = row[2] != null ? (BigDecimal) row[2] : BigDecimal.ZERO;
                result.put(YearMonth.of(year, month), total);
            }
            return result;
        });
    }

    public long countTotalClaims() {
        return read(s -> s.createQuery("SELECT COUNT(c) FROM Claim c", Long.class).uniqueResult());
    }

    /** Sinistres en attente de traitement (DECLARE ou EN_ANALYSE). */
    public long countPendingClaims() {
        return read(s -> s.createQuery(
                        "SELECT COUNT(c) FROM Claim c WHERE c.status IN (:pending)", Long.class)
                .setParameterList("pending", List.of(ClaimStatus.DECLARE, ClaimStatus.EN_ANALYSE))
                .uniqueResult());
    }

    public long countPendingPayments() {
        return read(s -> s.createQuery(
                        "SELECT COUNT(p) FROM Payment p WHERE p.status = :status", Long.class)
                .setParameter("status", PaymentStatus.EN_ATTENTE)
                .uniqueResult());
    }
}
