package com.p2p;

import com.p2p.domain.Borrower;
import com.p2p.domain.Loan;
import com.p2p.service.LoanService;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

public class LoanServiceTest {

    private static final Logger logger = LogManager.getLogger(LoanServiceTest.class);

    // =====================================================
    // TC-01
    // =====================================================
    @Test
    void shouldRejectLoanWhenBorrowerNotVerified() {
        logger.info("Memulai Eksekusi TC-01: shouldRejectLoanWhenBorrowerNotVerified");

        // Arrange: Borrower belum lolos KYC
        Borrower borrower = new Borrower(false, 700);
        logger.warn("Status Verifikasi Borrower saat ini: KYC Lulus = " + borrower.isVerified());

        LoanService loanService = new LoanService();
        BigDecimal amount = BigDecimal.valueOf(1000);

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> loanService.createLoan(borrower, amount));

        logger.info("TC-01 Selesai: Exception berhasil dilempar sesuai ekspektasi.");
    }

    // =====================================================
    // TC-02
    // =====================================================
    @Test
    void shouldRejectLoanWhenAmountIsZeroOrNegative() {
        logger.info("Memulai Eksekusi TC-02: shouldRejectLoanWhenAmountIsZeroOrNegative");

        // Arrange: Borrower valid (KYC = true)
        Borrower validBorrower = new Borrower(true, 700);
        LoanService loanService = new LoanService();
        BigDecimal invalidAmount = BigDecimal.ZERO;
        logger.warn("Mencoba mengajukan loan dengan jumlah uang: " + invalidAmount);

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> loanService.createLoan(validBorrower, invalidAmount));

        logger.info("TC-02 Selesai: Exception berhasil dilempar untuk jumlah uang tidak valid.");
    }

    // =====================================================
    // TC-03
    // =====================================================
    @Test
    void shouldApproveLoanWhenCreditScoreHigh() {
        logger.info("Memulai Eksekusi TC-03: shouldApproveLoanWhenCreditScoreHigh");

        Borrower validBorrower = new Borrower(true, 700);
        LoanService loanService = new LoanService();
        BigDecimal validAmount = BigDecimal.valueOf(1000);
        logger.info("Mencoba mengajukan loan dengan Credit Score: " + validBorrower.getCreditScore());

        Loan loan = loanService.createLoan(validBorrower, validAmount);

        assertEquals(Loan.Status.APPROVED, loan.getStatus());
        logger.info("TC-03 Selesai: Pinjaman berhasil disetujui (Status = APPROVED)");
    }

    // =====================================================
    // TC-04
    // =====================================================
    @Test
    void shouldRejectLoanWhenCreditScoreLow() {
        logger.info("Memulai Eksekusi TC-04: shouldRejectLoanWhenCreditScoreLow");

        Borrower lowCreditBorrower = new Borrower(true, 500);
        LoanService loanService = new LoanService();
        BigDecimal validAmount = BigDecimal.valueOf(1000);
        logger.warn("Mencoba mengajukan loan dengan Credit Score rendah: " + lowCreditBorrower.getCreditScore());

        Loan loan = loanService.createLoan(lowCreditBorrower, validAmount);

        assertEquals(Loan.Status.REJECTED, loan.getStatus());
        logger.info("TC-04 Selesai: Pinjaman berhasil ditolak (Status = REJECTED)");
    }
}
