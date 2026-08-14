package org.example.backend.exception;

import org.example.backend.common.result.CodeEnum;
import org.example.backend.common.result.Result;
import org.springframework.dao.DataAccessException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(final BusinessException exception) {
        return Result.error(exception.getCode(), exception.getMessage());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public Result<Void> handleValidationException(final Exception exception) {
        return Result.error(CodeEnum.BAD_REQUEST);
    }

    @ExceptionHandler(DataAccessException.class)
    public Result<Void> handleDataAccessException(final DataAccessException exception) {
        return Result.error(CodeEnum.SERVER_ERROR);
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(final Exception exception) {
        return Result.error(CodeEnum.SERVER_ERROR);
    }
}
