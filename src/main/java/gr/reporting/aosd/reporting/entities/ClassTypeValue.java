package gr.reporting.aosd.reporting.entities;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ClassTypeValue {
    DATE(Date.class),
    TIMESTAMP(Timestamp.class),
    DECIMAL(Float.class),
    INTEGER(Integer.class),
    LONG(Long.class),
    STRING(String.class),
    LIST(ArrayList.class);

    @NotBlank
    @NotNull
    private final Class cls;
}
