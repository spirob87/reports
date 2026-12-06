package gr.reporting.aosd.reporting.entities.mappers;

import static org.mapstruct.InjectionStrategy.CONSTRUCTOR;

import gr.reporting.aosd.reporting.controller.response.InputTypeResponse;
import gr.reporting.aosd.reporting.entities.InputType;
import java.util.Set;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring",
        builder = @Builder(disableBuilder = true),
        injectionStrategy = CONSTRUCTOR)
public interface InputTypeMapper {

    InputTypeResponse inputTypeToInputTypeResponse(InputType inputType);

    Set<InputTypeResponse> namedParametersToInputTypeResponses(Set<InputType> inputTypes);
}
