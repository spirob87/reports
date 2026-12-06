package gr.reporting.aosd.reporting.entities.mappers;

import static org.mapstruct.InjectionStrategy.CONSTRUCTOR;
import static org.mapstruct.factory.Mappers.getMapper;

import gr.reporting.aosd.reporting.controller.response.ReportDataDetailsResponse;
import gr.reporting.aosd.reporting.entities.ReportDataDetails;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring",
        builder = @Builder(disableBuilder = true),
        uses = { InputTypeMapper.class, CriteriaFieldDefinitionMapper.class, ReportParametersMapper.class },
        injectionStrategy = CONSTRUCTOR)
public interface ReportDataDetailsMapper {

    InputTypeMapper inputTypeMapper = getMapper(InputTypeMapper.class);
    CriteriaFieldDefinitionMapper criteriaFieldDefinitionMapper = getMapper(
            CriteriaFieldDefinitionMapper.class);
    ReportParametersMapper reportParametersMapper = getMapper(ReportParametersMapper.class);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "sql", source = "sql")
    @Mapping(target = "inputTypeResponses", expression = "java(inputTypeMapper.namedParametersToInputTypeResponses(reportDataDetails.getNamedParameters()))")
    @Mapping(target = "criteriaFieldDefinitionResponses", expression = "java(criteriaFieldDefinitionMapper.andOperationsToCriteriaFieldDefinitionResponses(reportDataDetails.getAndOperations()))")
    @Mapping(target = "reportParametersResponses", expression = "java(reportParametersMapper.reportParametersToReportParametersResponses(reportDataDetails.getReportParameters()))")
    ReportDataDetailsResponse reportDataDetailsToReportDataDetailsResponse(ReportDataDetails reportDataDetails);
}
