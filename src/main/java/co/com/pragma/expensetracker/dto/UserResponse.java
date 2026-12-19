package co.com.pragma.expensetracker.dto;

import java.math.BigDecimal;

public record UserResponse(Long id, String name, String email, BigDecimal monthlyBudget) {
}
