package com.phenikaa.library.controller;

import com.phenikaa.library.dto.BookRequest;
import com.phenikaa.library.model.Document;
import com.phenikaa.library.model.PhysicalCopy;
import com.phenikaa.library.service.BookService;
import com.phenikaa.library.service.AccessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class BookController {

    @Autowired private BookService     bookService;
    @Autowired private AccessionService accession;

    // ── POST /api/books — Thêm sách mới ───────────────────
    @PostMapping("/books")
    public ResponseEntity<?> addBook(@RequestBody BookRequest req) {
        try {
            Document doc = bookService.catalog(req);
            return ResponseEntity.ok(toMap(doc));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ── GET /api/books — Danh sách tất cả ─────────────────
    @GetMapping("/books")
    public List<Map<String,Object>> listBooks() {
        return bookService.getAll().stream().map(this::toMap).collect(Collectors.toList());
    }

    // ── GET /api/books/{id} — Chi tiết ────────────────────
    @GetMapping("/books/{id}")
    public ResponseEntity<?> getBook(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(toMap(bookService.getById(id)));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ── GET /api/books/search?q=... — Tìm kiếm ────────────
    @GetMapping("/books/search")
    public List<Map<String,Object>> search(@RequestParam String q) {
        return bookService.search(q).stream().map(this::toMap).collect(Collectors.toList());
    }

    // ── DELETE /api/books/{id} — Xóa ──────────────────────
    @DeleteMapping("/books/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        bookService.delete(id);
        return ResponseEntity.ok(Map.of("deleted", true));
    }

    // ── GET /api/stats — Thống kê ─────────────────────────
    @GetMapping("/stats")
    public Map<String,Object> stats() {
        return bookService.stats();
    }

    // ── GET /api/validate-isbn?isbn=... ───────────────────
    @GetMapping("/validate-isbn")
    public Map<String,Object> validateIsbn(@RequestParam String isbn) {
        boolean valid = accession.validateIsbn13(isbn);
        return Map.of("isbn", isbn, "valid", valid);
    }

    // ── Chuyển Document sang Map để trả JSON ──────────────
    private Map<String,Object> toMap(Document d) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id",          d.getId());
        m.put("isbn",        d.getIsbn());
        m.put("title",       d.getTitle());
        m.put("author",      d.getAuthor());
        m.put("publisher",   d.getPublisher());
        m.put("publishYear", d.getPublishYear());
        m.put("edition",     d.getEdition());
        m.put("totalPages",  d.getTotalPages());
        m.put("unitPrice",   d.getUnitPrice());
        m.put("language",    d.getLanguage());
        m.put("keywords",    d.getKeywords());
        m.put("ddcCode",     d.getDdcCode());
        m.put("ddcClassName",d.getDdcClassName());
        m.put("cutterNumber",d.getCutterNumber());
        m.put("callNumber",  d.getCallNumber());
        m.put("documentType",d.getDocumentType() != null ? d.getDocumentType().code : null);
        m.put("docTypeLabel",d.getDocumentType() != null ? d.getDocumentType().label : null);
        m.put("warehouse",   d.getWarehouseLocation() != null ? d.getWarehouseLocation().code : null);
        m.put("warehouseLabel", d.getWarehouseLocation() != null ? d.getWarehouseLocation().label : null);
        m.put("receivedDate",d.getReceivedDate() != null ? d.getReceivedDate().toString() : null);
        m.put("catalogedDate",d.getCatalogedDate() != null ? d.getCatalogedDate().toString() : null);
        m.put("catalogedBy", d.getCatalogedBy());
        m.put("sourceDocument", d.getSourceDocument());
        m.put("totalCopies", d.getCopies().size());
        m.put("availableCopies", d.getAvailableCopies());

        List<Map<String,Object>> copies = d.getCopies().stream().map(c -> {
            Map<String,Object> cm = new LinkedHashMap<>();
            cm.put("id",              c.getId());
            cm.put("copyNumber",      c.getCopyNumber());
            cm.put("barcode",         c.getBarcode());
            cm.put("accessionNumber", c.getAccessionNumber());
            cm.put("shelfLocation",   c.getShelfLocation());
            cm.put("roomCode",        c.getRoomCode());
            cm.put("status",          c.getStatus() != null ? c.getStatus().label : "");
            cm.put("spineLabel",      c.getSpineLabel());
            return cm;
        }).collect(Collectors.toList());
        m.put("copies", copies);

        return m;
    }
}
