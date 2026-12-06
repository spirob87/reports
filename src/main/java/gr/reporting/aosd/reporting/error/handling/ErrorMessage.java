package gr.reporting.aosd.reporting.error.handling;

import static java.lang.String.format;

public enum ErrorMessage {
    NON_EXISTENT_REPORT_TYPE("The Report Type with id: %s does not exist."),
    SAVE_FILE_REJECTION("saving file with key '%s' in S3 bucket '%s' rejected by S3. AWS error code=%s."),
    SAVE_FILE_INTERNAL_ERROR("saving file with key '%s' in S3 bucket '%s' failed, S3 internal error."),
    SAVE_FILE_AWS_ERROR_CODE("saving file with key '%s' in S3 bucket '%s' rejected by S3. AWS error code=%s."),
    CREATE_S3_BUCKET_REJECTION("creation of S3 bucket '%s' rejected by S3. AWS error code=%s."),
    CREATE_S3_BUCKET_ERROR("creation of S3 bucket '%s' failed, S3 internal error."),
    S3_NOT_FOUND("S3 bucket '%s' not found."),
    S3_DELETION_ERROR("deletion of S3 bucket '%s' rejected by S3. AWS error code=%s."),
    S3_DELETION_INTERNAL_ERROR("deletion of S3 bucket '%s' failed, S3 internal error."),
    S3_FILE_RETRIEVAL_ERROR("retrieving file with key '%s' from S3 bucket '%s' rejected by S3. AWS error code=%s."),
    S3_FILE_RETRIEVAL_INTERNAL_ERROR("retrieving file with key '%s' from S3 bucket '%s' failed, S3 internal error."),
    S3_DELETING_ERROR("deleting file with key '%s' from S3 bucket '%s' rejected by S3. AWS error code=%s."),
    SE_DELETING_INTERNAL_ERROR("deleting file with key '%s' from S3 bucket '%s' failed, S3 internal error."),
    EXCEL_ERROR_HEADER("Row and header data do not match."),
    EXCEPTION_READING_WRITING_FILE("Exception occurred while reading/writing the file."),
    EXCEL_DATA_TYPE_NOT_SUPPORTED("data type not supported :%s."),
    REPORT_EACH_SELECT_CLAUSE_SHOULD_BE_ACCOMPANIED_BY_A_FROM_CLAUSE("Each select clause should be accompanied by a from clause."),
    REPORT_TYPE_NOT_SUPPORTED("Not supported report type for :%s."),
    THE_PROVIDED_NAMED_PARAMETERS_SHOULD_BE_DEFINED("The provided named parameters should be provided via request: %s."),
    INDEX_QUERY_RESULT_COLUMN_OUT_OF_BOUNDS("The result column of row : %d and of report type with id : %d is out of bounds. The max column size of the row is : %d."),
    DATA_TYPE_PROVIDED_FOR_NAMED_PARAMETER_IS_NOT_CORRECT("The data type provided for the named parameter: %s is not correct."),
    REPORT_TYPE_ALREADY_EXISTENT("Simple Report Type with sql: %s already exists."),
    ERROR_HANDLING_OWNCLOUD_REQUEST("Error handling owncloud request for filepath : %s."),
    OWNCLOUD_PROCESS_INTERRUPTED("The request execution to the owncloud %s:%s, for handling request for filepath: %s, was interrupted unexpectedly."),
    OWNCLOUD_PROCESS_TERMINATED_WITH_ERROR("The request execution to the owncloud %s:%s, for handling request for filepath: %s, was terminated with errors unexpectedly."),
    OWNCLOUD_INSTALLATION("Owncloud installation faced some problem."),
    OWNCLOUD_INSTALLATION_IO("Owncloud installation IO faced some problem."),
    EXCEL_PROBLEM_EXPORT("Excel could not be exported due to an error."),
    INSUFFICIENT_REPORT_INPUT_PARAMETERS("You forgot to include data for parameter with name: %s."),
    REPORT_INPUT_PARAMETER_SHOULD_CONTAIN_VALUE("The report input parameter of the report type with template name: %s should contain a value."),
    ERROR_WHILE_DETERMINING_FILE_TYPE("ERROR: Unable to determine file type for %s due to exception."),
    UNKNOWN_REPORT_TYPE_TEMPLATE("Insufficient report type template: %s."),
    CONSTANT_AND_DB_REPORT_PARAMETERS_SHOULD_BE_DISJOINED("There are the following constant parameters that converge with db ones: %s for parameter with name: %s."),
    CONSTANT_AND_DB_REPORT_PARAMETERS_SHOULD_BE_DISJOINED_WITHOUT_PARAMETER("There are the following constant parameters that converge with db ones: %s."),
    MALFORMED_URL_TEMPLATE("Malformed url: %s."),
    WRONG_CRITERIA_SPECIFIED("Some wrong criteria where specified in the input with null value."),
    SPECIFIED_OPERATION_TYPE_NOT_PROPER("The specified operation type defined: %s is not the proper one for: %s."),
    NOT_ALL_NEEDED_CRITERIA_DEFINED("You have not defined all criteria. The criteria we did not find was for input parameter with name: %s."),
    DUPLICATE_REPORT_PARAMETER_DETECTED_ON_INPUT("Duplicate report parameter exists in the given input for document template id: %d."),
    INPUT_TYPE_PARAMETERS_NOT_DEFINED("Input type parameters are not properly defined: %s."),
    INPUT_TYPE_PARAMETER_NOT_DEFINED("Input type parameters are not properly defined: %s."),
    INSUFFICIENT_CRITERIA_DEFINED("The criteria with name : %s is insufficient."),
    JSON_PROCESSING_ERROR("Error converting Json: %s to object."),
    COLUMN_NOT_FIND_COLUMN_HEADER_FOR_TEMPLATE("Column header of data result for template with name: %s, not found."),
    PDF_GENERATION_FAILURE("Pdf with template name: %s could not be generated."),
    PDF_SET_PARAMETERS_FAILURE("Pdf parameter with name: %s failed to be set."),
    ERROR_RUNNING_SQL_QUERY("Error running sql query with error: %s."),
    ERROR_CONVERTING_FILE_SIZE_RESPONSE_LONG_TO_INT("Could not convert The file size : %d from long to integer and for this reason the result report could not be returned."),
    ERROR_DEFINING_PARAMETER_BECAUSE_IT_CONTAINS_TILDA("Parameter with name: %s should not contain tilda(`)."),
    EXTENSION_REPORT_ERROR("The specified report extension is not the proper one."),
    IMPROPER_PAPER_SHEET("Improper paper sheet."),
    PDF_ERROR_MESSAGE("PDF generation error."),
    COULD_NOT_PRINT_REPORT_WITHOUT_ANY_PAGE("Could not print report without page.");

    private final String error;

    ErrorMessage(final String error) {
        this.error = error;
    }

    public String getError(final Object... errorParams) {
        return format(error, errorParams);
    }
}
