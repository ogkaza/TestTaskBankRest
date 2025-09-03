package com.example.bankcards.service;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.StatusCard;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.dto.TransferDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;

    @InjectMocks
    private CardService cardService;

    @Test
    void testCreateCard() {
        CardDto cardDto = new CardDto();
        cardDto.setCardNumber("1234123412341234");
        cardDto.setValidityPeriod(LocalDate.of(2027, 12, 31));

        User user = new User();
        user.setId(1L);
        user.setUsername("testUser");

        Card savedCard = new Card();
        savedCard.setId(1L);
        savedCard.setCardNumber(1234123412341234L);
        savedCard.setOwner(user);
        savedCard.setValidityPeriod(LocalDate.of(2027, 12, 31));
        savedCard.setStatus(StatusCard.ACTIVE);
        savedCard.setBalance(0.0);

        when(cardRepository.save(any(Card.class))).thenReturn(savedCard);

        CardDto result = cardService.createCard(cardDto, user);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("**** **** **** 1234", result.getCardNumber());
        assertEquals(StatusCard.ACTIVE.name(), result.getStatus());
        assertEquals(0.0, result.getBalance());
        verify(cardRepository, times(1)).save(any(Card.class));
    }

    @Test
    void testTransfer_Success() {
        User user = new User();
        user.setId(1L);
        user.setUsername("testUser");

        Card fromCard = new Card();
        fromCard.setId(1L);
        fromCard.setCardNumber(1234123412341234L);
        fromCard.setOwner(user);
        fromCard.setStatus(StatusCard.ACTIVE);
        fromCard.setBalance(100.0);

        Card toCard = new Card();
        toCard.setId(2L);
        toCard.setCardNumber(5678567812345678L);
        toCard.setOwner(user);
        toCard.setStatus(StatusCard.ACTIVE);
        toCard.setBalance(50.0);

        TransferDto transferDto = new TransferDto(1L, 2L, 30.0);

        when(cardRepository.findById(1L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(2L)).thenReturn(Optional.of(toCard));
        when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> invocation.getArgument(0));

        cardService.transfer(transferDto, user);

        assertEquals(70.0, fromCard.getBalance());
        assertEquals(80.0, toCard.getBalance());
        verify(cardRepository, times(2)).save(any(Card.class));
    }

    @Test
    void testTransfer_CardsNotOwnedByUser() {
        User user1 = new User();
        user1.setId(1L);
        User user2 = new User();
        user2.setId(2L);

        Card fromCard = new Card();
        fromCard.setId(1L);
        fromCard.setOwner(user1);
        fromCard.setStatus(StatusCard.ACTIVE);
        fromCard.setBalance(100.0);

        Card toCard = new Card();
        toCard.setId(2L);
        toCard.setOwner(user2);
        toCard.setStatus(StatusCard.ACTIVE);
        toCard.setBalance(50.0);

        TransferDto transferDto = new TransferDto(1L, 2L, 30.0);

        when(cardRepository.findById(1L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(2L)).thenReturn(Optional.of(toCard));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            cardService.transfer(transferDto, user1);
        });
        assertEquals("Need to be the same user", exception.getMessage());
        verify(cardRepository, never()).save(any(Card.class));
    }
}