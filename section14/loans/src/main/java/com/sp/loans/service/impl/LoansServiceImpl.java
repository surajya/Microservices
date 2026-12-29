package com.sp.loans.service.impl;

import com.sp.loans.constants.LoansConstants;
import com.sp.loans.dto.LoansDto;
import com.sp.loans.entity.Loans;
import com.sp.loans.exception.LoanAlreadyExistsException;
import com.sp.loans.exception.ResourceNotFoundException;
import com.sp.loans.mapper.LoansMapper;
import com.sp.loans.repository.LoansRepository;
import com.sp.loans.service.ILoansService;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Random;

@Service
@AllArgsConstructor
public class LoansServiceImpl implements ILoansService {

    private LoansRepository loansRepository;
    private static final Logger logger = LoggerFactory.getLogger(LoansServiceImpl.class);
    private final MeterRegistry meterRegistry;

    /**
     * @param mobileNumber - Mobile Number of the Customer
     */
    @Override
    public void createLoan(String mobileNumber) {
        logger.info("Checking whether a loan already exists for the customer");
        Optional<Loans> optionalLoans = loansRepository.findByMobileNumber(mobileNumber);
        if (optionalLoans.isPresent()) {
            logger.warn("Loan already exists for the customer");
            throw new LoanAlreadyExistsException("Loan already registered with given mobileNumber " + mobileNumber);
        }
        loansRepository.save(createNewLoan(mobileNumber));
        logger.info("Loan record saved successfully");
        meterRegistry.counter("loans.operation", "operation", "created").increment();
    }

    /**
     * @param mobileNumber - Mobile Number of the Customer
     * @return the new loan details
     */
    private Loans createNewLoan(String mobileNumber) {
        logger.info("Creating new loan record");
        Loans newLoan = new Loans();
        long randomLoanNumber = 100000000000L + new Random().nextInt(900000000);
        newLoan.setLoanNumber(Long.toString(randomLoanNumber));
        newLoan.setMobileNumber(mobileNumber);
        newLoan.setLoanType(LoansConstants.HOME_LOAN);
        newLoan.setTotalLoan(LoansConstants.NEW_LOAN_LIMIT);
        newLoan.setAmountPaid(0);
        newLoan.setOutstandingAmount(LoansConstants.NEW_LOAN_LIMIT);
        logger.info("New loan record prepared successfully");
        return newLoan;
    }

    /**
     *
     * @param mobileNumber - Input mobile Number
     * @return Loan Details based on a given mobileNumber
     */
    @Override
    public LoansDto fetchLoan(String mobileNumber) {
        logger.info("Fetching loan record with mobile number: {}", mobileNumber);
        Loans loans = loansRepository.findByMobileNumber(mobileNumber).orElseThrow(
                () -> {
                    logger.warn("Loan record not found");
                    return new ResourceNotFoundException("Loan", "mobileNumber", mobileNumber);
                }
        );
        logger.info("Loan record found successfully");
        meterRegistry.counter("loans.operation", "operation", "get").increment();
        return LoansMapper.mapToLoansDto(loans, new LoansDto());
    }

    /**
     *
     * @param loansDto - LoansDto Object
     * @return boolean indicating if the update of loan details is successful or not
     */
    @Override
    public boolean updateLoan(LoansDto loansDto) {
        logger.info("Updating loan record with loan number: {}", loansDto.getLoanNumber());
        Loans loans = loansRepository.findByLoanNumber(loansDto.getLoanNumber()).orElseThrow(
                () -> {
                    logger.warn("Loan record not found for update");
                    return new ResourceNotFoundException("Loan", "LoanNumber", loansDto.getLoanNumber());
                });
        LoansMapper.mapToLoans(loansDto, loans);
        loansRepository.save(loans);
        logger.info("Loan record updated successfully");
        meterRegistry.counter("loans.operation", "operation", "updated").increment();
        return true;
    }

    /**
     * @param mobileNumber - Input MobileNumber
     * @return boolean indicating if the delete of loan details is successful or not
     */
    @Override
    public boolean deleteLoan(String mobileNumber) {
        logger.info("Deleting loan record for customer");
        Loans loans = loansRepository.findByMobileNumber(mobileNumber).orElseThrow(
                () -> {
                    logger.warn("Loan record not found for deletion");
                    return new ResourceNotFoundException("Loan", "mobileNumber", mobileNumber);
                }
        );
        loansRepository.deleteById(loans.getLoanId());
        logger.info("Loan record deleted successfully");
        meterRegistry.counter("loans.operation", "operation", "deleted").increment();
        return true;
    }


}
