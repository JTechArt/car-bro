package com.carbro.disputes.infrastructure.adapter.out.storage;

import com.carbro.disputes.application.port.out.EvidenceStoragePort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class StubEvidenceStorageAdapter implements EvidenceStoragePort {

    @Override
    public String generateUploadUrl(String disputeId, String filename) {
        String url = "https://stub-s3.example.com/disputes/" + disputeId + "/" + filename;
        log.info("[STUB S3] Upload URL for dispute {}: {}", disputeId, url);
        return url;
    }
}
