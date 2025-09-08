package com.example.bankcards.service;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.dto.TransferDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.StatusCard;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.AccessDeniedException;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.InsufficientBalanceException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.CardUtils;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/**
 * Сервис для управления банковскими картами.
 */
@Service
public class CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;

    public CardService(CardRepository cardRepository, UserRepository userRepository) {
        this.cardRepository = cardRepository;
        this.userRepository = userRepository;
    }

    /**
     * Создаёт новую карту для указанного пользователя.
     *
     * @param cardDto данные карты
     * @param user пользователь, владелец карты
     * @return DTO созданной карты
     */
    public CardDto createCard(CardDto cardDto, User user) {
        Card card = new Card();
        card.setCardNumber(Long.parseLong(cardDto.getCardNumber().replaceAll("[^0-9]", "")));
        card.setOwner(user);
        card.setValidityPeriod(cardDto.getValidityPeriod());
        card.setStatus(StatusCard.ACTIVE);
        card.setBalance(0.0);
        Card savedCard = cardRepository.save(card);

        return new CardDto(
                savedCard.getId(),
                CardUtils.maskCardNumber(savedCard.getCardNumber()),
                savedCard.getOwner().getId(),
                savedCard.getValidityPeriod(),
                savedCard.getStatus().name(),
                savedCard.getBalance()
        );
    }

    /**
     * Создаёт новую карту для пользователя по ID.
     *
     * @param cardDto данные карты
     * @param userId ID пользователя
     * @return DTO созданной карты
     */
    public CardDto createCardForUser(CardDto cardDto, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CardNotFoundException("User not found"));
        return createCard(cardDto, user);
    }

    /**
     * Выполняет перевод средств между картами.
     *
     * @param transferDto данные перевода
     * @param user пользователь, выполняющий перевод
     */
    @Transactional
    public void transfer(TransferDto transferDto, User user){
        Card fromCard = cardRepository.findById(transferDto.getFromCardId())
                .orElseThrow(() -> new CardNotFoundException("fromCard not found"));
        Card toCard = cardRepository.findById(transferDto.getToCardId())
                .orElseThrow(() -> new CardNotFoundException("toCard not found"));

        if (!fromCard.getOwner().getId().equals(user.getId()) || !toCard.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException("Need to be the same user");
        }

        if (fromCard.getStatus() != StatusCard.ACTIVE || toCard.getStatus() != StatusCard.ACTIVE) {
            throw new AccessDeniedException("Both cards must be active");
        }

        if (fromCard.getBalance() < transferDto.getAmount()) {
            throw new InsufficientBalanceException("Insufficient balance");
        }

        fromCard.setBalance(fromCard.getBalance() - transferDto.getAmount());
        toCard.setBalance(toCard.getBalance() + transferDto.getAmount());

        cardRepository.save(fromCard);
        cardRepository.save(toCard);
    }

    /**
     * Получает все карты пользователя.
     *
     * @param user пользователь
     * @param pageable параметры пагинации
     * @return страница с картами пользователя
     */
    public Page<CardDto> getUserCards(User user, Pageable pageable) {
        return cardRepository.findByOwnerId(user.getId(), pageable)
                .map(card -> new CardDto(
                        card.getId(),
                        CardUtils.maskCardNumber(card.getCardNumber()),
                        card.getOwner().getId(),
                        card.getValidityPeriod(),
                        card.getStatus().name(),
                        card.getBalance()
                ));
    }

    /**
     * Получает карту по ID.
     *
     * @param id ID карты
     * @param user пользователь
     * @return DTO карты
     */
    public CardDto getCardById(Long id, User user) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new CardNotFoundException("Card not found"));
        if (!card.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException("Card does not belong to user");
        }
        return new CardDto(
                card.getId(),
                CardUtils.maskCardNumber(card.getCardNumber()),
                card.getOwner().getId(),
                card.getValidityPeriod(),
                card.getStatus().name(),
                card.getBalance()
        );
    }

    /**
     * Получает все карты в системе или только карты пользователя в зависимости от роли.
     *
     * @param pageable параметры пагинации
     * @return страница с картами
     */
    public Page<CardDto> getAllCards(Pageable pageable) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            return cardRepository.findAll(pageable)
                    .map(card -> new CardDto(
                            card.getId(),
                            CardUtils.maskCardNumber(card.getCardNumber()),
                            card.getOwner().getId(),
                            card.getValidityPeriod(),
                            card.getStatus().name(),
                            card.getBalance()
                    ));
        } else {
            User user = (User) authentication.getPrincipal();
            return getUserCards(user, pageable);
        }
    }

    @Transactional
    public void blockCard(Long id, User user) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new CardNotFoundException("Card not found"));
        if (!card.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException("Card does not belong to user");
        }
        if (card.getStatus() == StatusCard.BLOCK) {
            throw new AccessDeniedException("Card is already blocked");
        }
        card.setStatus(StatusCard.BLOCK);
        cardRepository.save(card);
    }

    @Transactional
    public void blockCardAdmin(Long id) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new CardNotFoundException("Card not found"));
        if (card.getStatus() == StatusCard.BLOCK) {
            throw new AccessDeniedException("Card is already blocked");
        }
        card.setStatus(StatusCard.BLOCK);
        cardRepository.save(card);
    }

    @Transactional
    public void activateCard(Long id) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new CardNotFoundException("Card with id " + id + " not found"));
        if (card.getStatus() == StatusCard.ACTIVE) {
            throw new IllegalStateException("Card is already active");
        }
        card.setStatus(StatusCard.ACTIVE);
        cardRepository.save(card);
    }

    @Transactional
    public void deleteCardAdmin(Long id) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new CardNotFoundException("Card not found"));
        cardRepository.delete(card);
    }

    /**
     * Ищет карты пользователя с фильтрацией.
     *
     * @param user пользователь
     * @param cardNumber номер карты (опционально)
     * @param status статус (опционально)
     * @param pageable параметры пагинации
     * @return страница с картами
     */
    public Page<CardDto> searchUserCards(User user, String cardNumber, String status, Pageable pageable) {
        if (cardNumber != null && !cardNumber.isEmpty()) {
            return cardRepository.findByOwnerIdAndCardNumber(user.getId(), Long.parseLong(cardNumber.replaceAll("[^0-9]", "")), pageable)
                    .map(card -> new CardDto(
                            card.getId(),
                            CardUtils.maskCardNumber(card.getCardNumber()),
                            card.getOwner().getId(),
                            card.getValidityPeriod(),
                            card.getStatus().name(),
                            card.getBalance()
                    ));
        } else if (status != null && !status.isEmpty()) {
            return cardRepository.findByOwnerIdAndStatus(user.getId(), StatusCard.valueOf(status), pageable)
                    .map(card -> new CardDto(
                            card.getId(),
                            CardUtils.maskCardNumber(card.getCardNumber()),
                            card.getOwner().getId(),
                            card.getValidityPeriod(),
                            card.getStatus().name(),
                            card.getBalance()
                    ));
        }
        return getUserCards(user, pageable);
    }
}
