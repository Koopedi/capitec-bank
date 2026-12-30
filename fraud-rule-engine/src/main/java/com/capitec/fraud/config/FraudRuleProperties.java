package com.capitec.fraud.config;

import java.math.BigDecimal;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "fraud.rules")
public record FraudRuleProperties(BigDecimal highAmountThreshold, String highAmountCurrency,
								  int velocityMaxTransactions, Duration velocityWindow) {
}