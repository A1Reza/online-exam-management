package com.exammanagement.onlineexam.exception;

import com.exammanagement.onlineexam.dto.response.ApiErrorResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLException;
import java.util.Map;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class DatabaseIntegrityExceptionHandler {

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleIntegrityViolation(
            DataIntegrityViolationException exception
    ) {

        String sqlState = findSqlState(exception);

        String message;

        if ("23505".equals(sqlState)) {
            message = "A record with the same unique values already exists";

        } else if ("23503".equals(sqlState)) {
            message = "This operation conflicts with related records";

        } else {
            message = "The operation violates a database integrity constraint";
        }

        ApiErrorResponse response = new ApiErrorResponse(
                message,
                Map.of()
        );

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(response);
    }

    private String findSqlState(Throwable throwable) {

        Throwable current = throwable;

        while (current != null) {

            if (current instanceof SQLException sqlException) {

                String sqlState = sqlException.getSQLState();

                if (sqlState != null) {
                    return sqlState;
                }
            }

            current = current.getCause();
        }

        return null;
    }
}
/*
Why is this handler necessary?
PostgreSQL returns specific codes when database constraints are violated:

SQLSTATE	  Meaning	                      HTTP
 23505	    Unique Constraint violation	      409
 23503	    Foreign Key violation	          409

These codes are defined in the official PostgreSQL documentation.

For example, if two simultaneous requests attempt to add the same question to a test,
the database's unique constraint prevents the creation of duplicate records.
In such a case, Spring translates the error into a `DataIntegrityViolationException`,
and the new handler ensures a 409 response is returned.

Similarly, attempting to delete a record that has dependent records can trigger a foreign key violation,
 which is also handled by returning this same response.
*/
