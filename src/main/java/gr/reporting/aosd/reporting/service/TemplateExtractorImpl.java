package gr.reporting.aosd.reporting.service;

import gr.reporting.aosd.reporting.error.handling.ReportingException;
import java.util.Map.Entry;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Comment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFRichTextString;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static gr.reporting.aosd.reporting.entities.FormatCells.*;
import static gr.reporting.aosd.reporting.error.handling.ErrorMessage.EXCEL_PROBLEM_EXPORT;
import static java.lang.Boolean.parseBoolean;
import static java.lang.String.format;
import static java.lang.String.join;
import static java.time.ZoneId.systemDefault;
import static java.time.format.DateTimeFormatter.ofPattern;
import static java.util.Optional.ofNullable;
import static java.util.stream.Collectors.toMap;
import static org.apache.poi.ss.util.CellReference.convertNumToColString;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;

@Slf4j
@Service
class TemplateExtractorImpl implements TemplateExtractor {

    private static final String TILDA = "`";
    private static final String TEXT = "TEXT";
    private static final String JX_GRID = "jx:grid";
    private static final String NUMBER_FORMAT = "0";
    private static final String M_D_YY_H_MM = "m/d/yy h:mm";
    private static final String NUMBER_DECIMAL = "0.00";
    private static final DateTimeFormatter dateTimeFormatter = ofPattern("yyyy-MM-DD HH:mm:ss.s")
                                                                .withZone(systemDefault());
    private static final DecimalFormat df = new DecimalFormat("#.00");

    public byte[] prepareTemplate(final byte[] templateFileNameBytes, final Map<String, List<Map<String, Object>>> xlsParameters) {
        InputStream is = new ByteArrayInputStream(templateFileNameBytes);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try(XSSFWorkbook workbook = new XSSFWorkbook(is)) {

            Map<String, List<Map<String, Object>>> xlsParametersFiltered = xlsParameters.entrySet().stream().filter(reportParametersListEntry -> {
                String[] reportParametersListEntryParts = reportParametersListEntry.getKey().split(TILDA);
                return parseBoolean(reportParametersListEntryParts[1]);
            }).collect(toMap(reportParametersListEntry -> {
                String[] reportParametersListEntryParts = reportParametersListEntry.getKey().split(TILDA);
                return reportParametersListEntryParts[0];
            }, Entry::getValue));
            setDataFormatStyles(workbook, xlsParametersFiltered);
            workbook.write(baos);
        } catch (IOException ioException) {
            log.error(EXCEL_PROBLEM_EXPORT.getError(), ioException);
            throw new ReportingException(INTERNAL_SERVER_ERROR, EXCEL_PROBLEM_EXPORT, ioException);
        }
        return baos.toByteArray();
    }

    /**
     *  1      "General",
     *  2      "0",
     *  3      "0.00",
     *  4      "#,##0",
     *  5      "#,##0.00",
     *  6      "\"$\"#,##0_);(\"$\"#,##0)",
     *  7      "\"$\"#,##0_);[Red](\"$\"#,##0)",
     *  8      "\"$\"#,##0.00_);(\"$\"#,##0.00)",
     *  9      "\"$\"#,##0.00_);[Red](\"$\"#,##0.00)",
     *  10     "0%",
     *  11     "0.00%",
     *  12     "0.00E+00",
     *  13     "# ?/?",
     *  14     "# ??/??",
     *  15     "m/d/yy",
     *  16     "d-mmm-yy",
     *  17     "d-mmm",
     *  18     "mmm-yy",
     *  19     "h:mm AM/PM",
     *  20     "h:mm:ss AM/PM",
     *  21     "h:mm",
     *  22     "h:mm:ss",
     *  23     "m/d/yy h:mm",
     *  24     "reserved-0x17",
     *  25     "reserved-0x18",
     *  26     "reserved-0x19",
     *  27     "reserved-0x1A",
     *  28     "reserved-0x1B",
     *  29     "reserved-0x1C",
     *  30     "reserved-0x1D",
     *  31     "reserved-0x1E",
     *  32     "reserved-0x1F",
     *  33     "reserved-0x20",
     *  34     "reserved-0x21",
     *  35     "reserved-0x22",
     *  36     "reserved-0x23",
     *  37     "reserved-0x24",
     *  38     "#,##0_);(#,##0)",
     *  39     "#,##0_);[Red](#,##0)",
     *  40     "#,##0.00_);(#,##0.00)",
     *  41     "#,##0.00_);[Red](#,##0.00)",
     * 	42     _(* #,##0_);_(* (#,##0);_(* \"-\"_);_(@_)",
     *  43     "_(\"$\"* #,##0_);_(\"$\"* (#,##0);_(\"$\"* \"-\"_);_(@_)",
     *  44     "_(* #,##0.00_);_(* (#,##0.00);_(* \"-\"??_);_(@_)",
     *  45     "_(\"$\"* #,##0.00_);_(\"$\"* (#,##0.00);_(\"$\"* \"-\"??_);_(@_)",
     *  46     "mm:ss",
     *  47     "[h]:mm:ss",
     *  48     "mm:ss.0",
     *  49     "##0.0E+0",
     *  50     "@"
     *
     * {@see {@link org.apache.poi.ss.usermodel.BuiltinFormats} }
     *
     * @param workbook the workbook of our template
     */
    private Map<String, List<Map<String, Object>>> setDataFormatStyles(final XSSFWorkbook workbook, final Map<String, List<Map<String, Object>>> xlsParameters) {
        Map<String, List<Map<String, Object>>> xlsParametersTransformed = new HashMap<>();
        if (xlsParameters.size() != 0) {
            int numbersOfSheet = workbook.getNumberOfSheets();
            for (int index = 0; index < numbersOfSheet; index++) {
                XSSFSheet sheet = workbook.getSheetAt(index);
                List<Map<String, Object>> dataSheetParameter = xlsParameters.get(sheet.getSheetName());
                ofNullable(dataSheetParameter).filter(maps -> !maps.isEmpty()).ifPresent(maps -> {
                    defineColumnTypesForGridCommentsInExcel(sheet, dataSheetParameter);
                    xlsParametersTransformed.put(sheet.getSheetName(), transformData(dataSheetParameter));
                });
            }
        }
        return xlsParametersTransformed;
    }

    /**
     * todo : Should be removed in the future
     *
     * @param dataSheetParameter data sheet
     * @return the updated data sheet
     */
    private List<Map<String, Object>> transformData(final List<Map<String, Object>> dataSheetParameter) {
        for (Map<String, Object> stringObjectMap : dataSheetParameter) {
            for (Map.Entry<String, Object> entry : stringObjectMap.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();
                if (value instanceof Date && value.getClass().isAssignableFrom(Date.class)) {
                    stringObjectMap.replace(key, dateTimeFormatter.format(((Date) value).toInstant()));
                } else if (value instanceof LocalDate && value.getClass().isAssignableFrom(LocalDate.class)) {
                    stringObjectMap.replace(key, dateTimeFormatter.format(((LocalDate) value)));
                } else if (value instanceof LocalDateTime && value.getClass().isAssignableFrom(LocalDateTime.class)) {
                    stringObjectMap.replace(key, dateTimeFormatter.format(((LocalDateTime) value)));
                } else if (value instanceof Timestamp && value.getClass().isAssignableFrom(Timestamp.class)) {
                    stringObjectMap.replace(key, dateTimeFormatter.format(((Timestamp) value).toInstant()));
                } else if ((value instanceof Double && value.getClass().isAssignableFrom(Double.class)) ||
                           (value instanceof Float && value.getClass().isAssignableFrom(Float.class)) ||
                           (value instanceof BigDecimal && value.getClass().isAssignableFrom(BigDecimal.class))
                ) {
                    stringObjectMap.replace(key, df.format((value)));
                }
            }
        }
        return dataSheetParameter;
    }

    /**
     * for (int rowIndex = 0; rowIndex < dataSheetParameter.size(); rowIndex++) {
     *                                     int finalI = i;
     *                                     int finalRowIndex = rowIndex;
     *                                     ofNullable(sheet.getRow(finalRowIndex)).ifPresentOrElse(row -> ofNullable(row.getCell(finalI))
     *                                             .ifPresentOrElse(xssfCell -> xssfCell.getCellStyle().setDataFormat(dataFmt), () ->
     *                                                 row.createCell(finalI).getCellStyle().setDataFormat(dataFmt)
     *                                             ), () -> sheet.createRow(finalRowIndex).createCell(finalI).getCellStyle().setDataFormat(dataFmt)
     *                                     );
     *
     *
     *                                     short dataFmt = workbook.createDataFormat().getFormat(defineHeaderType(headers.get(i), dataSheetParameter));
     *                                 CellStyle xssfCellStyle = workbook.createCellStyle();
     *                                 xssfCellStyle.setDataFormat(dataFmt);
     *                                 sheet.setDefaultColumnStyle(i, xssfCellStyle);
     *
     * @param sheet the sheet of the {@link Workbook workbook}
     * @param dataSheetParameter the data parameters {@link Map map}
     */
    private void defineColumnTypesForGridCommentsInExcel(final XSSFSheet sheet, final List<Map<String, Object>> dataSheetParameter) {
        for (Row row : sheet) {
            for (Cell cell : row) {
                Comment comment = cell.getCellComment();
                ofNullable(comment)
                        .filter(comment1 -> comment1.getString().getString().contains(JX_GRID))
                        .ifPresent(comment1 -> {
                            List<String> formatCells = new ArrayList<>();
                            List<String> headers = new ArrayList<>(dataSheetParameter.get(0).keySet());
                            int columnIndex = cell.getColumnIndex();
                            for (String header : headers) {
                                String columnName = convertNumToColString(columnIndex == 0 ? headers.size() - 1 : headers.size() - 1 + columnIndex);
                                ofNullable(defineHeaderDescType(header, dataSheetParameter)).ifPresent(s -> formatCells.add(format("%s:%s1", s, columnName)));
                                columnIndex++;
                            }
                            XSSFRichTextString richTextString = (XSSFRichTextString) comment1.getString();
                            richTextString.setString(format("%s formatCells=\"%s\")", richTextString.getString().substring(0, comment1.getString().getString().lastIndexOf(")")), join(",", formatCells)));
                            log.info("Rich text of this grid is : {}", richTextString.getString());
                        });
            }
        }
    }

    private String defineHeaderDescType(final String columnName, final List<Map<String, Object>> xlsParametersColumn) {
        Optional<Map<String, Object>> mapOptional =
                xlsParametersColumn.stream().filter(stringObjectMap -> stringObjectMap.get(columnName) != null)
                        .findFirst();

        if (mapOptional.isPresent()) {
            Object value = mapOptional.get().get(columnName);
            if (value.getClass().isAssignableFrom(Long.class) || value.getClass().isAssignableFrom(Integer.class) ||
                    value.getClass().isAssignableFrom(Short.class)
            ) {
                return NUMBER.getType();
            } else if (value.getClass().isAssignableFrom(Date.class) || value.getClass().isAssignableFrom(LocalDate.class) ||
                    value.getClass().isAssignableFrom(LocalDateTime.class) || value.getClass().isAssignableFrom(Timestamp.class)) {
                return DATE.getType();
            } else if (value.getClass().isAssignableFrom(Double.class) || value.getClass().isAssignableFrom(Float.class) ||
                    value.getClass().isAssignableFrom(BigDecimal.class)) {
                return BIG_DECIMAL.getType();
            }
        }
        return null;
    }

    @Deprecated
    private String defineHeaderType(final String columnName, final List<Map<String, Object>> xlsParametersColumn) {
        Optional<Map<String, Object>> mapOptional =
                xlsParametersColumn.stream().filter(stringObjectMap -> stringObjectMap.get(columnName) != null)
                        .findFirst();

        if (mapOptional.isPresent()) {
            Object value = mapOptional.get().get(columnName);
            if (value.getClass().isAssignableFrom(Long.class) || value.getClass().isAssignableFrom(Integer.class) ||
                       value.getClass().isAssignableFrom(Short.class)
            ) {
                return NUMBER_FORMAT;
            } else if (value.getClass().isAssignableFrom(Date.class) || value.getClass().isAssignableFrom(LocalDate.class) ||
                    value.getClass().isAssignableFrom(LocalDateTime.class) || value.getClass().isAssignableFrom(Timestamp.class)) {
                return M_D_YY_H_MM;
            } else if (value.getClass().isAssignableFrom(Double.class) || value.getClass().isAssignableFrom(Float.class) ||
                    value.getClass().isAssignableFrom(BigDecimal.class)) {
                return NUMBER_DECIMAL;
            }
        }
        return TEXT;
    }
}
