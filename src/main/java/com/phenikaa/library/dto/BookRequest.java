package com.phenikaa.library.dto;

import com.phenikaa.library.model.Document.DocumentType;
import lombok.Data;

@Data
public class BookRequest {
    private String isbn;
    private String title;
    private String author;
    private String publisher;
    private int    publishYear = 2024;
    private int    edition     = 1;
    private int    totalPages;
    private double unitPrice;
    private String language    = "vi";
    private String ddcCode;
    private String keywords;
    private DocumentType documentType = DocumentType.TAI_LIEU_THAM_KHAO;
    private int    copyCount   = 1;
    private String staffName   = "NV Biên mục";
}
