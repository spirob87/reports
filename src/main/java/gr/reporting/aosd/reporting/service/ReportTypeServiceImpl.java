package gr.reporting.aosd.reporting.service;

import static gr.reporting.aosd.reporting.error.handling.ErrorMessage.EXCEPTION_READING_WRITING_FILE;
import static gr.reporting.aosd.reporting.error.handling.ErrorMessage.NON_EXISTENT_REPORT_TYPE;
import static gr.reporting.aosd.reporting.error.handling.ErrorMessage.REPORT_TYPE_ALREADY_EXISTENT;
import static java.time.LocalDateTime.now;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;

import gr.reporting.aosd.reporting.controller.request.CriteriaFieldDefinitionRequest;
import gr.reporting.aosd.reporting.controller.request.DocumentReportTypeRequest;
import gr.reporting.aosd.reporting.controller.request.InputTypeRequest;
import gr.reporting.aosd.reporting.controller.request.ReportDataDetailsRequest;
import gr.reporting.aosd.reporting.controller.request.ReportParametersRequest;
import gr.reporting.aosd.reporting.controller.request.SimpleReportTypeRequest;
import gr.reporting.aosd.reporting.controller.response.DocumentReportTypeResponse;
import gr.reporting.aosd.reporting.controller.response.ReportParametersResponse;
import gr.reporting.aosd.reporting.controller.response.SimpleReportTypeResponse;
import gr.reporting.aosd.reporting.entities.CriteriaFieldDefinition;
import gr.reporting.aosd.reporting.entities.DocumentReportType;
import gr.reporting.aosd.reporting.entities.InputType;
import gr.reporting.aosd.reporting.entities.ReportDataDetails;
import gr.reporting.aosd.reporting.entities.ReportParameters;
import gr.reporting.aosd.reporting.entities.SimpleReportType;
import gr.reporting.aosd.reporting.entities.mappers.DocumentReportTypeMapper;
import gr.reporting.aosd.reporting.entities.mappers.ReportDataDetailsMapper;
import gr.reporting.aosd.reporting.entities.mappers.SimpleReportTypeMapper;
import gr.reporting.aosd.reporting.error.handling.ReportingException;
import gr.reporting.aosd.reporting.repository.CriteriaFieldDefinitionRepository;
import gr.reporting.aosd.reporting.repository.DocumentReportTypeRepository;
import gr.reporting.aosd.reporting.repository.InputTypeRepository;
import gr.reporting.aosd.reporting.repository.ReportDataDetailsRepository;
import gr.reporting.aosd.reporting.repository.ReportParametersRepository;
import gr.reporting.aosd.reporting.repository.SimpleReportTypeRepository;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ReportTypeServiceImpl implements ReportTypeService {

    private final SimpleReportTypeRepository simpleReportTypeRepository;
    private final DocumentReportTypeRepository documentReportTypeRepository;
    private final CriteriaFieldDefinitionRepository criteriaFieldDefinitionRepository;
    private final ReportDataDetailsRepository reportDataDetailsRepository;
    private final InputTypeRepository inputTypeRepository;
    private final ReportParametersRepository reportParametersRepository;
    private final SimpleReportTypeMapper simpleReportTypeMapper;
    private final DocumentReportTypeMapper documentReportTypeMapper;
    private final ReportDataDetailsMapper reportDataDetailsMapper;

    @Transactional
    @Override
    public List<SimpleReportTypeResponse> findSimpleReportDataDetails() {
        log.info("Get all the simple report types");
        return new ArrayList<>(simpleReportTypeMapper.simpleReportTypesToSimpleReportTypeResponses(new HashSet<>(simpleReportTypeRepository.findAll())));
    }

    @Transactional
    @Override
    public List<DocumentReportType> findReportTypeByName(final String name) {
        log.info("Get the report type of id: {}", name);
        return documentReportTypeRepository.findByTemplateName(name);
    }

    @Transactional
    @Override
    public List<DocumentReportTypeResponse> findDocumentReportTypes() {
        log.info("Get all the document report types");

        List<DocumentReportType> documentReportTypes = documentReportTypeRepository.findAllDetailed();
        List<DocumentReportTypeResponse> documentReportTypeResponses =
                documentReportTypeMapper.documentReportTypeToDocumentReportTypeResponses(documentReportTypes);

        for (DocumentReportTypeResponse documentReportType : documentReportTypeResponses) {
            Set<ReportParametersResponse> reportParameters = documentReportType.getReportParameters();
            for (ReportParametersResponse reportParametersItem : reportParameters) {
                reportDataDetailsRepository.findByIdAndParameter(documentReportType.getId(), reportParametersItem.getParameter())
                    .ifPresent(reportDataDetails ->
                        reportParametersItem.setReportDataDetailsResponse(reportDataDetailsMapper.reportDataDetailsToReportDataDetailsResponse(
                                reportDataDetails
                        )));
            }
        }

        return documentReportTypeResponses;
    }

    @Override
    public SimpleReportTypeRequest createOrUpdateReportType(final SimpleReportTypeRequest simpleReportType) {
        log.info("Created new Report Type: {}", simpleReportType);
        Optional<ReportDataDetails> reportDataDetailsOptional = reportDataDetailsRepository
                .findBySql(simpleReportType.getReportDataDetails().getSql());

        simpleReportType.setRequestingUser("user");

        if (reportDataDetailsOptional.isPresent()) {
            log.error(REPORT_TYPE_ALREADY_EXISTENT
                    .getError(reportDataDetailsOptional.get().getSql()));
            throw new ReportingException(INTERNAL_SERVER_ERROR, REPORT_TYPE_ALREADY_EXISTENT,
                    reportDataDetailsOptional.get().getSql());
        }

        ReportDataDetailsRequest reportDataDetailsInput = simpleReportType.getReportDataDetails();
        Set<InputTypeRequest> inputTypeSet = reportDataDetailsInput.getNamedParameters();
        Set<CriteriaFieldDefinitionRequest> criteriaFieldDefinitionSet = reportDataDetailsInput
                .getAndOperations();

        final ReportDataDetails reportDataDetailsDb = reportDataDetailsRepository.save(
            Objects.requireNonNull(ReportDataDetails.builder()
                        .sql(reportDataDetailsInput.getSql())
                        .andOperations(new HashSet<>())
                        .namedParameters(new HashSet<>())
                .build())
        );
        updateInputTypesFromReportDetails(reportDataDetailsDb, inputTypeSet);
        updateCriteriaFieldDefinitions(reportDataDetailsDb, criteriaFieldDefinitionSet);

        simpleReportTypeRepository.save(
                Objects.requireNonNull(SimpleReportType.builder()
                        .description(simpleReportType.getDescription())
                        .reportExtension(simpleReportType.getReportExtension())
                        .requestingUser(simpleReportType.getRequestingUser())
                        .requestDate(now())
                        .reportDataDetails(reportDataDetailsDb)
                        .build())
        );

        return simpleReportType;
    }

    @Override
    public DocumentReportTypeRequest createOrUpdateReportType(final DocumentReportTypeRequest documentReportType) {
        log.info("Created new Report Type: {}", documentReportType);

        try {
            documentReportType.setRequestingUser("user");
                DocumentReportType documentReportTypeDb = Objects.requireNonNull(
                    documentReportTypeRepository.save(Objects.requireNonNull(DocumentReportType.builder()
                            .data(documentReportType.getFile().getBytes())
                            .description(documentReportType.getDescription())
                            .requestDate(now())
                            .templateName(documentReportType.getTemplateName())
                            .requestingUser(documentReportType.getRequestingUser())
                        .build())), "Unable to save document report type");

            for (ReportParametersRequest reportParameters : documentReportType.getReportParameters().getReportParameters()) {

                Optional<ReportDataDetails> reportDataDetailsOptional = reportDataDetailsRepository
                        .findBySql(reportParameters.getReportDataDetails().getSql());

                reportDataDetailsOptional.ifPresentOrElse(reportDataDetails ->
                        reportParametersRepository.save(Objects.requireNonNull(ReportParameters.builder()
                                .parameter(reportParameters.getParameter())
                                .grid(reportParameters.getGrid())
                                .reportDataDetails(reportDataDetails)
                                .documentReportType(documentReportTypeDb)
                                .build())), () -> {

                    ReportDataDetailsRequest reportDataDetailsInput = reportParameters
                            .getReportDataDetails();
                    Set<InputTypeRequest> inputTypesSet = reportParameters
                            .getReportDataDetails()
                            .getNamedParameters();
                    Set<CriteriaFieldDefinitionRequest> criteriaFieldDefinitionSet = reportParameters
                            .getReportDataDetails().getAndOperations();
                    final ReportDataDetails reportDataDetailsDb = reportDataDetailsRepository
                            .save(Objects.requireNonNull(ReportDataDetails.builder()
                                    .sql(reportDataDetailsInput.getSql())
                                    .andOperations(new HashSet<>())
                                    .namedParameters(new HashSet<>())
                                    .build(), "Unable to build report data details"));
                    updateInputTypesFromReportDetails(reportDataDetailsDb, inputTypesSet);
                    updateCriteriaFieldDefinitions(reportDataDetailsDb, criteriaFieldDefinitionSet);
                    reportParametersRepository.save(Objects.requireNonNull(ReportParameters.builder()
                            .parameter(reportParameters.getParameter())
                            .grid(reportParameters.getGrid())
                            .reportDataDetails(reportDataDetailsDb)
                            .documentReportType(documentReportTypeDb)
                            .build()));
                });
            }
            documentReportType.setFile(null);
            return documentReportType;
        } catch (IOException ioException) {
            log.error(EXCEPTION_READING_WRITING_FILE.getError(), ioException);
            throw new ReportingException(INTERNAL_SERVER_ERROR, EXCEPTION_READING_WRITING_FILE,
                    ioException);
        }
    }

    @Override
    public void deleteReportType(final long id, final boolean isDocument) {
        if (!isDocument) {
            SimpleReportType simpleReportType = simpleReportTypeRepository.findById(id).orElseThrow(
                    () -> new ReportingException(INTERNAL_SERVER_ERROR, NON_EXISTENT_REPORT_TYPE,
                            id));

            simpleReportTypeRepository.deleteById(Objects.requireNonNull(simpleReportType.getId()));
        } else {
            DocumentReportType documentReportType = documentReportTypeRepository.findById(id).orElseThrow(
                    () -> new ReportingException(INTERNAL_SERVER_ERROR, NON_EXISTENT_REPORT_TYPE,
                            id));

            for (ReportParameters reportParameters : documentReportType.getReportParameters()) {
                reportParametersRepository.deleteById(Objects.requireNonNull(reportParameters.getId()));
            }
            documentReportTypeRepository.deleteById(id);
        }
    }

    private void updateInputTypesFromReportDetails(
            final ReportDataDetails reportDataDetails,
            final Set<InputTypeRequest> inputTypes
    ) {
        updateInputTypes(reportDataDetails, inputTypes);
    }

    private void updateInputTypes(final ReportDataDetails reportDataDetails, final Set<InputTypeRequest> inputTypes) {
        if (inputTypes != null && !inputTypes.isEmpty()) {
            for (InputTypeRequest inputType : inputTypes) {
                Optional<InputType> inputTypeOptional =
                        inputTypeRepository
                                .findByClassTypeValueAndNamedParameter(inputType.getClassTypeValue(),
                                        inputType.getNamedParameter());

                inputTypeOptional.ifPresentOrElse(inputTypeItem -> {
                    inputTypeItem.getReportDataDetails().add(reportDataDetails);
                    inputTypeRepository.save(inputTypeItem);
                }, () -> {
                    InputType inputTypeDb = InputType.builder()
                            .classTypeValue(inputType.getClassTypeValue())
                            .namedParameter(inputType.getNamedParameter())
                            .build();
                    inputTypeDb.setReportDataDetails(new HashSet<>());
                    inputTypeDb.getReportDataDetails().add(reportDataDetails);
                    inputTypeRepository.save(inputTypeDb);
                });

            }
        }

    }

    private void updateCriteriaFieldDefinitions(
            final ReportDataDetails reportDataDetails,
            final Set<CriteriaFieldDefinitionRequest> andOperations) {
        if (andOperations != null && !andOperations.isEmpty()) {
            for (CriteriaFieldDefinitionRequest criteriaFieldDefinitionRequest : andOperations) {
                Optional<CriteriaFieldDefinition> criteriaFieldDefinitionOptional =
                        criteriaFieldDefinitionRepository
                                .findByClassTypeValueAndNamedParameterAndOperationType(
                                        criteriaFieldDefinitionRequest.getClassTypeValue(),
                                        criteriaFieldDefinitionRequest.getNamedParameter(),
                                        criteriaFieldDefinitionRequest.getOperationType()
                                );
                criteriaFieldDefinitionOptional.ifPresentOrElse(criteriaFieldDefinitionItem -> {
                    criteriaFieldDefinitionItem.getReportDataDetails().add(reportDataDetails);
                    criteriaFieldDefinitionRepository.save(criteriaFieldDefinitionItem);
                }, () -> {
                    HashSet<ReportDataDetails> reportDataDetailsSet = new HashSet<>();
                    reportDataDetailsSet.add(reportDataDetails);
                    CriteriaFieldDefinition criteriaFieldDefinitionDb = Objects.requireNonNull(
                            CriteriaFieldDefinition
                                    .builder()
                                    .classTypeValue(criteriaFieldDefinitionRequest.getClassTypeValue())
                                    .namedParameter(criteriaFieldDefinitionRequest.getNamedParameter())
                                    .operationType(criteriaFieldDefinitionRequest.getOperationType())
                                    .reportDataDetails(reportDataDetailsSet)
                                    .build(),
                            "Unable to build criteria field definition");
                    criteriaFieldDefinitionRepository.save(criteriaFieldDefinitionDb);
                });
            }
        }
    }
}
