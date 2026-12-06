package gr.reporting.aosd.reporting.entities.mappers;

import static org.mapstruct.InjectionStrategy.CONSTRUCTOR;

import gr.reporting.aosd.reporting.controller.response.CriteriaFieldDefinitionResponse;
import gr.reporting.aosd.reporting.entities.CriteriaFieldDefinition;
import gr.reporting.aosd.reporting.entities.ReportDataDetails;
import java.util.Set;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring",
        builder = @Builder(disableBuilder = true),
        injectionStrategy = CONSTRUCTOR)
public interface CriteriaFieldDefinitionMapper {

    CriteriaFieldDefinitionResponse criteriaFieldDefinitionToCriteriaFieldDefinitionResponse(
            ReportDataDetails reportDataDetails);

    Set<CriteriaFieldDefinitionResponse> andOperationsToCriteriaFieldDefinitionResponses(
            Set<CriteriaFieldDefinition> reportDataDetails);
}
