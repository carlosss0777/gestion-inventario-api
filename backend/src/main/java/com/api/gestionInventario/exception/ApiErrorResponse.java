package com.api.gestionInventario.exception;

import java.util.List;

import lombok.Builder;
import lombok.Getter;

@Getter 
@Builder 
public class ApiErrorResponse {
    private int status;
    
    private String code;

    private String message;

    private String path;

    private List<ApiFieldError> errors;
}
