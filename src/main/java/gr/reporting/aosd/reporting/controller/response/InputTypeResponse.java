package gr.reporting.aosd.reporting.controller.response;

import gr.reporting.aosd.reporting.entities.ClassTypeValue;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InputTypeResponse implements Serializable {

    private Long id;
    private String namedParameter;
    private ClassTypeValue classTypeValue;
}
