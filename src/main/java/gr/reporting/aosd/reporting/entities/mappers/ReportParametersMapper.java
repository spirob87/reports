package gr.reporting.aosd.reporting.entities.mappers;

import static org.mapstruct.InjectionStrategy.CONSTRUCTOR;

import gr.reporting.aosd.reporting.controller.response.ReportParametersResponse;
import gr.reporting.aosd.reporting.entities.ReportParameters;
import java.util.Set;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring",
        builder = @Builder(disableBuilder = true),
        injectionStrategy = CONSTRUCTOR)
public interface ReportParametersMapper {

    @Mapping(target = "id", source = "id")
    @Mapping(target = "parameter", source = "parameter")
    @Mapping(target = "grid", source = "grid")
    ReportParametersResponse reportParametersToReportParametersResponse(ReportParameters reportParameters);

    Set<ReportParametersResponse> reportParametersToReportParametersResponses(Set<ReportParameters> reportParameters);
}
