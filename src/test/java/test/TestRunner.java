package test;

import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectPackage;

/**
 * TestRunner — Chạy toàn bộ test trong package "test" và
 * tự động xuất báo cáo PDF qua PdfReportListener.
 *
 * Cách chạy trong IntelliJ:
 *   Click chuột phải vào file → Run 'TestRunner.main()'
 *
 * PDF được lưu tại:  <project_root>/test-report/BaoCaoKiemThu_<timestamp>.pdf
 */
public class TestRunner {

    public static void main(String[] args) {
        // 1. Đăng ký listener
        PdfReportListener pdfListener = new PdfReportListener();

        // 2. Khám phá tất cả test trong package "test"
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(selectPackage("test"))
                .build();

        // 3. Tạo launcher, đăng ký listener, chạy test
        Launcher launcher = LauncherFactory.create();
        launcher.discover(request);           // kích hoạt testPlanExecutionStarted
        launcher.execute(request, pdfListener);

        System.out.println("[TestRunner] Hoàn tất. Kiểm tra thư mục test-report/");
    }
}
