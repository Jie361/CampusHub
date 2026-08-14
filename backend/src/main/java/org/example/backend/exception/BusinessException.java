package org.example.backend.exception;

import org.example.backend.common.result.CodeEnum;

public class BusinessException extends RuntimeException {

    private final Integer code;

    public BusinessException(final CodeEnum codeEnum) {
        super(codeEnum.getMessage());
        this.code = codeEnum.getCode();
    }

    public BusinessException(final Integer code, final String message) {
        super(message);
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }
}
