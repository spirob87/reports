package gr.reporting.aosd.reporting.controller;

import static org.springframework.http.HttpStatus.NO_CONTENT;
import static org.springframework.http.MediaType.*;

import gr.reporting.aosd.reporting.controller.request.DocumentReportTypeRequest;
import gr.reporting.aosd.reporting.controller.request.SimpleReportTypeRequest;
import gr.reporting.aosd.reporting.controller.response.DocumentReportTypeResponse;
import gr.reporting.aosd.reporting.controller.response.SimpleReportTypeResponse;
import gr.reporting.aosd.reporting.entities.DocumentReportType;
import gr.reporting.aosd.reporting.service.ReportTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping(value = "/report/types", produces = APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "reportTypeController", description = "Report type controller for managing CRUD of ReportTypes")
public class ReportTypeController {

    private final ReportTypeService reportTypeService;

    @Operation(summary = "Get document report types")
    @ApiResponse(responseCode = "200", description = "Get document report types", content = @Content(mediaType = APPLICATION_JSON_VALUE))
    @GetMapping(value = "/template", produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<List<DocumentReportTypeResponse>> getDocumentReportTypes() {
        log.info("Get document report types");
        return ResponseEntity.ok(reportTypeService.findDocumentReportTypes());
    }

    @Operation(summary = "Get report type id by template name for a document")
    @ApiResponse(responseCode = "200", description = "Get report type id By template name for a document", content = @Content(mediaType = APPLICATION_JSON_VALUE))
    @GetMapping(value = "/template/{name}", produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<List<DocumentReportType>> getReportType(
            final @PathVariable("name") @Parameter(description = "Template name of the Report Type for a document") String name) {
        log.info("Get Application details for name: {} ", name);
        return ResponseEntity.ok(reportTypeService.findReportTypeByName(name));
    }

    @Operation(summary = "Get simple report types")
    @ApiResponse(responseCode = "200", description = "Get report data details", content = @Content(mediaType = APPLICATION_JSON_VALUE))
    @GetMapping(value = "/simple", produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SimpleReportTypeResponse>> getSimpleReportDataDetails() {
        log.info("Get simple report data details");
        return ResponseEntity.ok(reportTypeService.findSimpleReportDataDetails());
    }

    @Operation(summary = "Create simple report type")
    @ApiResponse(responseCode = "200", description = "Create report type", content = @Content(mediaType = APPLICATION_JSON_VALUE))
    @PostMapping(value = "/simple", produces = APPLICATION_JSON_VALUE, consumes = APPLICATION_JSON_VALUE)
    public ResponseEntity<SimpleReportTypeRequest> createReportType(
            final @RequestBody @Valid SimpleReportTypeRequest simpleReportTypeRequest) {
        log.info("Create report type : {}", simpleReportTypeRequest);
        return ResponseEntity
                .ok(reportTypeService.createOrUpdateReportType(simpleReportTypeRequest));
    }

    @Operation(summary = "Create document report type")
    @ApiResponse(responseCode = "200", description = "Create document report type", content = @Content(mediaType = APPLICATION_JSON_VALUE))
    @PostMapping(value = "/template", produces = APPLICATION_JSON_VALUE, consumes = { MULTIPART_FORM_DATA_VALUE})
    public ResponseEntity<DocumentReportTypeRequest> createReportType(
            final @ModelAttribute @Valid DocumentReportTypeRequest documentReportType
    ) {
        log.info("Create document report type : {}", documentReportType);
        return ResponseEntity.ok(reportTypeService.createOrUpdateReportType(documentReportType));
    }

    @Operation(summary = "Delete simple report type by id")
    @ApiResponse(responseCode = "200", description = "Delete simple report type", content = @Content(mediaType = APPLICATION_JSON_VALUE))
    @DeleteMapping(value = "/simple/{id}")
    public ResponseEntity<Void> deleteSimpleReportType(
            final @PathVariable("id") @Parameter(description = "The simple report type id") long id) {
        log.info("delete report type by id : {}", id);
        reportTypeService.deleteReportType(id, false);
        return new ResponseEntity<>(NO_CONTENT);
    }

    @Operation(summary = "Delete document report type by id")
    @ApiResponse(responseCode = "200", description = "Delete document report type", content = @Content(mediaType = APPLICATION_JSON_VALUE))
    @DeleteMapping(value = "/template/{id}")
    public ResponseEntity<Void> deleteDocumentReportType(
            final @PathVariable("id") @Parameter(description = "The document report type id") long id) {
        log.info("delete report type by id : {}", id);
        reportTypeService.deleteReportType(id, true);
        return new ResponseEntity<>(NO_CONTENT);
    }

}
