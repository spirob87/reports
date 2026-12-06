package gr.reporting.aosd.reporting.controller.request;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class NamedParameterValue implements Serializable {

    private String namedParameter;
    private Object value;
}
