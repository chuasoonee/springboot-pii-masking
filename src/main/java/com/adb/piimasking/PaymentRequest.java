package com.adb.piimasking;

import lombok.Data;

@Data
public class PaymentRequest {
    private String cardNumber;
    private String cardHolderName;
    private double amount;
    private String cvv;
}