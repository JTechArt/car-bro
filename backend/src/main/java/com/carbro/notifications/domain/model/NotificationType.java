package com.carbro.notifications.domain.model;

public enum NotificationType {
    ORDER_STATUS_CHANGED,
    ORDER_REQUEST,
    WORKER_APPROVED,
    WORKER_REJECTED,
    WORKER_SUSPENDED,
    AUTO_OFFLINED,
    DISPUTE_OPENED,
    DISPUTE_RESOLVED,
    PAYOUT_PROCESSED,
    REVIEW_RECEIVED
}
