package gr.reporting.aosd.reporting.utils;

import static java.lang.String.format;
import static java.lang.System.getProperty;
import static java.nio.file.Files.createTempFile;
import static java.util.UUID.randomUUID;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;

import gr.reporting.aosd.reporting.error.handling.ErrorMessage;
import gr.reporting.aosd.reporting.error.handling.ReportingException;
import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Date;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class FileUtils {

    private static final String OS_NAME = "os.name";
    private static final String WIN = "win";
    private static final char DASH = '-';
    private static final char UNDERSCORE = '_';
    private static final String FILENAME_FORMAT = "%d.%s";

    private FileUtils() {

    }

    public static boolean isWindows() {
        return getProperty(OS_NAME).toLowerCase().contains(WIN);
    }

    public static Path writeFile(final String fileExtension, final ByteArrayOutputStream reportBytes) {
        try {

            Path tempFile = getFilePath(fileExtension);

            try (FileOutputStream fos = new FileOutputStream(tempFile.toFile())) {
                fos.write(reportBytes.toByteArray());
            }

            return tempFile;
        } catch (IOException ioException) {
            log.error(ErrorMessage.EXCEL_PROBLEM_EXPORT.getError(), ioException);
            throw new ReportingException(INTERNAL_SERVER_ERROR, ErrorMessage.EXCEL_PROBLEM_EXPORT, ioException);
        }
    }

    public static Path getFilePath(final String fileExtension) throws IOException {
        String prefix = randomUUID().toString().replace(DASH, UNDERSCORE);
        long suffix = new Date().toInstant().toEpochMilli();
        return createTempFile(prefix, format(FILENAME_FORMAT, suffix, fileExtension));
    }
}
