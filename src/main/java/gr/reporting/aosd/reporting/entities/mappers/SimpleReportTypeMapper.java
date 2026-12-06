package gr.reporting.aosd.reporting.entities.mappers;

import static org.mapstruct.InjectionStrategy.CONSTRUCTOR;
import static org.mapstruct.factory.Mappers.getMapper;

import gr.reporting.aosd.reporting.controller.response.SimpleReportTypeResponse;
import gr.reporting.aosd.reporting.entities.SimpleReportType;
import java.util.Set;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring",
        builder = @Builder(disableBuilder = true),
        uses = { ReportDataDetailsMapper.class },
        injectionStrategy = CONSTRUCTOR)
public interface SimpleReportTypeMapper {

    ReportDataDetailsMapper reportDataDetailsMapper = getMapper(ReportDataDetailsMapper.class);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "requestingUser", source = "requestingUser")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "requestDate", source = "requestDate")
    @Mapping(target = "reportDataDetailsResponse", expression = "java(reportDataDetailsMapper.reportDataDetailsToReportDataDetailsResponse(simpleReportType.getReportDataDetails()))")
    SimpleReportTypeResponse simpleReportTypeToSimpleReportTypeResponse(SimpleReportType simpleReportType);

    Set<SimpleReportTypeResponse> simpleReportTypesToSimpleReportTypeResponses(
            Set<SimpleReportType> simpleReportTypes);
}
