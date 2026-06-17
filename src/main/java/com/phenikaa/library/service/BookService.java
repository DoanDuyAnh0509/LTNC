package com.phenikaa.library.service;

import com.phenikaa.library.dto.BookRequest;
import com.phenikaa.library.model.Document;
import com.phenikaa.library.model.Document.WarehouseLocation;
import com.phenikaa.library.model.PhysicalCopy;
import com.phenikaa.library.repository.DocumentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class BookService {

    @Autowired private DocumentRepository  repo;
    @Autowired private CatalogingService   cataloging;
    @Autowired private AccessionService    accession;

    /** Chạy 6 bước biên mục và lưu vào H2 database */
    public Document catalog(BookRequest req) {
        // Bước 1: Tạo Document
        Document doc = new Document();
        doc.setIsbn(req.getIsbn());
        doc.setTitle(req.getTitle());
        doc.setAuthor(req.getAuthor());
        doc.setPublisher(req.getPublisher());
        doc.setPublishYear(req.getPublishYear());
        doc.setEdition(req.getEdition());
        doc.setTotalPages(req.getTotalPages());
        doc.setUnitPrice(req.getUnitPrice());
        doc.setLanguage(req.getLanguage() != null ? req.getLanguage() : "vi");
        doc.setDocumentType(req.getDocumentType());
        doc.setKeywords(req.getKeywords());
        doc.setDdcCode(req.getDdcCode());
        doc.setReceivedDate(LocalDate.now());
        doc.setSourceDocument("BM.01." + (req.getDocumentType() != null ? req.getDocumentType().code : "TL")
                + "." + (System.currentTimeMillis() % 10000));

        // Bước 3 + 4: DDC, Cutter, Call Number, Kho
        cataloging.catalog(doc, req.getStaffName());

        // Bước 2 + 5 + 6: tạo từng bản sao
        int count = Math.max(1, req.getCopyCount());
        for (int i = 1; i <= count; i++) {
            PhysicalCopy copy = new PhysicalCopy(doc, i);
            accession.processStep2(copy, req.getStaffName());
            copy.setSpineLabel(doc.getDdcCode() + "\n" + doc.getCutterNumber() + "\n" + doc.getPublishYear());
            copy.setShelfLocation(accession.shelfLocation(doc.getDdcCode(), i));
            copy.setRoomCode(doc.getWarehouseLocation() != null ? doc.getWarehouseLocation().code : "PDM");
            copy.setStatus(PhysicalCopy.CopyStatus.AVAILABLE);
            doc.addCopy(copy);
        }

        return repo.save(doc);
    }

    public List<Document> getAll()               { return repo.findAllByOrderByIdDesc(); }
    public Document       getById(Long id)        { return repo.findById(id).orElseThrow(); }
    public List<Document> search(String q)        { return repo.search(q.toLowerCase().trim()); }
    public void           delete(Long id)         { repo.deleteById(id); }

    public Map<String, Object> stats() {
        long total  = repo.count();
        long gt     = repo.countByDocumentType(Document.DocumentType.GIAO_TRINH);
        long tk     = repo.countByDocumentType(Document.DocumentType.TAI_LIEU_THAM_KHAO);
        long lv     = repo.countByDocumentType(Document.DocumentType.LUAN_VAN)
                    + repo.countByDocumentType(Document.DocumentType.LUAN_AN)
                    + repo.countByDocumentType(Document.DocumentType.BAO_CAO_KHOA_HOC);
        long copies = repo.findAll().stream().mapToLong(d -> d.getCopies().size()).sum();
        return Map.of("total",total,"gt",gt,"tk",tk,"lv",lv,"copies",copies);
    }
}
