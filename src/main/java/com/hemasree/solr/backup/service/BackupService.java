package com.hemasree.solr.backup.service;

import com.hemasree.solr.backup.Exceptions.BackupException;
import com.hemasree.solr.backup.model.BackupResponseDTO;
import org.springframework.beans.factory.annotation.Value;
import org.slf4j.Logger;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.slf4j.LoggerFactory;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class BackupService {

    private static final Logger log = LoggerFactory.getLogger(BackupService.class);


    public final RestTemplate restTemplate;

    @Value("${solr.base-url}")
    private String solrBaseUrl;

    @Value("${solr.userName}")
    private String solrUserName;

    @Value("${solr.password}")
    private String solrPassword;

    @Value("${backup.collectionName}")
    private String collectionName;

    @Value("${backup.backupName}")
    private String backupName;

    @Value("${backup.location}")
    private String location;

    @Value("${backup.asyncId}")
    private String asyncId;

    public BackupService(RestTemplate restTemplate){
        this.restTemplate=restTemplate;
    }

    public BackupResponseDTO triggerBackup(){
        validateConfigValues();

        String url = buildBackupUrl();

        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth(solrUserName,solrPassword);
        headers.setAccept(MediaType.parseMediaTypes("application/json"));

        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);
        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );

            if (!response.getStatusCode().is2xxSuccessful()){
                log.error("Backup failed for Collection:{}, status:{}, message:{}",
                        collectionName,
                        response.getStatusCode(),
                        response.getBody()
                );

                throw new BackupException("Backup failed with status:" + response.getStatusCode());
            }

            log.info("Backup triggered successfully for collection: {}", collectionName);
            log.debug("Backup response body: {}", response.getBody());

            return new BackupResponseDTO(
                    response.getStatusCode().value(),
                    "Backup request submitted successfully",
                    response.getBody()
            );

        } catch (Exception e) {
            log.error("Error during backup for collection: {}. Error: {}",
                    collectionName,
                    e.getMessage(),
                    e);
            throw new BackupException("Backup failed:" +e.getMessage(), e);
        }

    }

    private String buildBackupUrl(){
        log.debug("Building backup URL, Collection: {}, BackupName: {}, Location: {}",
                collectionName,
                backupName,
                location);

        UriComponentsBuilder builder = UriComponentsBuilder
                .fromHttpUrl(solrBaseUrl)
                .path("/admin/collections")
                .queryParam("action", "BACKUP")
                .queryParam("collection", collectionName)
                .queryParam("name", backupName)
                .queryParam("location", location)
                .queryParam("wt", "json");

        if (asyncId !=null && !asyncId.isBlank()){
            log.debug("Adding async parameter, AsyncId: {}", asyncId);
            builder.queryParam("async", asyncId);
        }

        String url = builder.toUriString();
        log.debug("Backup URL constructed: {}", url);

        return url;
    }

    private void validateConfigValues(){
        log.debug("Validating backup request");

        if (collectionName == null || collectionName.isBlank()){
            log.error("Validation failed, Reason: Collection name is missing or blank");
            throw new IllegalArgumentException("Collection name is required")
;        }
        if (backupName == null || backupName.isBlank()){
            log.error("Validation failed, Collection: {}, Reason: Backup name is missing or balnk",
                    collectionName);
            throw new IllegalArgumentException("Backup name is required");
        }
        if (location == null || location.isBlank()){
            log.error("Validation failed, Collection: {}, BackupName: {}, Reason: Location is missing or blank",
                    collectionName,
                    backupName);
            throw new IllegalArgumentException("Backup location is required");
        }
        log.debug("Validation passed, Collection: {}, BackupName: {}, Location: {}",
                collectionName,
                backupName,
                location);
    }

}
