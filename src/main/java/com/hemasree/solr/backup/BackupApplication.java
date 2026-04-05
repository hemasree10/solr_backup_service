package com.hemasree.solr.backup;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BackupApplication {
    private static final Logger log = LoggerFactory.getLogger(BackupApplication.class);

    public static void main(String[] args) {
        log.info("Starting Solr backup service");
        SpringApplication.run(BackupApplication.class, args);
    }
}
