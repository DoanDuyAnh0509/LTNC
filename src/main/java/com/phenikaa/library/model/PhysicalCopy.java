package com.phenikaa.library.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Entity
@Table(name = "physical_copies")
@Data
@NoArgsConstructor
public class PhysicalCopy {
    // ... code bên dưới giữ nguyên

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id", nullable = false)
    private Document document;

    @Column(unique = true, nullable = false)
    private String barcode;

    @Column(unique = true, nullable = false)
    private String accessionNumber; // Số ĐKCB

    private int    copyNumber;
    private String shelfLocation;
    private String roomCode;

    @Enumerated(EnumType.STRING)
    private CopyStatus status = CopyStatus.AVAILABLE;

    private String  spineLabel;
    private LocalDate receivedDate;
    private LocalDate processedDate;
    private String  processedBy;

    public PhysicalCopy(Document doc, int num) {
        this.document     = doc;
        this.copyNumber   = num;
        this.receivedDate = LocalDate.now();
        this.status       = CopyStatus.AVAILABLE;
    }

    public enum CopyStatus {
        AVAILABLE("Có sẵn"),
        BORROWED("Đang mượn"),
        PROCESSING("Đang xử lý"),
        DAMAGED("Hư hỏng"),
        LOST("Mất");

        public final String label;
        CopyStatus(String label){ this.label=label; }
    }
}
