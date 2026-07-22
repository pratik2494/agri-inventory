package com.pratik.agriinventory.whatsapp.entity;

public enum ConversationStep {
    AWAITING_LANGUAGE,
    AWAITING_PRODUCT,
    AWAITING_PRODUCT_NAME,   // used when the farmer picked "Other"
    AWAITING_QUANTITY,
    AWAITING_VILLAGE,
    AWAITING_LOCATION
}
