package gr.reporting.aosd.reporting.controller.response;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileDataResponse implements Serializable {
    private byte[] blobData;
    private String fileName;
    private String absolutePath;
}
