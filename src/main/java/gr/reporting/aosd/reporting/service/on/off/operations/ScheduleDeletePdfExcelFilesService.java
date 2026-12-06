package gr.reporting.aosd.reporting.service.on.off.operations;

import gr.reporting.aosd.reporting.error.handling.ReportingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.Objects;

import static gr.reporting.aosd.reporting.error.handling.ErrorMessage.EXCEPTION_READING_WRITING_FILE;
import static gr.reporting.aosd.reporting.utils.FileUtils.isWindows;
import static java.util.Arrays.stream;
import static java.util.Optional.ofNullable;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;

@Service
@Slf4j
@RequiredArgsConstructor
public class ScheduleDeletePdfExcelFilesService {

    private static final String EXCEL = "xlsx";
    private static final String PDF = "pdf";

    @Value("${curl.zip.path.windows}")
    private String curlPathInstallationWin;
    @Value("${curl.zip.path.linux}")
    private String curlPathInstallationLinux;

    /**
     * This expression will run the task at 6:00 AM and 9:00 PM every day.
     */
    @Scheduled(cron = "0 6,21 * * * *")
    //@Scheduled(fixedDelay = 60_000)
    public void deletePdfExcelFilesFromTmp() {
        log.info("Executing following delete of files.");
        File file = new File(isWindows() ? curlPathInstallationWin : curlPathInstallationLinux);
        File[] files = ofNullable(file.listFiles((f, p) -> p.toLowerCase().endsWith(EXCEL) || p.toLowerCase().endsWith(PDF)))
                .orElseThrow(() -> new ReportingException(INTERNAL_SERVER_ERROR, EXCEPTION_READING_WRITING_FILE));
        stream(files).filter(Objects::nonNull).forEach(File::delete);
    }
}
