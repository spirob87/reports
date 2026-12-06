package gr.reporting.aosd.reporting.service;

import gr.reporting.aosd.reporting.controller.response.FileDataResponse;
import gr.reporting.aosd.reporting.entities.PaperSheetType;
import java.util.List;
import java.util.Map;

public interface PdfGenerator {

    FileDataResponse generatePDF(final float fontSize, final boolean rotate, final PaperSheetType paperSheetType, final List<Map<String, Object>> data);
}
