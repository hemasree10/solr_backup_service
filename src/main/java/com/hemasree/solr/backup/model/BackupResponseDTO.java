package com.hemasree.solr.backup.model;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BackupResponseDTO {

    private int statusCode;
    private String message;
    private String solrResponse;
}
