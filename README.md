# Spring Boot PII Masking Implementation

## Overview
This service implements PII (Personally Identifiable Information) masking in logs using Logback with regex patterns defined in `log-masking-rules.json`.

## Features
- Real-time PII masking in application logs
- Configurable regex patterns for different PII types
- Preserves format while masking sensitive information
- JSON-based rule configuration for easy updates

## Configuration
1. **log-masking-rules.json**: Contains all regex patterns for PII detection and masking rules
2. **logback-spring.xml**: Logback configuration with PII masking converter
3. **PIIMaskingConverter.java**: Custom converter that applies masking rules

## Adding New Masking Rules
1. Edit `log-masking-rules.json`
2. Add a new rule with:
   - `name`: Identifier for the rule
   - `pattern`: Regex pattern to match PII
   - `replacement`: Masking pattern
   - `example`: Example of masking
3. Restart the application

## Examples
Original: `User with email chuasoonee@yahoo.com and account 123456789 logged in`  
Masked: `User with email ch******ee@yahoo.com and account 1******89 logged in`

## Monitoring
The following metrics are exposed:
- `pii.masked.count`: Counter for masked PII instances
- `pii.masked.types`: Histogram of masked PII types