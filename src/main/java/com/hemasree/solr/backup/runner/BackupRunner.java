package com.hemasree.solr.backup.runner;

import com.hemasree.solr.backup.service.BackupService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class BackupRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(BackupRunner.class);

    private final BackupService backupService;

    public BackupRunner(BackupService backupService){
        this.backupService=backupService;
    }

    @Override
    public void run(String...args) {
        try {
            log.info("Starting backup");
            backupService.triggerBackup();
            log.info("Backup completed successfully");
        } catch (Exception e){
            log.error("Backup job failed :{}", e.getMessage(),e);
            throw e;

        }

    }
}
