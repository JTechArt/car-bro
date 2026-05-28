package com.carbro.disputes.application.port.out;

public interface EvidenceStoragePort {
    /** Returns a presigned URL for uploading evidence to S3 */
    String generateUploadUrl(String disputeId, String filename);
}
