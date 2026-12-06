package gr.reporting.aosd.reporting.config;

import com.itextpdf.text.Document;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfPageEventHelper;
import com.itextpdf.text.pdf.PdfWriter;
import gr.reporting.aosd.reporting.service.on.off.operations.CommandLineAppStartupRunner;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static com.itextpdf.text.BaseColor.GRAY;
import static java.lang.String.format;
import static java.lang.String.valueOf;

@RequiredArgsConstructor
@Configuration
public class ITextPdfConfig {

    private static final String TTF = "Roboto-Light.ttf";
    private static final String PAGE_S = "Σελίδα %s";

    private final CommandLineAppStartupRunner commandLineAppStartupRunner;

    @Bean
    public PageStamper pdfStamper() {
        return new PageStamper();
    }

    public class PageStamper extends PdfPageEventHelper {

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            final int currentPageNumber = writer.getCurrentPageNumber();
            final Rectangle pageSize = document.getPageSize();
            final PdfContentByte directContent = writer.getDirectContent();

            directContent.setColorFill(GRAY);
            directContent.setFontAndSize(commandLineAppStartupRunner.getBaseFont(TTF), 10);

            directContent.setTextMatrix(pageSize.getRight(60), pageSize.getBottom(10));

            directContent.showText(format(PAGE_S, valueOf(currentPageNumber)));
        }
    }

}
