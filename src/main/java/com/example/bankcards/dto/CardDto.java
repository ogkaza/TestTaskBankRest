package com.example.bankcards.dto;

import java.time.LocalDate;

public class CardDto {
    private Long id;
    private String cardNumber;
    private Long ownerId;
    private LocalDate validityPeriod;
    private String status;
    private Double balance;

    public CardDto() {
    }

    public CardDto(Long id, String cardNumber, Long ownerId, LocalDate validityPeriod, String status, Double balance) {
        this.id = id;
        this.cardNumber = cardNumber;
        this.ownerId = ownerId;
        this.validityPeriod = validityPeriod;
        this.status = status;
        this.balance = balance;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public LocalDate getValidityPeriod() {
        return validityPeriod;
    }

    public void setValidityPeriod(LocalDate validityPeriod) {
        this.validityPeriod = validityPeriod;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Double getBalance() {
        return balance;
    }

    public void setBalance(Double balance) {
        this.balance = balance;
    }
}
