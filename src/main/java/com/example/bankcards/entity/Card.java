package com.example.bankcards.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "cards")
public class Card {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "card_number", nullable = false, unique = true)
    private Long cardNumber;
    @ManyToOne
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;
    @Column(name = "validity_period", nullable = false)
    private LocalDate validityPeriod;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private StatusCard status;
    @Column(name = "balance", nullable = false)
    private Double balance;

    public Card() {
    }

    public Card(Long id, Long cardNumber, User owner, LocalDate validityPeriod, StatusCard status, Double balance) {
        this.id = id;
        this.cardNumber = cardNumber;
        this.owner = owner;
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

    public Long getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(Long cardNumber) {
        this.cardNumber = cardNumber;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    public LocalDate getValidityPeriod() {
        return validityPeriod;
    }

    public void setValidityPeriod(LocalDate validityPeriod) {
        this.validityPeriod = validityPeriod;
    }

    public StatusCard getStatus() {
        return status;
    }

    public void setStatus(StatusCard status) {
        this.status = status;
    }

    public Double getBalance() {
        return balance;
    }

    public void setBalance(Double balance) {
        this.balance = balance;
    }
}
