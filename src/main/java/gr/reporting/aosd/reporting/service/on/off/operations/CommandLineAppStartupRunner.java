package gr.reporting.aosd.reporting.service.on.off.operations;

import com.itextpdf.text.pdf.BaseFont;
import gr.reporting.aosd.reporting.error.handling.ReportingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.ArchiveEntry;
import org.apache.commons.compress.archivers.ArchiveException;
import org.apache.commons.compress.archivers.ArchiveInputStream;
import org.apache.commons.compress.archivers.ArchiveStreamFactory;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.util.*;

import static com.itextpdf.text.FontFactory.getFont;
import static com.itextpdf.text.FontFactory.register;
import static gr.reporting.aosd.reporting.error.handling.ErrorMessage.OWNCLOUD_INSTALLATION;
import static gr.reporting.aosd.reporting.error.handling.ErrorMessage.EXCEPTION_READING_WRITING_FILE;
import static gr.reporting.aosd.reporting.error.handling.ErrorMessage.OWNCLOUD_INSTALLATION_IO;
import static gr.reporting.aosd.reporting.utils.FileUtils.isWindows;
import static java.lang.String.format;
import static java.lang.System.getProperty;
import static java.nio.file.Files.*;
import static java.nio.file.Paths.get;
import static java.nio.file.attribute.PosixFilePermission.*;
import static org.apache.commons.compress.archivers.ArchiveStreamFactory.ZIP;
import static org.apache.commons.compress.utils.IOUtils.copy;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommandLineAppStartupRunner implements CommandLineRunner {

    private static final String DOT = ".";

    private final GracefulShutDownOperation gracefulShutDownOperation;
    private final ArchiveStreamFactory archiveStreamFactory;
    private final ResourceLoader resourceLoader;
    @Value("${curl.zip.path.windows}")
    private String curlPathInstallationWin;
    @Value("${curl.zip.installation.windows.url}")
    private String curlZipInstallationWinUrl;
    @Value("${curl.zip.path.linux}")
    private String curlPathInstallationLinux;
    @Value("${curl.zip.installation.linux.url}")
    private String curlZipInstallationLinuxUrl;
    @Value("classpath:curl-8.4.0.zip")
    private Resource resourceCurlFile;

    private static final String CP_1253 = "CP1253";
    private static final String FILE_SEPARATOR = "file.separator";
    private static final String OPERATIONS_LINUX = "gr/reporting/aosd/reporting/service/on/off/operations";
    private static final String[] TTFs = new String[] {
            "Roboto-Black.ttf",
            "Roboto-BlackItalic.ttf",
            "Roboto-Bold.ttf",
            "Roboto-BoldItalic.ttf",
            "Roboto-Italic.ttf",
            "Roboto-Light.ttf",
            "Roboto-LightItalic.ttf",
            "Roboto-Medium.ttf",
            "Roboto-MediumItalic.ttf",
            "Roboto-Regular.ttf",
            "Roboto-Thin.ttf",
            "Roboto-ThinItalic.ttf"
    };
    private static Map<String, BaseFont> baseFonts = new HashMap<>();

    public BaseFont getBaseFont(String ttf) {
        return baseFonts.get(ttf);
    }

    @Override
    public void run(final String... args) {
        for (String ttf : TTFs) {
            baseFonts.put(ttf, createFontGreek(ttf));
        }
        if (isWindows()) {
            extractZip(curlZipInstallationWinUrl, curlPathInstallationWin);
        } else {
            extractZip(curlZipInstallationLinuxUrl, curlPathInstallationLinux);
        }
    }

    private void extractZip(final String curlZipInstallationUrl, final String curlPathInstallation) {
        log.info("Download and Extract {}", curlZipInstallationUrl);

        try {
            String targetDir = format("%s%s%s", curlPathInstallation, getProperty(FILE_SEPARATOR), curlZipInstallationUrl.substring(curlZipInstallationUrl.lastIndexOf(getProperty(FILE_SEPARATOR))+1, curlZipInstallationUrl.lastIndexOf(DOT)));
            Path path = get(curlPathInstallation);
            if (!exists(get(targetDir))) {
                extractZip(curlZipInstallationUrl, path);
            }
        } catch (Exception exception) {
            log.error("Error occured while installing curl", exception);
            gracefulShutDownOperation.shutdownContext();
        }
    }

    private void extractZip(final String curlZipInstallationUrl, final Path targetDir) {

        final String resourceLocation = Objects.requireNonNull(curlZipInstallationUrl,
                "curlZipInstallationUrl must not be null");

        try (InputStream inputStream = resourceLoader.getResource(resourceLocation).getInputStream();
             ArchiveInputStream<ZipArchiveEntry> archiveInputStream = archiveStreamFactory
                        .createArchiveInputStream(ZIP, inputStream)) {

            ArchiveEntry archiveEntry;
            while ((archiveEntry = archiveInputStream.getNextEntry()) != null) {
                Path path = get(targetDir.toString(), archiveEntry.getName());
                File file = path.toFile();
                if (archiveEntry.isDirectory()) {
                    if (!file.isDirectory()) {
                        boolean wasDirCreated = file.mkdirs();
                        logProperly(path, wasDirCreated);
                    }
                } else {
                    File parent = file.getParentFile();
                    if (!parent.isDirectory()) {
                        boolean wasDirCreated = parent.mkdirs();
                        logProperly(path, wasDirCreated);
                    }
                    try (OutputStream outputStream = newOutputStream(path)) {
                        copy(archiveInputStream, outputStream);
                    }
                }

                if (!isWindows()) {
                    Set<PosixFilePermission> posixFileAttributes = new HashSet<>();
                    posixFileAttributes.add(OWNER_READ);
                    posixFileAttributes.add(OWNER_WRITE);
                    posixFileAttributes.add(OWNER_EXECUTE);
                    posixFileAttributes.add(GROUP_EXECUTE);
                    posixFileAttributes.add(GROUP_WRITE);
                    posixFileAttributes.add(GROUP_READ);
                    posixFileAttributes.add(OTHERS_EXECUTE);
                    posixFileAttributes.add(OTHERS_WRITE);
                    posixFileAttributes.add(OTHERS_READ);
                    setPosixFilePermissions(path, posixFileAttributes);
                }
            }
        } catch (IOException e) {
            log.error(OWNCLOUD_INSTALLATION_IO.getError(), e);
            throw new ReportingException(INTERNAL_SERVER_ERROR, OWNCLOUD_INSTALLATION_IO, e);
        } catch (ArchiveException e) {
            log.error(OWNCLOUD_INSTALLATION.getError(), e);
            throw new ReportingException(INTERNAL_SERVER_ERROR, OWNCLOUD_INSTALLATION, e);
        }
    }

    private void logProperly(Path path, boolean wasDirCreated) {
        if (wasDirCreated) {
            log.trace("Extracted dir: {} was created", path.getFileName());
        } else {
            log.warn("Extracted dir: {} was{} created", path.getFileName(), " not");
        }
    }

    private BaseFont createFontGreek(final String ttf) {
        String fontPath;
        if (isWindows()) {
            URL url = Optional.ofNullable(CommandLineAppStartupRunner.class.getClassLoader().getResource(format("%s/%s", OPERATIONS_LINUX, ttf)))
                    .orElseThrow(() -> new ReportingException(INTERNAL_SERVER_ERROR, EXCEPTION_READING_WRITING_FILE));
            fontPath = url.getPath();
        } else {
            fontPath = format("%s%s%s", OPERATIONS_LINUX, getProperty(FILE_SEPARATOR), ttf);
        }
        String fontName = ttf.substring(0, ttf.lastIndexOf(DOT));
        log.info("path to the font: {}, font name: {}", fontPath, fontName);
        register(fontPath, fontName);
        return getFont(fontName, CP_1253, true).getBaseFont();
    }


}