package fr.cytech.malinassur.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import fr.cytech.malinassur.dao.StatisticsDao;
import fr.cytech.malinassur.dto.StatPoint;

/**
 * Service centralisant le calcul et la préparation des statistiques
 * à partir des données PostgreSQL (strictement en lecture seule).
 */
@Service
public class StatisticsService {

    @org.springframework.beans.factory.annotation.Autowired
    public StatisticsService(StatisticsDao statisticsDao) {
        this.statisticsDao = statisticsDao;
    }

    public StatisticsService() {
        this(new StatisticsDao());
    }

    private static final int EVOLUTION_MONTHS = 6;
    private static final DateTimeFormatter MONTH_LABEL_FMT =
            DateTimeFormatter.ofPattern("MMM yyyy", Locale.FRENCH);

    private final StatisticsDao statisticsDao;

    /**
     * Calcule l'ensemble des indicateurs et séries mensuelles pour les tableaux de bord.
     */
    public DashboardStats getDashboardStats() {
        LocalDate today = LocalDate.now();
        YearMonth currentMonth = YearMonth.now();
        ZoneId zone = ZoneId.systemDefault();

        // Bornes du mois en cours pour les nouveaux clients
        OffsetDateTime monthStart = currentMonth.atDay(1).atStartOfDay(zone).toOffsetDateTime();
        OffsetDateTime nextMonthStart = currentMonth.plusMonths(1).atDay(1).atStartOfDay(zone).toOffsetDateTime();

        // Bornes des 6 derniers mois (inclus le mois courant) pour les évolutions
        YearMonth startMonth = currentMonth.minusMonths(EVOLUTION_MONTHS - 1L);
        OffsetDateTime evoOffsetStart = startMonth.atDay(1).atStartOfDay(zone).toOffsetDateTime();
        LocalDateTime evoLocalStart = startMonth.atDay(1).atStartOfDay();
        LocalDateTime nextMonthLocalStart = currentMonth.plusMonths(1).atDay(1).atStartOfDay();

        // Clients
        long totalClients = statisticsDao.countClients();
        long newClientsThisMonth = statisticsDao.countNewClientsBetween(monthStart, nextMonthStart);
        Map<String, Long> distinctClientsByTypeMap = statisticsDao.countDistinctClientsByInsuranceType();

        // Contrats
        long activeContracts = statisticsDao.countActiveContracts(today);
        long expiredContracts = statisticsDao.countExpiredContracts(today);
        long terminatedContracts = statisticsDao.countTerminatedContracts();
        Map<String, Long> contractsByTypeMap = statisticsDao.countContractsByInsuranceType();
        Map<YearMonth, Long> rawMonthlyContracts =
                statisticsDao.countMonthlyCreatedContracts(evoOffsetStart, nextMonthStart);

        // Finances & indicateurs opérationnels
        BigDecimal collectedRevenue = scaleMoney(statisticsDao.sumCollectedRevenue());
        BigDecimal activeContractsPremiumTotal = scaleMoney(statisticsDao.sumActiveContractsPremium(today));
        BigDecimal indemnitiesPaidTotal = scaleMoney(statisticsDao.sumIndemnitiesPaid());
        BigDecimal netBalance = scaleMoney(collectedRevenue.subtract(indemnitiesPaidTotal));
        Map<YearMonth, BigDecimal> rawMonthlyRevenue =
                statisticsDao.sumMonthlyCollectedRevenue(evoLocalStart, nextMonthLocalStart);

        long totalClaims = statisticsDao.countTotalClaims();
        long pendingClaims = statisticsDao.countPendingClaims();
        long pendingPayments = statisticsDao.countPendingPayments();

        List<StatPoint> clientsByInsuranceType = toCountPoints(distinctClientsByTypeMap);
        List<StatPoint> contractsByInsuranceType = toCountPoints(contractsByTypeMap);
        List<StatPoint> monthlyContractsEvolution = buildMonthlyCountSeries(startMonth, rawMonthlyContracts);
        List<StatPoint> monthlyRevenueEvolution = buildMonthlyAmountSeries(startMonth, rawMonthlyRevenue);

        return new DashboardStats(
                totalClients,
                newClientsThisMonth,
                clientsByInsuranceType,
                activeContracts,
                expiredContracts,
                terminatedContracts,
                contractsByTypeMap,
                contractsByInsuranceType,
                monthlyContractsEvolution,
                collectedRevenue,
                activeContractsPremiumTotal,
                indemnitiesPaidTotal,
                netBalance,
                monthlyRevenueEvolution,
                totalClaims,
                pendingClaims,
                pendingPayments
        );
    }

    private List<StatPoint> toCountPoints(Map<String, Long> data) {
        long max = 0;
        for (long val : data.values()) {
            if (val > max) {
                max = val;
            }
        }
        List<StatPoint> points = new ArrayList<>(data.size());
        for (Map.Entry<String, Long> entry : data.entrySet()) {
            long val = entry.getValue();
            int pct = (max > 0) ? (int) Math.round((val * 100.0) / max) : 0;
            points.add(new StatPoint(entry.getKey(), val, BigDecimal.ZERO, pct));
        }
        return points;
    }

    private List<StatPoint> buildMonthlyCountSeries(YearMonth startMonth, Map<YearMonth, Long> raw) {
        long max = 0;
        List<YearMonth> months = new ArrayList<>(EVOLUTION_MONTHS);
        for (int i = 0; i < EVOLUTION_MONTHS; i++) {
            YearMonth ym = startMonth.plusMonths(i);
            months.add(ym);
            long val = raw.getOrDefault(ym, 0L);
            if (val > max) {
                max = val;
            }
        }

        List<StatPoint> series = new ArrayList<>(EVOLUTION_MONTHS);
        for (YearMonth ym : months) {
            long val = raw.getOrDefault(ym, 0L);
            int pct = (max > 0) ? (int) Math.round((val * 100.0) / max) : 0;
            series.add(new StatPoint(ym.format(MONTH_LABEL_FMT), val, BigDecimal.ZERO, pct));
        }
        return series;
    }

    private List<StatPoint> buildMonthlyAmountSeries(YearMonth startMonth, Map<YearMonth, BigDecimal> raw) {
        BigDecimal max = BigDecimal.ZERO;
        List<YearMonth> months = new ArrayList<>(EVOLUTION_MONTHS);
        for (int i = 0; i < EVOLUTION_MONTHS; i++) {
            YearMonth ym = startMonth.plusMonths(i);
            months.add(ym);
            BigDecimal val = scaleMoney(raw.getOrDefault(ym, BigDecimal.ZERO));
            if (val.compareTo(max) > 0) {
                max = val;
            }
        }

        List<StatPoint> series = new ArrayList<>(EVOLUTION_MONTHS);
        for (YearMonth ym : months) {
            BigDecimal val = scaleMoney(raw.getOrDefault(ym, BigDecimal.ZERO));
            int pct = (max.compareTo(BigDecimal.ZERO) > 0)
                    ? val.multiply(BigDecimal.valueOf(100))
                            .divide(max, 0, RoundingMode.HALF_UP)
                            .intValue()
                    : 0;
            series.add(new StatPoint(ym.format(MONTH_LABEL_FMT), 0L, val, pct));
        }
        return series;
    }

    private BigDecimal scaleMoney(BigDecimal amount) {
        if (amount == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Regroupe l'ensemble des statistiques calculées pour l'affichage JSP.
     */
    public static class DashboardStats {

        private final long totalClients;
        private final long newClientsThisMonth;
        private final List<StatPoint> clientsByInsuranceType;

        private final long activeContracts;
        private final long expiredContracts;
        private final long terminatedContracts;
        private final Map<String, Long> contractsByTypeMap;
        private final List<StatPoint> contractsByInsuranceType;
        private final List<StatPoint> monthlyContractsEvolution;

        private final BigDecimal collectedRevenue;
        private final BigDecimal activeContractsPremiumTotal;
        private final BigDecimal indemnitiesPaidTotal;
        private final BigDecimal netBalance;
        private final List<StatPoint> monthlyRevenueEvolution;

        private final long totalClaims;
        private final long pendingClaims;
        private final long pendingPayments;

        public DashboardStats(
                long totalClients,
                long newClientsThisMonth,
                List<StatPoint> clientsByInsuranceType,
                long activeContracts,
                long expiredContracts,
                long terminatedContracts,
                Map<String, Long> contractsByTypeMap,
                List<StatPoint> contractsByInsuranceType,
                List<StatPoint> monthlyContractsEvolution,
                BigDecimal collectedRevenue,
                BigDecimal activeContractsPremiumTotal,
                BigDecimal indemnitiesPaidTotal,
                BigDecimal netBalance,
                List<StatPoint> monthlyRevenueEvolution,
                long totalClaims,
                long pendingClaims,
                long pendingPayments) {
            this.totalClients = totalClients;
            this.newClientsThisMonth = newClientsThisMonth;
            this.clientsByInsuranceType = clientsByInsuranceType;
            this.activeContracts = activeContracts;
            this.expiredContracts = expiredContracts;
            this.terminatedContracts = terminatedContracts;
            this.contractsByTypeMap = contractsByTypeMap;
            this.contractsByInsuranceType = contractsByInsuranceType;
            this.monthlyContractsEvolution = monthlyContractsEvolution;
            this.collectedRevenue = collectedRevenue;
            this.activeContractsPremiumTotal = activeContractsPremiumTotal;
            this.indemnitiesPaidTotal = indemnitiesPaidTotal;
            this.netBalance = netBalance;
            this.monthlyRevenueEvolution = monthlyRevenueEvolution;
            this.totalClaims = totalClaims;
            this.pendingClaims = pendingClaims;
            this.pendingPayments = pendingPayments;
        }

        public long getTotalClients() { return totalClients; }
        public long getNewClientsThisMonth() { return newClientsThisMonth; }
        public List<StatPoint> getClientsByInsuranceType() { return clientsByInsuranceType; }

        public long getActiveContracts() { return activeContracts; }
        public long getExpiredContracts() { return expiredContracts; }
        public long getTerminatedContracts() { return terminatedContracts; }
        public Map<String, Long> getContractsByTypeMap() { return contractsByTypeMap; }
        public List<StatPoint> getContractsByInsuranceType() { return contractsByInsuranceType; }
        public List<StatPoint> getMonthlyContractsEvolution() { return monthlyContractsEvolution; }

        public BigDecimal getCollectedRevenue() { return collectedRevenue; }
        public BigDecimal getActiveContractsPremiumTotal() { return activeContractsPremiumTotal; }
        public BigDecimal getIndemnitiesPaidTotal() { return indemnitiesPaidTotal; }
        public BigDecimal getNetBalance() { return netBalance; }
        public List<StatPoint> getMonthlyRevenueEvolution() { return monthlyRevenueEvolution; }

        public long getTotalClaims() { return totalClaims; }
        public long getPendingClaims() { return pendingClaims; }
        public long getPendingPayments() { return pendingPayments; }
    }
}
