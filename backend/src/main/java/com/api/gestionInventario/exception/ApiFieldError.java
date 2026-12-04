package com.api.gestionInventario.exception;

import lombok.Builder;
import lombok.Getter;

@Getter 
@Builder 
public class ApiFieldError {
    private String field;
    private String message;
}
