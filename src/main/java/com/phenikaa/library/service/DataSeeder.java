package com.phenikaa.library.service;

import com.phenikaa.library.dto.BookRequest;
import com.phenikaa.library.model.Document.DocumentType;
import com.phenikaa.library.repository.DocumentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * DataSeeder – tự động thêm 15 sách mẫu vào H2 khi khởi động lần đầu.
 * Chỉ chạy nếu database trống (count = 0).
 */
@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired private BookService        bookService;
    @Autowired private DocumentRepository repo;

    @Override
    public void run(String... args) {
        if (repo.count() > 0) return; // Đã có data, không seed lại

        System.out.println(">>> Đang thêm 15 sách mẫu vào database...");
        seed("9786047574162","Lập trình Java nâng cao","Nguyễn Văn An","NXB Bách Khoa Hà Nội",2023,456,185000,DocumentType.GIAO_TRINH,"java; spring; hibernate; lập trình","005.133",5,"Đào Thị Hương");
        seed("9786048001583","Cơ sở dữ liệu – Lý thuyết và thực hành","Trần Thị Bích","NXB Khoa học Kỹ thuật",2022,312,145000,DocumentType.GIAO_TRINH,"database; sql; mysql; cơ sở dữ liệu","005.74",4,"Đào Thị Hương");
        seed("9786045792407","Trí tuệ nhân tạo và học máy","Lê Hoàng Minh","NXB Đại học Quốc gia",2023,389,210000,DocumentType.TAI_LIEU_THAM_KHAO,"machine learning; artificial intelligence; deep learning","006.3",3,"Đào Thị Hương");
        seed("9786040282774","Giải tích toán học tập 1","Nguyễn Đình Trí","NXB Giáo dục",2021,524,120000,DocumentType.GIAO_TRINH,"toán; giải tích; calculus; đạo hàm","515",8,"Đào Thị Hương");
        seed("9786040079312","Vật lý đại cương","Lương Duyên Bình","NXB Giáo dục",2022,480,130000,DocumentType.GIAO_TRINH,"vật lý; physics; cơ học; điện từ","530",6,"Đào Thị Hương");
        seed("9786040316288","Kỹ thuật lập trình Python","Phạm Hữu Khang","NXB Thống kê",2023,298,165000,DocumentType.TAI_LIEU_THAM_KHAO,"python; lập trình; thuật toán","005.133",3,"Đào Thị Hương");
        seed("","Quản trị cơ sở dữ liệu MySQL","Hoàng Kiếm","NXB Lao động",2022,256,140000,DocumentType.TAI_LIEU_THAM_KHAO,"mysql; database; sql","005.74",2,"Đào Thị Hương");
        seed("9786047525324","Mạng máy tính","Andrew S. Tanenbaum","NXB Bách Khoa Hà Nội",2021,632,250000,DocumentType.TAI_LIEU_THAM_KHAO,"network; mạng máy tính; tcp; ip; cisco","004.6",4,"Đào Thị Hương");
        seed("9786048087423","Kế toán tài chính doanh nghiệp","Đặng Thị Loan","NXB Tài chính",2022,344,155000,DocumentType.GIAO_TRINH,"kế toán; accounting; tài chính","657",5,"Đào Thị Hương");
        seed("9786040298614","Quản trị kinh doanh hiện đại","Nguyễn Thị Liên Diệp","NXB Thống kê",2023,412,180000,DocumentType.GIAO_TRINH,"quản trị; management; kinh doanh","658",4,"Đào Thị Hương");
        seed("9786045809174","Giáo trình Luật kinh tế","Bùi Ngọc Cường","NXB Hà Nội",2022,368,160000,DocumentType.GIAO_TRINH,"luật; law; kinh tế; pháp luật","346",3,"Đào Thị Hương");
        seed("9786047536856","Xác suất thống kê ứng dụng","Tống Đình Quỳ","NXB Khoa học Kỹ thuật",2021,288,115000,DocumentType.GIAO_TRINH,"xác suất; thống kê; statistics","519",6,"Đào Thị Hương");
        seed("","Nghiên cứu ứng dụng Deep Learning trong nhận dạng ảnh y tế","Trần Minh Đức","Trường ĐH Phenikaa",2024,112,0,DocumentType.LUAN_VAN,"deep learning; y học; nhận dạng ảnh","006.32",1,"Đào Thị Hương");
        seed("9786048057832","An toàn thông tin và bảo mật mạng","Võ Đình Hiếu","NXB Thông tin Truyền thông",2022,320,175000,DocumentType.TAI_LIEU_THAM_KHAO,"bảo mật; security; mã hóa; an toàn thông tin","005.8",3,"Đào Thị Hương");
        seed("9786040238450","Giáo trình Hóa học đại cương","Nguyễn Đình Huề","NXB Giáo dục",2021,498,125000,DocumentType.GIAO_TRINH,"hóa học; chemistry; phản ứng","540",7,"Đào Thị Hương");

        System.out.println(">>> Đã thêm " + repo.count() + " sách vào database ✓");
    }

    private void seed(String isbn, String title, String author, String publisher,
                      int year, int pages, double price, DocumentType type,
                      String keywords, String ddc, int copies, String staff) {
        BookRequest r = new BookRequest();
        r.setIsbn(isbn);
        r.setTitle(title);
        r.setAuthor(author);
        r.setPublisher(publisher);
        r.setPublishYear(year);
        r.setTotalPages(pages);
        r.setUnitPrice(price);
        r.setDocumentType(type);
        r.setKeywords(keywords);
        r.setDdcCode(ddc);
        r.setCopyCount(copies);
        r.setStaffName(staff);
        r.setEdition(1);
        r.setLanguage("vi");
        bookService.catalog(r);
    }
}
