package com.adb.piimasking;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class MaskController {

    @PostMapping
    public User createUser(@RequestBody User user) {
        // In real app, you would save the user
        return user; // Return the same user for testing
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginRequest loginRequest) {
        // In real app, you would authenticate
        return "Login successful for user: " + loginRequest.getUsername();
    }

    @PostMapping("/payment")
    public PaymentResponse processPayment(@RequestBody PaymentRequest paymentRequest) {
        // In real app, you would process payment
        return new PaymentResponse(
            "Payment processed",
            paymentRequest.getCardNumber(),
            paymentRequest.getAmount()
        );
    }
}
