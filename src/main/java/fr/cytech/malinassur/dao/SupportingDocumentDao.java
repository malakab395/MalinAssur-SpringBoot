
package fr.cytech.malinassur.dao;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

import fr.cytech.malinassur.model.SupportingDocument;

@Repository
public class SupportingDocumentDao extends BaseDao<SupportingDocument> {

    public SupportingDocumentDao() {
        super(SupportingDocument.class);
    }

    public List<SupportingDocument> findByClaimId(Long claimId) {
        return read(session -> session.createQuery(
                "FROM SupportingDocument d WHERE d.claim.id = :claimId ORDER BY d.uploadedAt ASC",
                SupportingDocument.class)
                .setParameter("claimId", claimId)
                .getResultList());
    }

    public Optional<SupportingDocument> findWithClaimAndContract(Long id) {

        return read(session -> session.createQuery(
                "SELECT d FROM SupportingDocument d " +
                "JOIN FETCH d.claim c " +
                "JOIN FETCH c.contract " +
                "WHERE d.id = :id",
                SupportingDocument.class)
                .setParameter("id", id)
                .uniqueResultOptional());
    }
}
