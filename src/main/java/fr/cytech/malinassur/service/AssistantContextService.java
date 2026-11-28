package fr.cytech.malinassur.service;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

import fr.cytech.malinassur.exception.BusinessException;
import fr.cytech.malinassur.model.Claim;
import fr.cytech.malinassur.model.ClaimStatus;
import fr.cytech.malinassur.model.Contract;
import fr.cytech.malinassur.model.ContractStatus;
import fr.cytech.malinassur.model.Coverage;

/**
 * Construit un contexte textuel compact et strictement en lecture seule à partir
 * des données PostgreSQL du seul client connecté, en réutilisant les services existants.
 */
@Service
public class AssistantContextService {

    @org.springframework.beans.factory.annotation.Autowired
    public AssistantContextService(ContractService contractService, ClaimService claimService, CatalogService catalogService) {
        this.contractService = contractService;
        this.claimService = claimService;
        this.catalogService = catalogService;
    }

    public AssistantContextService() {
        this(new ContractService(), new ClaimService(), new CatalogService());
    }

    private static final int MAX_CONTRACTS_IN_CONTEXT = 10;
    private static final int MAX_CLAIMS_IN_CONTEXT = 5;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE;

    private final ContractService contractService;
    private final ClaimService claimService;
    private final CatalogService catalogService;

    /**
     * Récupère uniquement les contrats, sinistres et garanties utiles du client authentifié.
     * Aucune écriture ni mise à jour en base de données n'est effectuée.
     * Aucune donnée sensible (mot de passe, e-mail, identifiant technique, commentaire interne, justificatifs) n'est incluse.
     */
    public String buildClientContext(Long clientId) {
        if (clientId == null) {
            throw new BusinessException("Client non authentifié.");
        }

        List<Contract> contracts;
        List<Claim> claims;
        List<Coverage> catalogCoverages;

        try {
            // Appels strictement en lecture seule (aucune mutation en base)
            contracts = contractService.findByClient(clientId);
            claims = claimService.findByClient(clientId);
            catalogCoverages = catalogService.activeCoverages();
        } catch (RuntimeException e) {
            throw new BusinessException(
                    "Impossible de récupérer vos données personnelles pour le moment. Veuillez réessayer ultérieurement.");
        }

        LocalDate today = LocalDate.now();
        StringBuilder sb = new StringBuilder();
        sb.append("=== DOSSIER PERSONNEL DU CLIENT CONNECTÉ (LECTURE SEULE) ===\n");
        appendContracts(sb, contracts, today);
        sb.append("\n");
        appendClaims(sb, claims);
        sb.append("\n=== RÉFÉRENTIEL CATALOGUE GÉNÉRAL MALINASSUR (DÉFINITIONS GLOBALES — PAS LES GARANTIES SOUSCRITES DU CLIENT) ===\n");
        appendCatalogCoverages(sb, catalogCoverages);

        return sb.toString();
    }

    private void appendContracts(StringBuilder sb, List<Contract> contracts, LocalDate today) {
        if (contracts == null || contracts.isEmpty()) {
            sb.append("Contrats du client : aucun contrat enregistré.\n");
            return;
        }

        long activeCount = contracts.stream()
                .filter(c -> resolveEffectiveStatus(c, today) == ContractStatus.ACTIF)
                .count();

        int limit = Math.min(contracts.size(), MAX_CONTRACTS_IN_CONTEXT);
        sb.append("Contrats du client (total : ").append(contracts.size())
                .append(", actuellement actifs : ").append(activeCount).append(") :\n");

        if (contracts.size() > limit) {
            sb.append("[LISTE NON EXHAUSTIVE : seuls les ").append(limit)
                    .append(" contrats les plus récents sur ").append(contracts.size())
                    .append(" sont détaillés ci-dessous.]\n");
        }

        for (int i = 0; i < limit; i++) {
            Contract c = contracts.get(i);
            ContractStatus effectiveStatus = resolveEffectiveStatus(c, today);

            String typeName = (c.getInsuranceType() != null)
                    ? sanitize(c.getInsuranceType().getName(), 80)
                    : "Non précisé";

            String coveragesText = (c.getCoverages() == null || c.getCoverages().isEmpty())
                    ? "aucune garantie souscrite"
                    : c.getCoverages().stream()
                            .filter(cc -> cc.getCoverage() != null)
                            .map(cc -> sanitize(cc.getCoverage().getName(), 60))
                            .collect(Collectors.joining(", "));

            sb.append("- Contrat ").append(sanitize(c.getContractNumber(), 40))
                    .append(" | Type : ").append(typeName)
                    .append(" | Statut : ").append(formatContractStatus(effectiveStatus))
                    .append(" | Du ").append(c.getStartDate() != null ? c.getStartDate().format(DATE_FMT) : "?")
                    .append(" au ").append(c.getEndDate() != null ? c.getEndDate().format(DATE_FMT) : "?")
                    .append(" | Prime : ").append(c.getPremiumAmount()).append(" €")
                    .append(" | Garanties souscrites sur ce contrat : ").append(coveragesText)
                    .append("\n");
        }

        if (contracts.size() > limit) {
            sb.append("- (Liste tronquée : ").append(contracts.size() - limit)
                    .append(" autre(s) contrat(s) plus ancien(s) non affiché(s).)\n");
        }
    }

    private void appendClaims(StringBuilder sb, List<Claim> claims) {
        if (claims == null || claims.isEmpty()) {
            sb.append("Sinistres du client : aucun sinistre déclaré.\n");
            return;
        }

        int limit = Math.min(claims.size(), MAX_CLAIMS_IN_CONTEXT);
        sb.append("Sinistres du client (du plus récent au plus ancien, total : ")
                .append(claims.size()).append(") :\n");

        if (claims.size() > limit) {
            sb.append("[LISTE NON EXHAUSTIVE : seuls les ").append(limit)
                    .append(" sinistres les plus récents sur ").append(claims.size())
                    .append(" sont détaillés ci-dessous.]\n");
        }

        for (int i = 0; i < limit; i++) {
            Claim cl = claims.get(i);
            String prefix = (i == 0) ? "- [DERNIER SINISTRE] " : "- ";
            String contractNumber = (cl.getContract() != null)
                    ? sanitize(cl.getContract().getContractNumber(), 40)
                    : "Inconnu";

            sb.append(prefix)
                    .append("Sinistre ").append(sanitize(cl.getClaimNumber(), 40))
                    .append(" | Contrat : ").append(contractNumber)
                    .append(" | Nature : ").append(sanitize(cl.getClaimType(), 80))
                    .append(" | Incident le : ").append(cl.getIncidentDate() != null ? cl.getIncidentDate().format(DATE_FMT) : "?")
                    .append(" | Déclaré le : ").append(cl.getDeclarationDate() != null ? cl.getDeclarationDate().toLocalDate().format(DATE_FMT) : "?")
                    .append(" | Statut : ").append(formatClaimStatus(cl.getStatus()));

            if (cl.getEstimatedAmount() != null) {
                sb.append(" | Montant estimé : ").append(cl.getEstimatedAmount()).append(" €");
            }
            if (cl.getIndemnityAmount() != null) {
                sb.append(" | Indemnité accordée : ").append(cl.getIndemnityAmount()).append(" €");
            }
            sb.append("\n");
        }

        if (claims.size() > limit) {
            sb.append("- (Liste tronquée : ").append(claims.size() - limit)
                    .append(" autre(s) sinistre(s) plus ancien(s) non affiché(s).)\n");
        }
    }

    private void appendCatalogCoverages(StringBuilder sb, List<Coverage> coverages) {
        if (coverages == null || coverages.isEmpty()) {
            sb.append("Aucune garantie active dans le catalogue.\n");
            return;
        }

        for (Coverage cov : coverages) {
            sb.append("- [Catalogue] ").append(sanitize(cov.getName(), 80));
            if (cov.getCoverageType() != null && !cov.getCoverageType().isBlank()) {
                sb.append(" (catégorie : ").append(sanitize(cov.getCoverageType(), 40)).append(")");
            }
            if (cov.getDescription() != null && !cov.getDescription().isBlank()) {
                sb.append(" : ").append(sanitize(cov.getDescription(), 180));
            }
            sb.append("\n");
        }
    }

    /**
     * Vérifie en mémoire si un contrat marqué ACTIF a dépassé sa date de fin,
     * sans déclencher d'écriture en base de données.
     */
    private ContractStatus resolveEffectiveStatus(Contract contract, LocalDate today) {
        ContractStatus status = contract.getStatus();
        if (status == ContractStatus.ACTIF && contract.getEndDate() != null && contract.getEndDate().isBefore(today)) {
            return ContractStatus.EXPIRE;
        }
        return status;
    }

    private String formatContractStatus(ContractStatus status) {
        if (status == null) {
            return "inconnu";
        }
        return switch (status) {
            case EN_ATTENTE -> "en attente d'activation";
            case ACTIF -> "actif";
            case SUSPENDU -> "suspendu";
            case EXPIRE -> "expiré";
            case RESILIE -> "résilié";
        };
    }

    private String formatClaimStatus(ClaimStatus status) {
        if (status == null) {
            return "inconnu";
        }
        return switch (status) {
            case DECLARE -> "déclaré (en attente de prise en charge)";
            case EN_ANALYSE -> "en cours d'analyse";
            case ACCEPTE -> "accepté";
            case REFUSE -> "refusé";
            case INDEMNISE -> "indemnisé";
        };
    }

    private String sanitize(String raw, int maxLen) {
        if (raw == null) {
            return "";
        }
        String clean = raw.replace('\r', ' ').replace('\n', ' ').trim().replaceAll("\\s+", " ");
        if (clean.length() > maxLen) {
            return clean.substring(0, maxLen - 1) + "…";
        }
        return clean;
    }
}
