package kz.iitu.springlab.lab9;

import kz.iitu.springlab.lab9.service.TransferException;
import kz.iitu.springlab.lab9.service.TransferService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Task A
class TransferServiceTest extends BaseLabTest {

    @Autowired
    private TransferService transferService;

    @Test
    void successfulTransfer() {
        transferService.transfer(aliceId, bobId, new BigDecimal("100.00"));

        System.out.println(">>> after transfer: Alice=" + balanceOf(aliceId) + ", Bob=" + balanceOf(bobId));
        assertThat(balanceOf(aliceId)).isEqualByComparingTo("900.00");
        assertThat(balanceOf(bobId)).isEqualByComparingTo("600.00");
    }

    @Test
    void insufficientFunds_nothingChanges() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> transferService.transfer(aliceId, bobId, new BigDecimal("1500.00")));

        System.out.println(">>> error: " + ex.getMessage() + " | Alice=" + balanceOf(aliceId) + ", Bob=" + balanceOf(bobId));
        assertThat(balanceOf(aliceId)).isEqualByComparingTo("1000.00");
        assertThat(balanceOf(bobId)).isEqualByComparingTo("500.00");
    }

    @Test
    void runtimeExceptionAfterDebit_rollsBack() {
        assertThrows(IllegalStateException.class,
                () -> transferService.transferWithFailure(aliceId, bobId, new BigDecimal("100.00")));

        System.out.println(">>> after unchecked exception: Alice=" + balanceOf(aliceId) + ", Bob=" + balanceOf(bobId));
        // debit was rolled back
        assertThat(balanceOf(aliceId)).isEqualByComparingTo("1000.00");
        assertThat(balanceOf(bobId)).isEqualByComparingTo("500.00");
    }

    @Test
    void checkedException_defaultRules_commits() {
        assertThrows(TransferException.class,
                () -> transferService.transferWithCheckedException(aliceId, bobId, new BigDecimal("100.00")));

        System.out.println(">>> after checked exception (no rollbackFor): Alice=" + balanceOf(aliceId) + ", Bob=" + balanceOf(bobId));
        // money disappeared: debit was committed, credit never happened
        assertThat(balanceOf(aliceId)).isEqualByComparingTo("900.00");
        assertThat(balanceOf(bobId)).isEqualByComparingTo("500.00");
    }

    @Test
    void checkedException_withRollbackFor_rollsBack() {
        assertThrows(TransferException.class,
                () -> transferService.transferWithCheckedExceptionRollbackFor(aliceId, bobId, new BigDecimal("100.00")));

        System.out.println(">>> after checked exception (rollbackFor): Alice=" + balanceOf(aliceId) + ", Bob=" + balanceOf(bobId));
        assertThat(balanceOf(aliceId)).isEqualByComparingTo("1000.00");
        assertThat(balanceOf(bobId)).isEqualByComparingTo("500.00");
    }
}
