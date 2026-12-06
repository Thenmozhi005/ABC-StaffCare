
package com.abcstaffcare.abc_staffcare.repository;

import com.abcstaffcare.abc_staffcare.entity.DocumentRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DocumentRecordRepository
        extends JpaRepository<DocumentRecord, Long> {

    Optional<DocumentRecord> findByDocumentId(String documentId);

    List<DocumentRecord> findByStatus(
            DocumentRecord.DocumentStatus status);

    List<DocumentRecord> findByUploadedById(Long employeeId);
}
