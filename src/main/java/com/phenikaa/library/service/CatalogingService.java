package com.phenikaa.library.service;

import com.phenikaa.library.model.Document;
import com.phenikaa.library.model.Document.DocumentType;
import com.phenikaa.library.model.Document.WarehouseLocation;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class CatalogingService {

    private static final List<String[]> DDC_MAP = new ArrayList<>();
    static {
        DDC_MAP.add(new String[]{"java|spring|hibernate|maven|gradle",          "005.133","Ngôn ngữ lập trình Java"});
        DDC_MAP.add(new String[]{"python|django|flask|pandas|numpy",             "005.133","Ngôn ngữ lập trình Python"});
        DDC_MAP.add(new String[]{"javascript|nodejs|react|vue|angular",          "005.133","Ngôn ngữ lập trình JavaScript"});
        DDC_MAP.add(new String[]{"lập trình|programming|algorithm|thuật toán",   "005.1",  "Lập trình"});
        DDC_MAP.add(new String[]{"database|cơ sở dữ liệu|sql|mysql|mongodb",     "005.74", "Quản trị cơ sở dữ liệu"});
        DDC_MAP.add(new String[]{"mạng máy tính|network|tcp|ip|cisco",           "004.6",  "Mạng máy tính"});
        DDC_MAP.add(new String[]{"bảo mật|security|mã hóa|cryptograph",          "005.8",  "Bảo mật thông tin"});
        DDC_MAP.add(new String[]{"machine learning|trí tuệ nhân tạo|artificial intelligence","006.3","Trí tuệ nhân tạo"});
        DDC_MAP.add(new String[]{"deep learning|neural network|mạng nơ-ron",     "006.32", "Học sâu"});
        DDC_MAP.add(new String[]{"toán|mathematics|đại số|giải tích|calculus",   "510",    "Toán học"});
        DDC_MAP.add(new String[]{"xác suất|thống kê|statistics|probability",     "519",    "Xác suất thống kê"});
        DDC_MAP.add(new String[]{"vật lý|physics|cơ học",                        "530",    "Vật lý"});
        DDC_MAP.add(new String[]{"hóa học|chemistry|phản ứng",                   "540",    "Hóa học"});
        DDC_MAP.add(new String[]{"sinh học|biology|di truyền",                   "570",    "Sinh học"});
        DDC_MAP.add(new String[]{"điện tử|electronic|kỹ thuật điện|circuit",     "621.3",  "Kỹ thuật điện - điện tử"});
        DDC_MAP.add(new String[]{"xây dựng|civil|bê tông|kết cấu",               "624",    "Kỹ thuật xây dựng"});
        DDC_MAP.add(new String[]{"cơ khí|mechanical|động cơ|chế tạo máy",        "621",    "Kỹ thuật cơ khí"});
        DDC_MAP.add(new String[]{"y học|medicine|dược|điều dưỡng",               "610",    "Y học"});
        DDC_MAP.add(new String[]{"kế toán|accounting|kiểm toán|audit",           "657",    "Kế toán"});
        DDC_MAP.add(new String[]{"quản trị|management|quản lý doanh nghiệp",     "658",    "Quản lý tổng hợp"});
        DDC_MAP.add(new String[]{"marketing|thương hiệu|thị trường",             "658.8",  "Quản lý marketing"});
        DDC_MAP.add(new String[]{"kinh tế|economics|vi mô|vĩ mô",               "330",    "Kinh tế học"});
        DDC_MAP.add(new String[]{"tài chính|finance|ngân hàng|banking",          "332",    "Kinh tế tài chính"});
        DDC_MAP.add(new String[]{"luật|law|pháp luật|hiến pháp",                 "340",    "Luật pháp"});
        DDC_MAP.add(new String[]{"giáo dục|education|sư phạm",                   "370",    "Giáo dục"});
        DDC_MAP.add(new String[]{"tâm lý|psychology|hành vi",                    "150",    "Tâm lý học"});
        DDC_MAP.add(new String[]{"văn học|tiểu thuyết|truyện|thơ",               "895.9",  "Văn học Việt Nam"});
        DDC_MAP.add(new String[]{"lịch sử việt nam|kháng chiến",                 "959.7",  "Lịch sử Việt Nam"});
        DDC_MAP.add(new String[]{"lịch sử|history",                              "900",    "Lịch sử"});
    }

    private static final TreeMap<String,String> CUTTER = new TreeMap<>();
    static {
        CUTTER.put("A","A1"); CUTTER.put("An","A53"); CUTTER.put("B","B1"); CUTTER.put("Ba","B12");
        CUTTER.put("C","C1"); CUTTER.put("Ca","C12"); CUTTER.put("Ch","C45"); CUTTER.put("Co","C63");
        CUTTER.put("D","D1"); CUTTER.put("Da","D12"); CUTTER.put("De","D35"); CUTTER.put("Di","D55");
        CUTTER.put("Do","D63"); CUTTER.put("Du","D86"); CUTTER.put("G","G1"); CUTTER.put("Gi","G55");
        CUTTER.put("H","H1"); CUTTER.put("Ha","H12"); CUTTER.put("He","H35"); CUTTER.put("Hi","H55");
        CUTTER.put("Ho","H63"); CUTTER.put("Hu","H86"); CUTTER.put("K","K1"); CUTTER.put("Kh","K45");
        CUTTER.put("L","L1"); CUTTER.put("La","L12"); CUTTER.put("Le","L35"); CUTTER.put("Li","L55");
        CUTTER.put("Lo","L63"); CUTTER.put("Lu","L86"); CUTTER.put("M","M1"); CUTTER.put("Ma","M12");
        CUTTER.put("N","N1"); CUTTER.put("Na","N12"); CUTTER.put("Ng","N48"); CUTTER.put("Ngu","N489");
        CUTTER.put("P","P1"); CUTTER.put("Ph","P45"); CUTTER.put("Q","Q1"); CUTTER.put("Qu","Q83");
        CUTTER.put("S","S1"); CUTTER.put("Sa","S12"); CUTTER.put("T","T1"); CUTTER.put("Ta","T12");
        CUTTER.put("Th","T45"); CUTTER.put("Ti","T55"); CUTTER.put("To","T63"); CUTTER.put("Tr","T75");
        CUTTER.put("Tu","T86"); CUTTER.put("V","V1"); CUTTER.put("Va","V12"); CUTTER.put("Vi","V55");
        CUTTER.put("Vo","V63"); CUTTER.put("Vu","V86");
    }

    public void catalog(Document doc, String staff) {
        // DDC
        if (doc.getDdcCode() == null || doc.getDdcCode().isBlank()) {
            String[] r = suggestDdc(doc.getTitle(), doc.getKeywords());
            doc.setDdcCode(r[0]);
            doc.setDdcClassName(r[1]);
        } else {
            doc.setDdcClassName(doc.getDdcCode());
        }
        // Cutter + Call Number
        String cut = computeCutter(doc.getTitle());
        doc.setCutterNumber(cut);
        doc.setCallNumber(doc.getDdcCode() + " " + cut + " " + doc.getPublishYear());
        // Kho
        doc.setWarehouseLocation(determineWarehouse(doc.getDocumentType()));
        // Metadata
        doc.setCatalogedDate(java.time.LocalDate.now());
        doc.setCatalogedBy(staff);
    }

    public String[] suggestDdc(String title, String keywords) {
        String txt = ((title==null?"":title) + " " + (keywords==null?"":keywords)).toLowerCase();
        for (String[] e : DDC_MAP)
            if (txt.matches(".*(" + e[0] + ").*"))
                return new String[]{e[1], e[2]};
        return new String[]{"000", "Chưa phân loại"};
    }

    public String computeCutter(String title) {
        if (title == null || title.isBlank()) return "Z99";
        String t = title.trim();
        for (String a : new String[]{"The ","A ","An ","Một ","Những ","Các "})
            if (t.startsWith(a)) { t = t.substring(a.length()).trim(); break; }
        String first = removeDia(t.split("\\s+")[0]);
        for (int l = Math.min(4, first.length()); l >= 1; l--) {
            String p = first.substring(0,1).toUpperCase() + first.substring(1,l).toLowerCase();
            if (CUTTER.containsKey(p)) return CUTTER.get(p);
        }
        return first.substring(0, Math.min(2, first.length())).toUpperCase() + "1";
    }

    public WarehouseLocation determineWarehouse(DocumentType type) {
        if (type == null) return WarehouseLocation.PHONG_DOC_MO;
        switch (type) {
            case GIAO_TRINH:          return WarehouseLocation.KHO_GIAO_TRINH;
            case LUAN_VAN: case LUAN_AN: case BAO_CAO_KHOA_HOC: return WarehouseLocation.KHO_LUAN_VAN;
            case TAP_CHI:             return WarehouseLocation.PHONG_BAO_QUAN;
            default:                  return WarehouseLocation.PHONG_DOC_MO;
        }
    }

    private String removeDia(String s) {
        String n = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD);
        return n.replaceAll("\\p{InCombiningDiacriticalMarks}+","").replaceAll("[đĐ]","d");
    }
}
