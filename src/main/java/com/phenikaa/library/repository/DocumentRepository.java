package com.phenikaa.library.repository;

import com.phenikaa.library.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long> {

    List<Document> findAllByOrderByIdDesc();

    @Query("SELECT d FROM Document d WHERE " +
           "LOWER(d.title)     LIKE %:q% OR " +
           "LOWER(d.author)    LIKE %:q% OR " +
           "LOWER(d.isbn)      LIKE %:q% OR " +
           "LOWER(d.callNumber) LIKE %:q% OR " +
           "LOWER(d.ddcCode)   LIKE %:q% OR " +
           "LOWER(d.keywords)  LIKE %:q%")
    List<Document> search(@Param("q") String q);

    long countByDocumentType(Document.DocumentType type);
}
