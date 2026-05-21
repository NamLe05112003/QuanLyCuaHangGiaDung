package test;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;
import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.TestPlan;

import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

/**
 * PdfReportListener — Xuất báo cáo PDF theo format AliceCafe.
 *
 * FIX: Dùng font DejaVu Sans (TTF nhúng) thay Helvetica CP1252
 *      để hiển thị đúng tiếng Việt có dấu.
 *
 * Cấu trúc PDF:
 *   Trang 1  — Tiêu đề + Biểu đồ tròn + Bảng tóm tắt Controller
 *   Trang 2  — Danh sách TEST FAIL (BUG)
 *   Trang 3+ — Chi tiết từng nhóm test
 *
 * Font path tìm theo thứ tự:
 *   1. src/main/resources/fonts/DejaVuSans.ttf  (nhúng sẵn trong project)
 *   2. /usr/share/fonts/truetype/dejavu/DejaVuSans.ttf  (Linux system)
 *   3. C:/Windows/Fonts/arial.ttf  (Windows fallback)
 *
 * PDF lưu tại: test-report/BaoCaoKiemThu_AliceCafe_<timestamp>.pdf
 */
public class PdfReportListener implements TestExecutionListener {

    // ══════════════════════════════════════════════════
    //  Font names (đăng ký một lần qua FontManager)
    // ══════════════════════════════════════════════════
    private static final String F_REGULAR = "DejaVuSans";
    private static final String F_BOLD    = "DejaVuSans-Bold";

    /** Đăng ký TTF và trả về font iText */
    private static Font vf(float size, BaseColor color, boolean bold) {
        try {
            String name = bold ? F_BOLD : F_REGULAR;
            return new Font(BaseFont.createFont(
                    bold ? findFont("DejaVuSans-Bold.ttf") : findFont("DejaVuSans.ttf"),
                    BaseFont.IDENTITY_H, BaseFont.EMBEDDED), size, Font.NORMAL, color);
        } catch (Exception e) {
            // Fallback nếu không tìm thấy font
            return FontFactory.getFont(bold ? FontFactory.HELVETICA_BOLD : FontFactory.HELVETICA,
                    "Cp1258", size, Font.NORMAL, color);
        }
    }

    private static String findFont(String filename) {
        String[] candidates = {
                "src/main/resources/fonts/" + filename,
                "src/test/resources/fonts/" + filename,
                "/usr/share/fonts/truetype/dejavu/" + filename,
                "/usr/share/fonts/TTF/" + filename,
                "C:/Windows/Fonts/" + (filename.equals("DejaVuSans.ttf") ? "arial.ttf" : "arialbd.ttf"),
                "/System/Library/Fonts/Helvetica.ttc"
        };
        for (String p : candidates) {
            if (new java.io.File(p).exists()) return p;
        }
        // Không tìm thấy → throw để fallback sang Helvetica
        throw new RuntimeException("Font not found: " + filename);
    }

    // ══════════════════════════════════════════════════
    //  Màu sắc
    // ══════════════════════════════════════════════════
    private static final BaseColor C_HEADER_BG  = new BaseColor(30,  41,  59);
    private static final BaseColor C_PASSED_BG  = new BaseColor(220, 252, 231);
    private static final BaseColor C_FAILED_BG  = new BaseColor(254, 226, 226);
    private static final BaseColor C_SKIPPED_BG = new BaseColor(255, 251, 235);
    private static final BaseColor C_PASSED     = new BaseColor(22,  163,  74);
    private static final BaseColor C_FAILED     = new BaseColor(220,  38,  38);
    private static final BaseColor C_SKIPPED    = new BaseColor(217, 119,   6);
    private static final BaseColor C_ROW_ALT    = new BaseColor(248, 250, 252);
    private static final BaseColor C_BORDER     = new BaseColor(203, 213, 225);
    private static final BaseColor C_MODULE_HDR = new BaseColor(241, 245, 249);
    private static final BaseColor C_BUG_BG     = new BaseColor(255, 241, 242);
    private static final BaseColor C_STATUS_OK  = new BaseColor(34,  197,  94);
    private static final BaseColor C_STATUS_BUG = new BaseColor(239,  68,  68);

    // ══════════════════════════════════════════════════
    //  Data model
    // ══════════════════════════════════════════════════
    private static class TestResult {
        String displayName, methodName, status, reason;
        long   durationMs;
    }

    private static class SubGroup {
        String name;
        List<TestResult> tests = new ArrayList<>();
    }

    private static class ControllerGroup {
        String name;
        Map<String, SubGroup> subGroups = new LinkedHashMap<>();
    }

    private final Map<String, ControllerGroup> controllers = new LinkedHashMap<>();
    private final Map<String, Long>            startTimes  = new HashMap<>();
    private long suiteStartMs;

    // ══════════════════════════════════════════════════
    //  JUnit lifecycle
    // ══════════════════════════════════════════════════

    @Override public void testPlanExecutionStarted(TestPlan p) { suiteStartMs = System.currentTimeMillis(); }

    @Override public void executionStarted(TestIdentifier id) {
        if (id.isTest()) startTimes.put(id.getUniqueId(), System.currentTimeMillis());
    }

    @Override public void executionSkipped(TestIdentifier id, String reason) {
        if (!id.isTest()) return;
        TestResult r = new TestResult();
        r.displayName = id.getDisplayName();
        r.methodName  = extractMethod(id.getDisplayName());
        r.status = "SKIPPED"; r.reason = reason; r.durationMs = 0;
        place(id, r);
    }

    @Override public void executionFinished(TestIdentifier id, TestExecutionResult res) {
        if (!id.isTest()) return;
        TestResult r = new TestResult();
        r.displayName = id.getDisplayName();
        r.methodName  = extractMethod(id.getDisplayName());
        r.durationMs  = System.currentTimeMillis()
                - startTimes.getOrDefault(id.getUniqueId(), System.currentTimeMillis());
        switch (res.getStatus()) {
            case SUCCESSFUL -> r.status = "PASSED";
            case FAILED     -> { r.status = "FAILED";
                r.reason = res.getThrowable().map(Throwable::getMessage).orElse("Unknown"); }
            case ABORTED    -> { r.status = "SKIPPED"; r.reason = "Aborted"; }
        }
        place(id, r);
    }

    private void place(TestIdentifier id, TestResult r) {
        List<String[]> segs = parseSegments(id.getUniqueId());
        String ctrlKey = null, ctrlName = null, subKey = null, subName = null;
        for (String[] s : segs) {
            if ("class".equals(s[0]))         { ctrlKey = "c:" + s[1]; ctrlName = simpleName(s[1]); }
            else if ("nested-class".equals(s[0])) { subKey = ctrlKey + "/n:" + s[1]; subName = s[1]; }
        }
        if (ctrlKey == null) return;
        final String ck = ctrlKey, cn = ctrlName;
        ControllerGroup cg = controllers.computeIfAbsent(ck, k -> { var g = new ControllerGroup(); g.name = cn; return g; });
        if (subKey == null) { subKey = ck + "/n:Chung"; subName = "Chung"; }
        final String sk = subKey, sn = subName;
        SubGroup sg = cg.subGroups.computeIfAbsent(sk, k -> { var g = new SubGroup(); g.name = sn; return g; });
        sg.tests.add(r);
    }

    @Override public void testPlanExecutionFinished(TestPlan p) {
        try { generatePdf(); } catch (Exception e) { e.printStackTrace(); }
    }

    // ══════════════════════════════════════════════════
    //  PDF GENERATION
    // ══════════════════════════════════════════════════

    private void generatePdf() throws Exception {
        new java.io.File("test-report").mkdirs();
        String ts   = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String path = "test-report/BaoCaoKiemThu" + ts + ".pdf";

        Document    doc    = new Document(PageSize.A4, 36, 36, 50, 50);
        PdfWriter   writer = PdfWriter.getInstance(doc, new FileOutputStream(path));
        writer.setPageEvent(new PageFooter());
        doc.open();

        // Tính tổng
        int pass = 0, fail = 0, skip = 0;
        for (var cg : controllers.values())
            for (var sg : cg.subGroups.values())
                for (var tr : sg.tests) {
                    if ("PASSED".equals(tr.status))      pass++;
                    else if ("FAILED".equals(tr.status)) fail++;
                    else                                  skip++;
                }
        int total = pass + fail + skip;

        buildPage1(doc, writer, pass, fail, skip, total);
        doc.newPage();
        buildPage2(doc, pass, fail, skip, total);
        doc.newPage();
        buildDetailPages(doc);

        doc.close();
        System.out.println("\n[PdfReportListener] ✅ PDF: " + path);
    }

    // ══════════════════════════════════════════════════
    //  TRANG 1 — BÌA + BIỂU ĐỒ + TÓM TẮT
    // ══════════════════════════════════════════════════

    private void buildPage1(Document doc, PdfWriter writer,
                            int pass, int fail, int skip, int total) throws Exception {

        // Tiêu đề
        Paragraph title = new Paragraph("BÁO CÁO TỔNG HỢP KIỂM THỬ ĐƠN VỊ", vf(18, C_HEADER_BG, true));
        title.setAlignment(Element.ALIGN_CENTER); title.setSpacingAfter(4);
        doc.add(title);

        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        Paragraph sub = new Paragraph("Ngày chạy: " + now, vf(10, new BaseColor(100,116,139), false));
        sub.setAlignment(Element.ALIGN_CENTER); sub.setSpacingAfter(10);
        doc.add(sub);

        doc.add(new Chunk(new LineSeparator(1f, 100, C_BORDER, Element.ALIGN_CENTER, -2)));
        doc.add(Chunk.NEWLINE);

        Paragraph ct = new Paragraph("BIỂU ĐỒ KẾT QUẢ TỔNG THỂ", vf(11, C_HEADER_BG, true));
        ct.setAlignment(Element.ALIGN_CENTER); ct.setSpacingBefore(4); ct.setSpacingAfter(4);
        doc.add(ct);

        // Biểu đồ donut
        float pageW = doc.getPageSize().getWidth() - doc.leftMargin() - doc.rightMargin();
        float cx    = doc.leftMargin() + pageW / 2f;
        float yPos  = writer.getVerticalPosition(true);
        float r     = 72f;
        float cy    = yPos - r - 8f;

        PdfContentByte cb = writer.getDirectContent();
        drawDonut(cb, cx, cy, r, pass, fail, skip, total);
        drawLegend(cb, cx, cy - r - 18f, pass, fail, total);

        float chartBlock = r * 2 + 55f;
        for (int i = 0; i < (int)Math.ceil(chartBlock / 14f) + 1; i++) doc.add(new Paragraph(" "));

        // TỔNG QUAN
        Paragraph sec = new Paragraph("TỔNG QUAN KẾT QUẢ", vf(11, C_HEADER_BG, true));
        sec.setSpacingBefore(4); sec.setSpacingAfter(6);
        doc.add(sec);

        double pr = total > 0 ? pass * 100.0 / total : 0;
        double fr = total > 0 ? fail * 100.0 / total : 0;
        PdfPTable stats = new PdfPTable(4);
        stats.setWidthPercentage(100);
        stats.setWidths(new float[]{1.1f, 1f, 1f, 1.3f});
        stats.setSpacingAfter(12);
        addStatBox(stats, "Tổng",             String.valueOf(total),      C_HEADER_BG,                   14);
        addStatBox(stats, "PASS: " + pass,    String.format("%.1f%%", pr), C_PASSED,                    14);
        addStatBox(stats, "FAIL: " + fail,    String.format("%.1f%%", fr), C_FAILED,                    14);
        addStatBox(stats, "test cases",        "Tong: " + total,           new BaseColor(71,85,105),     11);
        doc.add(stats);

        // Bảng tóm tắt controller
        Paragraph ch = new Paragraph("Controller", vf(11, C_HEADER_BG, true));
        ch.setSpacingAfter(4);
        doc.add(ch);
        doc.add(buildSummaryTable());
    }

    private void addStatBox(PdfPTable t, String label, String value, BaseColor bg, float valSize) {
        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(bg); cell.setPadding(8);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        Paragraph vp = new Paragraph(value, vf(valSize, BaseColor.WHITE, true));
        vp.setAlignment(Element.ALIGN_CENTER);
        Paragraph lp = new Paragraph(label, vf(8, BaseColor.WHITE, false));
        lp.setAlignment(Element.ALIGN_CENTER);
        cell.addElement(vp); cell.addElement(lp);
        t.addCell(cell);
    }

    // ── Bảng tóm tắt theo Controller ──────────────────

    private PdfPTable buildSummaryTable() throws DocumentException {
        PdfPTable t = new PdfPTable(6);
        t.setWidthPercentage(100);
        t.setWidths(new float[]{2.5f, 0.85f, 0.85f, 0.85f, 0.85f, 1.4f});

        // Header
        for (String h : new String[]{"Controller", "Tổng test\ncase", "PASS", "FAIL", "Tỉ lệ", "Trạng thái"}) {
            PdfPCell c = new PdfPCell(new Phrase(h, vf(8, BaseColor.WHITE, true)));
            c.setBackgroundColor(C_HEADER_BG);
            c.setPadding(5); c.setBorder(Rectangle.NO_BORDER);
            c.setHorizontalAlignment(Element.ALIGN_CENTER);
            c.setVerticalAlignment(Element.ALIGN_MIDDLE);
            t.addCell(c);
        }

        int rowIdx = 0;
        for (var cg : controllers.values()) {
            // Tính tổng controller
            int cgTotal = 0, cgPass = 0, cgFail = 0;
            for (var sg : cg.subGroups.values())
                for (var tr : sg.tests) {
                    cgTotal++;
                    if ("PASSED".equals(tr.status))      cgPass++;
                    else if ("FAILED".equals(tr.status)) cgFail++;
                }
            addSumRow(t, cg.name, cgTotal, cgPass, cgFail, new BaseColor(226, 232, 240), true);

            // Sub-groups (chỉ in nếu > 1 và không phải "Chung" duy nhất)
            boolean onlyChung = cg.subGroups.size() == 1
                    && cg.subGroups.values().iterator().next().name.equals("Chung");
            if (!onlyChung) {
                for (var sg : cg.subGroups.values()) {
                    int sgT = sg.tests.size();
                    int sgP = (int) sg.tests.stream().filter(x -> "PASSED".equals(x.status)).count();
                    int sgF = (int) sg.tests.stream().filter(x -> "FAILED".equals(x.status)).count();
                    BaseColor bg = rowIdx++ % 2 == 0 ? BaseColor.WHITE : C_ROW_ALT;
                    addSumRow(t, "  " + sg.name, sgT, sgP, sgF, bg, false);
                }
            }
        }

        // Footer tổng cộng
        int gT = 0, gP = 0, gF = 0;
        for (var cg : controllers.values())
            for (var sg : cg.subGroups.values())
                for (var tr : sg.tests) {
                    gT++;
                    if ("PASSED".equals(tr.status))      gP++;
                    else if ("FAILED".equals(tr.status)) gF++;
                }
        double gR = gT > 0 ? gP * 100.0 / gT : 0;
        for (String val : new String[]{"TONG CONG", String.valueOf(gT), String.valueOf(gP),
                String.valueOf(gF), String.format("%d%%", Math.round(gR)), "PASS: " + gP + " FAIL: " + gF}) {
            PdfPCell c = new PdfPCell(new Phrase(val, vf(8, BaseColor.WHITE, true)));
            c.setBackgroundColor(new BaseColor(51, 65, 85));
            c.setPadding(5); c.setBorder(Rectangle.NO_BORDER);
            c.setHorizontalAlignment(Element.ALIGN_CENTER);
            t.addCell(c);
        }
        return t;
    }

    private void addSumRow(PdfPTable t, String name, int total, int pass, int fail,
                           BaseColor bg, boolean bold) {
        double rate = total > 0 ? pass * 100.0 / total : 0;
        String status = fail == 0 ? "ĐẠT" : "CÓ " + fail + " BUG";
        BaseColor statusBg = fail == 0 ? C_STATUS_OK : C_STATUS_BUG;

        String[] vals = {name, String.valueOf(total), String.valueOf(pass),
                String.valueOf(fail), String.format("%d%%", Math.round(rate)), status};
        for (int i = 0; i < vals.length; i++) {
            PdfPCell c;
            if (i == 5) {
                c = new PdfPCell(new Phrase(vals[i], vf(7, BaseColor.WHITE, true)));
                c.setBackgroundColor(statusBg);
                c.setBorder(Rectangle.NO_BORDER);
                c.setHorizontalAlignment(Element.ALIGN_CENTER);
            } else {
                c = new PdfPCell(new Phrase(vals[i], vf(8, BaseColor.DARK_GRAY, bold && i == 0)));
                c.setBackgroundColor(bg);
                c.setBorderColor(C_BORDER); c.setBorderWidth(0.4f);
                c.setHorizontalAlignment(i == 0 ? Element.ALIGN_LEFT : Element.ALIGN_CENTER);
            }
            c.setPadding(4);
            t.addCell(c);
        }
    }

    // ══════════════════════════════════════════════════
    //  TRANG 2 — DANH SÁCH BUG
    // ══════════════════════════════════════════════════

    private void buildPage2(Document doc, int pass, int fail, int skip, int total) throws Exception {
        Paragraph title = new Paragraph("DANH SÁCH TEST FAIL (BUG)", vf(13, C_HEADER_BG, true));
        title.setSpacingAfter(10);
        doc.add(title);

        // Thu thập bugs
        List<TestResult> bugs = new ArrayList<>();
        Map<TestResult, String> bugSub = new LinkedHashMap<>();
        for (var cg : controllers.values())
            for (var sg : cg.subGroups.values())
                for (var tr : sg.tests)
                    if ("FAILED".equals(tr.status)) { bugs.add(tr); bugSub.put(tr, sg.name); }

        if (bugs.isEmpty()) {
            Paragraph ok = new Paragraph("✔  Không có test FAIL nào. Tất cả PASSED!", vf(11, C_PASSED, true));
            doc.add(ok);
            return;
        }

        PdfPTable t = new PdfPTable(3);
        t.setWidthPercentage(100);
        t.setWidths(new float[]{1.4f, 2.4f, 4f});

        for (String h : new String[]{"Controller", "Mã TC / Tên", "Lỗi / Bug"}) {
            PdfPCell c = new PdfPCell(new Phrase(h, vf(8, BaseColor.WHITE, true)));
            c.setBackgroundColor(C_HEADER_BG);
            c.setPadding(6); c.setBorder(Rectangle.NO_BORDER);
            c.setHorizontalAlignment(Element.ALIGN_CENTER);
            t.addCell(c);
        }

        for (var tr : bugs) {
            PdfPCell c1 = cell(bugSub.getOrDefault(tr, ""), C_FAILED_BG, false);
            PdfPCell c2 = cell(truncate(tr.methodName, 60), C_FAILED_BG, false);
            PdfPCell c3 = new PdfPCell(new Phrase("BUG: " + truncate(tr.reason, 300), vf(7, C_FAILED, false)));
            c3.setBackgroundColor(C_BUG_BG); c3.setPadding(5);
            c3.setBorderColor(C_FAILED); c3.setBorderWidth(0.5f);
            t.addCell(c1); t.addCell(c2); t.addCell(c3);
        }
        doc.add(t);
    }

    // ══════════════════════════════════════════════════
    //  TRANG 3+ — CHI TIẾT
    // ══════════════════════════════════════════════════

    private void buildDetailPages(Document doc) throws Exception {
        for (var cg : controllers.values()) {
            for (var sg : cg.subGroups.values()) {
                if (sg.tests.isEmpty()) continue;
                int sgP = (int) sg.tests.stream().filter(x -> "PASSED".equals(x.status)).count();
                int sgF = (int) sg.tests.stream().filter(x -> "FAILED".equals(x.status)).count();
                int sgT = sg.tests.size();

                // Header nhóm
                PdfPTable hdr = new PdfPTable(1);
                hdr.setWidthPercentage(100);
                hdr.setSpacingBefore(10); hdr.setSpacingAfter(0);
                String hText = sg.name + "  " + sgP + "/" + sgT + " PASS"
                        + (sgF > 0 ? "  " + sgF + " FAIL" : "");
                PdfPCell hc = new PdfPCell(new Phrase(hText, vf(11, C_HEADER_BG, true)));
                hc.setBackgroundColor(C_MODULE_HDR);
                hc.setBorder(Rectangle.LEFT);
                hc.setBorderColorLeft(C_HEADER_BG); hc.setBorderWidthLeft(4f);
                hc.setPadding(7);
                hdr.addCell(hc);
                doc.add(hdr);

                // Sub-label
                String lbl = cg.name + " › " + sg.name + "   "
                        + sgP + "/" + sgT + (sgF > 0 ? " (" + sgF + " FAIL)" : " PASS");
                Paragraph labelP = new Paragraph(lbl, vf(8, new BaseColor(100,116,139), false));
                labelP.setSpacingBefore(2); labelP.setSpacingAfter(4);
                doc.add(labelP);

                doc.add(buildDetailTable(sg));
            }
        }
    }

    private PdfPTable buildDetailTable(SubGroup sg) throws DocumentException {
        PdfPTable t = new PdfPTable(5);
        t.setWidthPercentage(100);
        t.setWidths(new float[]{0.45f, 2.2f, 3.2f, 0.75f, 0.75f});
        t.setSpacingAfter(6);

        for (String h : new String[]{"#", "Mã TC", "Tên Test Case", "Thời gian", "KQ"}) {
            PdfPCell c = new PdfPCell(new Phrase(h, vf(8, BaseColor.WHITE, true)));
            c.setBackgroundColor(new BaseColor(71, 85, 105));
            c.setPadding(5); c.setBorder(Rectangle.NO_BORDER);
            c.setHorizontalAlignment(Element.ALIGN_CENTER);
            t.addCell(c);
        }

        int idx = 1;
        for (var tr : sg.tests) {
            BaseColor bg = "FAILED".equals(tr.status)  ? C_FAILED_BG
                    : "SKIPPED".equals(tr.status) ? C_SKIPPED_BG
                    : idx % 2 == 0                ? C_ROW_ALT
                    : BaseColor.WHITE;

            // #
            PdfPCell ci = new PdfPCell(new Phrase(String.valueOf(idx), vf(8, BaseColor.DARK_GRAY, false)));
            ci.setBackgroundColor(bg); ci.setPadding(4);
            ci.setBorderColor(C_BORDER); ci.setBorderWidth(0.4f);
            ci.setHorizontalAlignment(Element.ALIGN_CENTER);
            t.addCell(ci);

            // Mã TC
            t.addCell(cell(truncate(tr.methodName, 55), bg, false));

            // Tên test case (display name)
            String desc = tr.displayName.equals(tr.methodName) ? tr.displayName : stripPrefix(tr.displayName);
            t.addCell(cell(truncate(desc, 90), bg, false));

            // Thời gian
            PdfPCell ct = new PdfPCell(new Phrase(tr.durationMs + " ms", vf(8, BaseColor.DARK_GRAY, false)));
            ct.setBackgroundColor(bg); ct.setPadding(4);
            ct.setBorderColor(C_BORDER); ct.setBorderWidth(0.4f);
            ct.setHorizontalAlignment(Element.ALIGN_CENTER);
            t.addCell(ct);

            // Badge KQ
            String label = "PASSED".equals(tr.status) ? "PASS"
                    : "FAILED".equals(tr.status)  ? "FAIL" : "SKIP";
            BaseColor bc = "PASSED".equals(tr.status) ? C_PASSED
                    : "FAILED".equals(tr.status)  ? C_FAILED : C_SKIPPED;
            PdfPCell badge = new PdfPCell(new Phrase(label, vf(7, BaseColor.WHITE, true)));
            badge.setBackgroundColor(bc); badge.setPadding(4);
            badge.setBorder(Rectangle.NO_BORDER);
            badge.setHorizontalAlignment(Element.ALIGN_CENTER);
            badge.setVerticalAlignment(Element.ALIGN_MIDDLE);
            t.addCell(badge);

            // Dòng lỗi
            if ("FAILED".equals(tr.status) && tr.reason != null) {
                PdfPCell err = new PdfPCell(
                        new Phrase("BUG: " + truncate(tr.reason, 250), vf(7, C_FAILED, false)));
                err.setColspan(5); err.setBackgroundColor(C_BUG_BG);
                err.setBorderColor(C_FAILED); err.setBorderWidth(0.5f);
                err.setPadding(4);
                t.addCell(err);
            }
            idx++;
        }
        return t;
    }

    /** Cell thông thường */
    private PdfPCell cell(String text, BaseColor bg, boolean bold) {
        PdfPCell c = new PdfPCell(new Phrase(text, vf(8, BaseColor.DARK_GRAY, bold)));
        c.setBackgroundColor(bg); c.setPadding(4);
        c.setBorderColor(C_BORDER); c.setBorderWidth(0.4f);
        return c;
    }

    // ══════════════════════════════════════════════════
    //  BIỂU ĐỒ DONUT
    // ══════════════════════════════════════════════════

    private void drawDonut(PdfContentByte cb, float cx, float cy, float r,
                           int pass, int fail, int skip, int total) throws Exception {
        if (total == 0) return;
        cb.saveState();
        float[] vals = {pass, fail, skip};
        BaseColor[] cols = {C_PASSED, C_FAILED, C_SKIPPED};
        double start = 90.0;
        for (int i = 0; i < vals.length; i++) {
            if (vals[i] == 0) continue;
            double sweep = vals[i] / (double) total * 360.0;
            double end   = start - sweep;
            cb.setColorFill(cols[i]); cb.setColorStroke(BaseColor.WHITE); cb.setLineWidth(1.5f);
            cb.moveTo(cx, cy);
            cb.arc(cx-r, cy-r, cx+r, cy+r, (float)end, (float)sweep);
            cb.lineTo(cx, cy); cb.closePathFillStroke();
            start = end;
        }
        cb.setColorFill(BaseColor.WHITE); cb.circle(cx, cy, r * 0.52f); cb.fill();
        cb.restoreState();

        // Text giữa donut
        cb.saveState();
        double passRate = pass * 100.0 / total;
        String pct = String.format("%.1f%%", passRate);
        BaseFont bfB = BaseFont.createFont(findFont("DejaVuSans-Bold.ttf"), BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
        BaseFont bfR = BaseFont.createFont(findFont("DejaVuSans.ttf"),      BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
        float tw = bfB.getWidthPoint(pct, 14f);
        String lbl = "pass rate";
        float lw = bfR.getWidthPoint(lbl, 7f);
        cb.beginText(); cb.setColorFill(C_HEADER_BG); cb.setFontAndSize(bfB, 14f);
        cb.setTextMatrix(cx - tw/2f, cy - 3f); cb.showText(pct); cb.endText();
        cb.beginText(); cb.setColorFill(new BaseColor(100,116,139)); cb.setFontAndSize(bfR, 7f);
        cb.setTextMatrix(cx - lw/2f, cy - 14f); cb.showText(lbl); cb.endText();
        cb.restoreState();
    }

    private void drawLegend(PdfContentByte cb, float cx, float legendY,
                            int pass, int fail, int total) throws Exception {
        BaseFont bf = BaseFont.createFont(findFont("DejaVuSans.ttf"), BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
        float fs = 8f, box = 9f, gap = 14f;
        String[] labels = {
                "PASS: " + pass + " (" + String.format("%.1f%%", total>0 ? pass*100.0/total : 0) + ")",
                "FAIL: " + fail + " (" + String.format("%.1f%%", total>0 ? fail*100.0/total : 0) + ")",
                "Tong: " + total + " test cases"
        };
        BaseColor[] cols = {C_PASSED, C_FAILED, C_HEADER_BG};

        float totalW = 0;
        float[] tw = new float[3];
        for (int i = 0; i < 3; i++) { tw[i] = bf.getWidthPoint(labels[i], fs); totalW += box+4+tw[i]+gap; }
        float x = cx - totalW/2f;
        cb.saveState();
        for (int i = 0; i < 3; i++) {
            cb.setColorFill(cols[i]); cb.rectangle(x, legendY, box, box); cb.fill();
            cb.beginText(); cb.setColorFill(BaseColor.DARK_GRAY); cb.setFontAndSize(bf, fs);
            cb.setTextMatrix(x+box+4, legendY+1f); cb.showText(labels[i]); cb.endText();
            x += box+4+tw[i]+gap;
        }
        cb.restoreState();
    }

    // ══════════════════════════════════════════════════
    //  FOOTER MỖI TRANG
    // ══════════════════════════════════════════════════

    private static class PageFooter extends PdfPageEventHelper {
        @Override public void onEndPage(PdfWriter writer, Document doc) {
            try {
                PdfContentByte cb = writer.getDirectContent();
                BaseFont bf = BaseFont.createFont(
                        findFont("DejaVuSans.ttf"), BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
                float w = doc.getPageSize().getWidth(), fs = 7.5f;

                cb.saveState();
                cb.setColorStroke(new BaseColor(203,213,225)); cb.setLineWidth(0.5f);
                cb.moveTo(36, 36); cb.lineTo(w-36, 36); cb.stroke();

                String left = "BAO CAO KIEM THU DON VI \u2014 ALICE CAFE";
                String right = "Trang " + writer.getPageNumber();
                String center = "JUnit 5 + Mockito | ControllerTest Alice Cafe Management System";
                float rw = bf.getWidthPoint(right, fs);
                float cw = bf.getWidthPoint(center, 6.5f);

                cb.beginText(); cb.setFontAndSize(bf, fs);
                cb.setColorFill(new BaseColor(148,163,184));
                cb.setTextMatrix(36, 24); cb.showText(left);
                cb.setTextMatrix(w-36-rw, 24); cb.showText(right); cb.endText();

                cb.beginText(); cb.setFontAndSize(bf, 6.5f);
                cb.setColorFill(new BaseColor(148,163,184));
                cb.setTextMatrix(w/2f - cw/2f, 14); cb.showText(center); cb.endText();
                cb.restoreState();
            } catch (Exception ignored) {}
        }
    }

    // ══════════════════════════════════════════════════
    //  UTILITY
    // ══════════════════════════════════════════════════

    private static List<String[]> parseSegments(String uid) {
        List<String[]> r = new ArrayList<>();
        var m = java.util.regex.Pattern.compile("\\[([^:]+):([^\\]]+)\\]").matcher(uid);
        while (m.find()) r.add(new String[]{m.group(1), m.group(2)});
        return r;
    }

    private static String simpleName(String fqn) {
        int d = fqn.lastIndexOf('.'); return d >= 0 ? fqn.substring(d+1) : fqn;
    }

    private static String extractMethod(String dn) {
        if (dn.contains("(")) return dn.substring(0, dn.indexOf('(')).trim();
        if (dn.contains(" \u2014 ")) return dn.substring(0, dn.indexOf(" \u2014 ")).trim();
        return dn;
    }

    private static String stripPrefix(String name) {
        if (name.contains(" \u2014 ")) return name.substring(name.indexOf(" \u2014 ") + 3).trim();
        return name;
    }

    private static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max) + "..." : s;
    }
}
