package com.phenikaa.library.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "documents")
@Data
@NoArgsConstructor
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String isbn;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(nullable = false, length = 300)
    private String author;

    private String publisher;
    private int publishYear;
    private int edition = 1;
    private int totalPages;
    private double unitPrice;
    private String language = "vi";

    // ── Phân loại DDC ─────────────────────
    private String ddcCode;
    private String ddcClassName;
    private String cutterNumber;
    private String callNumber;

    @Column(length = 500)
    private String keywords;

    @Enumerated(EnumType.STRING)
    private DocumentType documentType;

    @Enumerated(EnumType.STRING)
    private WarehouseLocation warehouseLocation;

    // ── Nghiệp vụ ─────────────────────────
    private LocalDate receivedDate;
    private LocalDate catalogedDate;
    private String catalogedBy;
    private String sourceDocument;

    @OneToMany(mappedBy = "document", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<PhysicalCopy> copies = new ArrayList<>();

    public void addCopy(PhysicalCopy copy) {
        copy.setDocument(this);
        copies.add(copy);
    }

    public long getAvailableCopies() {
        return copies.stream()
            .filter(c -> c.getStatus() == PhysicalCopy.CopyStatus.AVAILABLE)
            .count();
    }

    // ── Enums ─────────────────────────────
    public enum DocumentType {
        GIAO_TRINH("GT","Giáo trình"),
        TAI_LIEU_THAM_KHAO("TK","Tài liệu tham khảo"),
        LUAN_VAN("LV","Luận văn"),
        LUAN_AN("LA","Luận án"),
        BAO_CAO_KHOA_HOC("BC","Báo cáo khoa học"),
        TAP_CHI("TC","Tạp chí");

        public final String code;
        public final String label;
        DocumentType(String code, String label){ this.code=code; this.label=label; }
    }

    public enum WarehouseLocation {
        PHONG_DOC_MO("PDM","Phòng đọc mở"),
        PHONG_BAO_QUAN("PBQ","Phòng bảo quản"),
        KHO_GIAO_TRINH("KGT","Kho giáo trình"),
        KHO_LUAN_VAN("KLV","Kho luận văn");

        public final String code;
        public final String label;
        WarehouseLocation(String code, String label){ this.code=code; this.label=label; }
    }
}
