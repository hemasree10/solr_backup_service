package com.hemasree.solr.backup.Exceptions;

import com.hemasree.solr.backup.model.BackupResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


@RestControllerAdvice
public class BackupExceptionHandler {

    @ExceptionHandler(BackupException.class)
    public ResponseEntity<BackupResponseDTO> handleBackupNotFoundException(BackupException ex){
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new BackupResponseDTO(500, ex.getMessage(), null));

    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<BackupResponseDTO> handleIllegalArgumentException(IllegalArgumentException ex){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new BackupResponseDTO(400, ex.getMessage(), null));
    }
}

