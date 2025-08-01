package com.adb.piimasking;

import ch.qos.logback.classic.pattern.MessageConverter;
import ch.qos.logback.classic.spi.ILoggingEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class SensitiveDataMaskingConverter extends MessageConverter {
    
    private static List<MaskingPattern> maskingPatterns;
    
    static {
        try {
            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> config = mapper.readValue(
                SensitiveDataMaskingConverter.class.getClassLoader()
                    .getResourceAsStream("log-masking-rules.json"),
                Map.class
            );
            
            List<Map<String, String>> patterns = (List<Map<String, String>>) config.get("maskingPatterns");
            maskingPatterns = patterns.stream()
                .map(p -> new MaskingPattern(
                    Pattern.compile(p.get("pattern")),
                    p.get("replacement")
                ))
                .collect(Collectors.toList());
        } catch (Exception e) {
            throw new RuntimeException("Failed to load masking patterns", e);
        }
    }
    
    @Override
    public String convert(ILoggingEvent event) {
        String message = event.getFormattedMessage();
        if (message == null || message.isEmpty()) {
            return message;
        }
        
        for (MaskingPattern pattern : maskingPatterns) {
            message = pattern.getPattern().matcher(message).replaceAll(pattern.getReplacement());
        }
        
        return message;
    }
    
    private static class MaskingPattern {
        private final Pattern pattern;
        private final String replacement;
        
        public MaskingPattern(Pattern pattern, String replacement) {
            this.pattern = pattern;
            this.replacement = replacement;
        }
        
        public Pattern getPattern() {
            return pattern;
        }
        
        public String getReplacement() {
            return replacement;
        }
    }
}