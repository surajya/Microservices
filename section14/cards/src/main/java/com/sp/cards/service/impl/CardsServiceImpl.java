package com.sp.cards.service.impl;


import com.sp.cards.constants.CardsConstants;
import com.sp.cards.dto.CardsDto;
import com.sp.cards.entity.Cards;
import com.sp.cards.exception.CardAlreadyExistsException;
import com.sp.cards.exception.ResourceNotFoundException;
import com.sp.cards.mapper.CardsMapper;
import com.sp.cards.repository.CardsRepository;
import com.sp.cards.service.ICardsService;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Random;

@Service
@AllArgsConstructor
public class CardsServiceImpl implements ICardsService {

    private CardsRepository cardsRepository;
    private static final Logger logger = LoggerFactory.getLogger(CardsServiceImpl.class);
    private final MeterRegistry meterRegistry;

    /**
     * @param mobileNumber - Mobile Number of the Customer
     */
    @Override
    public void createCard(String mobileNumber) {
        Optional<Cards> optionalCards = cardsRepository.findByMobileNumber(mobileNumber);
        if (optionalCards.isPresent()) {
            throw new CardAlreadyExistsException("Card already registered with given mobileNumber " + mobileNumber);
        }
        cardsRepository.save(createNewCard(mobileNumber));
        meterRegistry.counter("cards.operation", "operation", "created").increment();
    }

    /**
     * @param mobileNumber - Mobile Number of the Customer
     * @return the new card details
     */
    private Cards createNewCard(String mobileNumber) {
        logger.info("Creating new card with mobileNumber " + mobileNumber);
        Cards newCard = new Cards();
        long randomCardNumber = 100000000000L + new Random().nextInt(900000000);
        newCard.setCardNumber(Long.toString(randomCardNumber));
        newCard.setMobileNumber(mobileNumber);
        newCard.setCardType(CardsConstants.CREDIT_CARD);
        newCard.setTotalLimit(CardsConstants.NEW_CARD_LIMIT);
        newCard.setAmountUsed(0);
        newCard.setAvailableAmount(CardsConstants.NEW_CARD_LIMIT);
        logger.info("New card created with mobileNumber " + mobileNumber);
        return newCard;
    }

    /**
     *
     * @param mobileNumber - Input mobile Number
     * @return Card Details based on a given mobileNumber
     */
    @Override
    public CardsDto fetchCard(String mobileNumber) {
        logger.info("mobile number found: {}",mobileNumber);
        Cards cards = cardsRepository.findByMobileNumber(mobileNumber).orElseThrow(
                () -> new ResourceNotFoundException("Card", "mobileNumber", mobileNumber)
        );
        logger.info("cards found: {}", cards);
        meterRegistry.counter("cards.operation", "operation", "get").increment();
        return CardsMapper.mapToCardsDto(cards, new CardsDto());
    }

    /**
     *
     * @param cardsDto - CardsDto Object
     * @return boolean indicating if the update of card details is successful or not
     */
    @Override
    public boolean updateCard(CardsDto cardsDto) {
        logger.info("update card with cardNumber: {}", cardsDto.getCardNumber());
        Cards cards = cardsRepository.findByCardNumber(cardsDto.getCardNumber()).orElseThrow(
                () -> new ResourceNotFoundException("Card", "CardNumber", cardsDto.getCardNumber()));
        CardsMapper.mapToCards(cardsDto, cards);
        cardsRepository.save(cards);
        logger.info("update card with correlationId: {}", cards.getCardNumber());
        meterRegistry.counter("cards.operation", "operation", "updated").increment();
        return true;
    }

    /**
     * @param mobileNumber - Input MobileNumber
     * @return boolean indicating if the delete of card details is successful or not
     */
    @Override
    public boolean deleteCard(String mobileNumber) {
        logger.info("service method of delete card record with mobile number {}", mobileNumber);
        Cards cards = cardsRepository.findByMobileNumber(mobileNumber).orElseThrow(
                () -> new ResourceNotFoundException("Card", "mobileNumber", mobileNumber)
        );
        cardsRepository.deleteById(cards.getCardId());
        logger.info("card deleted successfully with mobile number {}", mobileNumber);
        meterRegistry.counter("cards.operation", "operation", "deleted").increment();
        return true;
    }


}
