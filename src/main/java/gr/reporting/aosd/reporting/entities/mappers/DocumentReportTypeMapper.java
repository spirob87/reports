package gr.reporting.aosd.reporting.entities.mappers;

import static org.mapstruct.InjectionStrategy.CONSTRUCTOR;
import static org.mapstruct.factory.Mappers.getMapper;

import gr.reporting.aosd.reporting.controller.response.DocumentReportTypeResponse;
import gr.reporting.aosd.reporting.entities.DocumentReportType;
import java.util.List;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring",
        builder = @Builder(disableBuilder = true),
        uses = { ReportParametersMapper.class },
        injectionStrategy = CONSTRUCTOR)
public interface DocumentReportTypeMapper {

    ReportParametersMapper reportParametersMapper = getMapper(ReportParametersMapper.class);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "requestingUser", source = "requestingUser")
    @Mapping(target = "requestDate", source = "requestDate")
    @Mapping(target = "templateName", source = "templateName")
    @Mapping(target = "reportParameters", expression = "java(reportParametersMapper.reportParametersToReportParametersResponses(documentReportType.getReportParameters()))")
    DocumentReportTypeResponse documentReportTypeToDocumentReportTypeResponse(DocumentReportType documentReportType);

    List<DocumentReportTypeResponse> documentReportTypeToDocumentReportTypeResponses(List<DocumentReportType> documentReportTypes);
}
