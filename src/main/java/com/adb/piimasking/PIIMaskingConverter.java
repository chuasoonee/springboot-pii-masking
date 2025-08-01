package com.adb.piimasking;

import ch.qos.logback.classic.pattern.MessageConverter;
import ch.qos.logback.classic.spi.ILoggingEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class PIIMaskingConverter extends MessageConverter {
    
    private static List<MaskingRule> maskingRules;
    
    static {
        try {
            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> rulesMap = mapper.readValue(
                PIIMaskingConverter.class.getClassLoader().getResourceAsStream("log-masking-rules.json"),
                new TypeReference<Map<String, Object>>() {});
            
            List<Map<String, String>> rules = (List<Map<String, String>>) rulesMap.get("maskingRules");
            maskingRules = rules.stream()
                .map(rule -> new MaskingRule(
                    rule.get("name"),
                    Pattern.compile(rule.get("pattern")),
                    rule.get("replacement")))
                .collect(Collectors.toList());
        } catch (IOException e) {
            throw new RuntimeException("Failed to load PII masking rules", e);
        }
    }
    
    @Override
    public String convert(ILoggingEvent event) {
        String message = event.getFormattedMessage();
        if (message == null || message.isEmpty()) {
            return message;
        }
        
        // Apply each rule only to the specific patterns
        for (MaskingRule rule : maskingRules) {
            try {
                message = rule.getPattern().matcher(message).replaceAll(rule.getReplacement());
            } catch (Exception e) {
                // Log to stderr if there's an issue with a pattern
                System.err.println("Error applying masking rule " + rule.getName() + ": " + e.getMessage());
            }
        }
        
        return message;
    }
    
    private static class MaskingRule {
        private final String name;
        private final Pattern pattern;
        private final String replacement;
        
        public MaskingRule(String name, Pattern pattern, String replacement) {
            this.name = name;
            this.pattern = pattern;
            this.replacement = replacement;
        }
        
        public Pattern getPattern() {
            return pattern;
        }
        
        public String getReplacement() {
            return replacement;
        }
        
        public String getName() {
            return name;
        }
    }
}