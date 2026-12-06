package gr.reporting.aosd.reporting.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum FormatCells {
    BIG_DECIMAL("BigDecimal"),
    DATE("Date"),
    STRING("String"),
    NUMBER("Number"),
    TIME("Time"),
    DATETIME("DateTime"),
    BOOLEAN("Boolean"),
    CURRENCY("Currency"),
    PERCENTAGE("Percentage"),
    SCIENTIFIC("Scientific"),
    FRACTION("Fraction");

    private String type;
}
