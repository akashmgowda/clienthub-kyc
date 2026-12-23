package com.clienthub.kyc.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import java.util.Map;
@RestControllerAdvice
public class KycConflictHandler {
 @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
 @ResponseStatus(HttpStatus.CONFLICT)
 public Map<String,String> conflict(){return Map.of("message","Application changed concurrently; reload and retry");}
}
