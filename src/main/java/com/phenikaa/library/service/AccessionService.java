package com.phenikaa.library.service;

import com.phenikaa.library.model.Document.DocumentType;
import com.phenikaa.library.model.PhysicalCopy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class AccessionService {

    // Tiêm JdbcTemplate trực tiếp từ Spring để chạy SQL thuần không cần Repository
    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final String PREFIX = "PKA";
    private final AtomicLong barcodeSeq = new AtomicLong(1000);
    
    private final AtomicLong[] dkcbSeq = new AtomicLong[]{
        new AtomicLong(1), // 0: GT
        new AtomicLong(1), // 1: TK
        new AtomicLong(1), // 2: LV
        new AtomicLong(1), // 3: LA
        new AtomicLong(1), // 4: BC
        new AtomicLong(1), // 5: TC
        new AtomicLong(1), // 6: other
    };

    public void processStep2(PhysicalCopy copy, String staff) {
        copy.setAccessionNumber(genDKCB(copy.getDocument().getDocumentType()));
        copy.setBarcode(genBarcode());
        copy.setProcessedDate(LocalDate.now());
        copy.setProcessedBy(staff);
    }

    // 1. Thêm hàm quét tìm mã vạch lớn nhất trong ngày hôm nay
    private void syncBarcodeFromDb() {
        // Chỉ quét một lần duy nhất nếu bộ đếm đang ở mức khởi tạo 1000
        if (barcodeSeq.get() > 1000) {
            return;
        }

        String d = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String matchPattern = PREFIX + "-" + d + "-%"; // "PKA-20260617-%"
        
        try {
            // SỬA ĐOẠN NÀY: Cắt lấy 6 ký tự số ở cuối, ép sang kiểu INTEGER để tìm MAX chuẩn xác 100%
            String sql = "SELECT MAX(CAST(SUBSTRING(barcode, LENGTH(barcode) - 5) AS INTEGER)) " +
                         "FROM physical_copies WHERE barcode LIKE ?";
                         
            Integer maxNum = jdbcTemplate.queryForObject(sql, Integer.class, matchPattern);
            
            if (maxNum != null) {
                // Nếu tìm thấy số lớn nhất (Ví dụ: 1029), đặt bộ đếm RAM nhảy vọt lên 1030
                if (maxNum >= barcodeSeq.get()) {
                    barcodeSeq.set(maxNum + 1);
                }
            }
        } catch (Exception e) {
            // Nếu không có dữ liệu hôm nay hoặc lỗi bảng trống, giữ nguyên 1000
        }
    }

    // 2. Cập nhật lại hàm genBarcode() gọi đồng bộ trước khi lấy số tự tăng
    public String genBarcode() {
        // Đồng bộ mốc từ DB trước
        syncBarcodeFromDb();
        
        String d = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return String.format("%s-%s-%06d", PREFIX, d, barcodeSeq.getAndIncrement());
    }

    // Hàm đồng bộ: Tự động quét DB lấy số lớn nhất gán vào AtomicLong trước khi tăng tiến
    // 1. Thay đổi: Hàm này chỉ gọi một lần để thiết lập lại mốc đếm nếu mảng AtomicLong đang ở số 1 (do server restart)
    private void syncSeqFromDb(String prefix, int index) {
        // Chỉ quét DB một lần duy nhất khi bộ đếm trong RAM đang ở số 1 (vừa restart server)
        if (dkcbSeq[index].get() > 1) {
            return; 
        }

        int year = LocalDate.now().getYear();
        String matchPattern = prefix + "." + year + ".%";
        try {
            // SỬA ĐOẠN NÀY: Sắp xếp theo độ dài chuỗi trước, sau đó mới đến giá trị chuỗi để tìm ra mã lớn nhất chuẩn tuyệt đối
            String sql = "SELECT accession_number FROM physical_copies WHERE accession_number LIKE ? " +
                         "ORDER BY LENGTH(accession_number) DESC, accession_number DESC LIMIT 1";
                         
            String maxAccession = jdbcTemplate.queryForObject(sql, String.class, matchPattern);
            
            if (maxAccession != null) {
                // Cắt lấy phần số sau dấu chấm cuối cùng (VD: "TK.2026.000013" -> "000013")
                String numPart = maxAccession.substring(maxAccession.lastIndexOf(".") + 1);
                long maxNum = Long.parseLong(numPart);
                
                // Đồng bộ bộ đếm RAM vượt qua số lớn nhất trong DB
                if (maxNum >= dkcbSeq[index].get()) {
                    dkcbSeq[index].set(maxNum + 1);
                }
            }
        } catch (Exception e) {
            // Nếu bảng trống hoặc lỗi, giữ nguyên giá trị khởi tạo là 1
        }
    }

    // 2. Thay đổi: Đồng bộ mốc từ DB, sau đó dùng getAndIncrement() để các bản sao tự tăng liên tiếp chuẩn xác
    public String genDKCB(DocumentType type) {
        int year = LocalDate.now().getYear();
        String prefix; int index;
        
        if (type == null) { prefix = "TL"; index = 6; }
        else switch (type) {
            case GIAO_TRINH:          prefix="GT"; index=0; break;
            case TAI_LIEU_THAM_KHAO:  prefix="TK"; index=1; break;
            case LUAN_VAN:            prefix="LV"; index=2; break;
            case LUAN_AN:             prefix="LA"; index=3; break;
            case BAO_CAO_KHOA_HOC:    prefix="BC"; index=4; break;
            case TAP_CHI:             prefix="TC"; index=5; break;
            default:                  prefix="TL"; index=6; break;
        }
        
        // Kiểm tra và cập nhật mốc đếm từ DB một lần duy nhất nếu cần
        syncSeqFromDb(prefix, index);
        
        // Bản 1 lấy số X, Bản 2 lấy số X+1, Bản 3 lấy số X+2... trong RAM cực kỳ chuẩn xác
        long seq = dkcbSeq[index].getAndIncrement();
        return String.format("%s.%d.%06d", prefix, year, seq);
    }

    public String shelfLocation(String ddc, int copyNum) {
        try {
            int v = Integer.parseInt((ddc + "000").replace(".", "").substring(0, 3));
            char row = (char)('A' + v / 100);
            int bay  = (v % 100) / 10 + 1;
            int slot = (v % 10) + 1 + (copyNum - 1) / 5;
            return String.format("%c%d-%d", row, bay, slot);
        } catch (Exception e) { return "A1-1"; }
    }

    public boolean validateIsbn13(String isbn) {
        if (isbn == null) return false;
        String c = isbn.replaceAll("[\\s-]", "");
        if (c.length() != 13 || !c.matches("\\d+")) return false;
        int s = 0;
        for (int i = 0; i < 12; i++) s += Character.getNumericValue(c.charAt(i)) * (i%2==0?1:3);
        return (10 - s%10)%10 == Character.getNumericValue(c.charAt(12));
    }
}