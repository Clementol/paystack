package com.codingshuttle.paystack.merchant.api;

import com.codingshuttle.paystack.common.dto.SettlementBankDetails;
import com.codingshuttle.paystack.common.dto.WebhookTarget;

import java.util.List;
import java.util.UUID;

public interface MerchantLookupService {

    List<WebhookTarget> getActiveConfigsForEvent(UUID merchantId, String eventType);

    List<UUID> listActiveMerchantIds();

    SettlementBankDetails getSettlementBankDetails(UUID merchantId);

}
