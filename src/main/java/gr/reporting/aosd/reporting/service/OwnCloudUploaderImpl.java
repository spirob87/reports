package gr.reporting.aosd.reporting.service;

import gr.reporting.aosd.reporting.error.handling.ReportingException;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

import static gr.reporting.aosd.reporting.error.handling.ErrorMessage.*;
import static gr.reporting.aosd.reporting.utils.FileUtils.isWindows;
import static java.lang.String.format;
import static java.lang.String.join;
import static java.lang.System.getProperty;
import static java.lang.Thread.currentThread;
import static java.util.Base64.getEncoder;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;

@Slf4j
@Service
public class OwnCloudUploaderImpl implements OwnCloudUploader {

    private static final String TILDA = "`";
    private static final String AUTHORIZATION_BASIC_S = "\"Authorization: Basic %s\"";
    private static final String AUTHORIZATION_BASIC_S_WIN = "\"Authorization:`Basic`%s\"";
    private static final String URL_UPLOAD_TO_OWN_CLOUD = "curl --location --request PUT --insecure --header %s -T %s https://%s:%s/remote.php/dav/files/%s/";
    private static final String BASH_PREFIX = "/usr/bin/bash";
    private static final String BASH_OPT = "-c";
    private static final String SPACE_CHAR = " ";
    private static final String USERBANME_PASSWORD_TEMPLATE_OWNCLOUD = "%s:%s";
    private static final String WINDOWS_CURL_FOLDER_BIN_PATH = "%s\\bin\\%s";
    private static final String LINUX_CURL_FOLDER_BIN_PATH = "%s/%s";
    private static final String DOT_DELIMITER = ".";
    private static final String FILE_SEPARATOR = "file.separator";

    @Value("${curl.zip.path.windows}")
    private String curlPathInstallation;

    @Value("${curl.zip.installation.windows.url}")
    private String curlZipInstallationUrl;

    @Value("${curl.zip.path.linux}")
    private String curlPathInstallationLinux;

    @Value("${curl.zip.installation.linux.url}")
    private String curlZipInstallationLinuxUrl;

    @Value("${owncloud.username}")
    private String owncloudUsername;

    @Value("${owncloud.password}")
    private String owncloudPassword;

    @Value("${owncloud.host}")
    private String owncloudHost;

    @Value("${owncloud.port}")
    private String owncloudPort;

    @Override
    public void uploadFileToOwnCloud(final String filepath) {
        try {
            String[] commandParts;
            log.info("Uploading filepath: {} to Owncloud server...", filepath);
            String uploadCommandToOwncloud = format(getCurlInstallationPath(),
                    format(isWindows() ? AUTHORIZATION_BASIC_S_WIN : AUTHORIZATION_BASIC_S,
                            getEncoder().encodeToString(format(
                                    USERBANME_PASSWORD_TEMPLATE_OWNCLOUD, owncloudUsername, owncloudPassword
                            ).getBytes())),
                    filepath, owncloudHost, owncloudPort, owncloudUsername
            );

            if (!isWindows()) {
                commandParts = new String[3];
                commandParts[0] = BASH_PREFIX;
                commandParts[1] = BASH_OPT;
                commandParts[2] = format("%s", uploadCommandToOwncloud);
            } else {
                commandParts = uploadCommandToOwncloud.split(SPACE_CHAR);
                for (int i = 0; i < commandParts.length; i++) {
                    commandParts[i] = commandParts[i].replace(TILDA, SPACE_CHAR);
                }
            }

            log.info("upload command : {}", join(SPACE_CHAR, commandParts));
            Process process = new ProcessBuilder(commandParts).start();
            if (process.waitFor() != 0) {
                String errorMessage = OWNCLOUD_PROCESS_TERMINATED_WITH_ERROR.getError(owncloudHost, owncloudPort, filepath);
                log.error(errorMessage, new RuntimeException(readOutput(process.getErrorStream())));
            } else {
                log.info("Successful with following info message: {}", normalOutput(process.getInputStream()));
                log.info("Uploading filepath: {} to Owncloud server was successful", filepath);
            }
        } catch (InterruptedException e) {
            log.error(OWNCLOUD_PROCESS_INTERRUPTED.getError(owncloudHost, owncloudPort, filepath));
            currentThread().interrupt();
            throw new ReportingException(INTERNAL_SERVER_ERROR, OWNCLOUD_PROCESS_INTERRUPTED, e,
                    owncloudHost, owncloudPort, filepath);
        } catch (Exception exception) {
            log.error(ERROR_HANDLING_OWNCLOUD_REQUEST.getError(filepath));
            throw new ReportingException(INTERNAL_SERVER_ERROR, ERROR_HANDLING_OWNCLOUD_REQUEST,
                    exception,
                    filepath);
        }
    }

    @NotNull
    @NotBlank
    @NotEmpty
    private String normalOutput(final InputStream inputStream) throws IOException {
        return readOutput(inputStream);
    }

    private String readOutput(final InputStream inputStream) throws IOException {
        String line;
        String output = "";
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        while ((line = reader.readLine()) != null) {
            output = format("%s%s", output, line);
            output = format("%s%s", output, getProperty("line.separator"));
        }
        return output;
    }

    private String getCurlInstallationPath() {
        boolean isWindows = isWindows();
        if (isWindows) {
            String path = format("%s%s%s", curlPathInstallation, getProperty(FILE_SEPARATOR),
                    curlZipInstallationUrl.substring(curlZipInstallationUrl.lastIndexOf(getProperty(FILE_SEPARATOR)) + 1, curlZipInstallationUrl.lastIndexOf(DOT_DELIMITER)));
            return format(WINDOWS_CURL_FOLDER_BIN_PATH, path, URL_UPLOAD_TO_OWN_CLOUD);
        } else {
            String path = format("%s%s%s", curlPathInstallationLinux, getProperty(FILE_SEPARATOR),
                    curlZipInstallationLinuxUrl.substring(curlZipInstallationLinuxUrl.lastIndexOf(getProperty(FILE_SEPARATOR)) + 1, curlZipInstallationLinuxUrl.lastIndexOf(DOT_DELIMITER)));
            return format(LINUX_CURL_FOLDER_BIN_PATH, path, URL_UPLOAD_TO_OWN_CLOUD);
        }
    }

}
