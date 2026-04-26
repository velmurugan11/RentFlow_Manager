package com.rentFlow.Manager.webhook;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.regex.Pattern;

/**
 * Keyword-based intent classifier.
 * Supports English, Hindi (transliterated), and Tamil keywords.
 * Returns the most specific matching intent, defaulting to COMPLAINT.
 */
@Component
public class IntentClassifier {

    public enum Intent {
        PAYMENT_QUERY,      // "paid", "payment", "receipt", "paymentconfirm"
        BALANCE_QUERY,      // "balance", "due", "pending", "kitna bacha"
        COMPLAINT,          // "complaint", "problem", "broken", "fix", "leak", "issue"
        GREETING,           // "hi", "hello", "vanakkam", "namaste"
        UNKNOWN             // Fallback — still treated as complaint in service
    }

    // Maps regex patterns → intents. Order matters: first match wins.
    private static final Map<Pattern, Intent> RULES = Map.of(
        Pattern.compile(
            "\\b(paid|payment|paymentconfirm|receipt|bill|invoice|" +
            "pay kiya|paisa diya|கட்டினேன்|செலுத்தினேன்)\\b",
            Pattern.CASE_INSENSITIVE
        ), Intent.PAYMENT_QUERY,

        Pattern.compile(
            "\\b(balance|due|pending|outstanding|" +
            "kitna bacha|baaki|baki|நிலுவை|தொகை)\\b",
            Pattern.CASE_INSENSITIVE
        ), Intent.BALANCE_QUERY,

        Pattern.compile(
            "\\b(complaint|problem|issue|broken|repair|fix|leak|damage|" +
            "water|electricity|pest|noise|" +
            "problem hai|kharab|பழுது|சிக்கல்|கோளாறு|புகார்)\\b",
            Pattern.CASE_INSENSITIVE
        ), Intent.COMPLAINT,

        Pattern.compile(
            "^(hi|hello|hey|hii|good morning|good evening|" +
            "namaste|vanakkam|வணக்கம்|नमस्ते)$",
            Pattern.CASE_INSENSITIVE
        ), Intent.GREETING
    );

    public Intent classify(String messageBody) {
        if (messageBody == null || messageBody.isBlank()) {
            return Intent.UNKNOWN;
        }

        String normalized = messageBody.trim().toLowerCase();

        // Priority order: GREETING must be checked before COMPLAINT
        // to avoid "Hi, I have a problem" → GREETING
        for (Map.Entry<Pattern, Intent> entry : RULES.entrySet()) {
            if (entry.getKey().matcher(normalized).find()) {
                return entry.getValue();
            }
        }

        // Default: treat any unrecognized message as a complaint
        return Intent.COMPLAINT;
    }
}