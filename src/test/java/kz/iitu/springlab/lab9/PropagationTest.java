package kz.iitu.springlab.lab9;

import kz.iitu.springlab.lab9.repository.AuditRepository;
import kz.iitu.springlab.lab9.service.PropagationDemoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Task B
class PropagationTest extends BaseLabTest {

    @Autowired
    private PropagationDemoService demoService;

    @Autowired
    private AuditRepository auditRepository;

    @Test
    void required_auditIsRolledBackTogetherWithOuter() {
        assertThrows(IllegalStateException.class, () -> demoService.outerWithRequired(aliceId));

        long audits = auditRepository.count();
        System.out.println(">>> REQUIRED: audit rows = " + audits + ", Alice=" + balanceOf(aliceId));
        assertThat(audits).isZero();
        assertThat(balanceOf(aliceId)).isEqualByComparingTo("1000.00");
    }

    @Test
    void requiresNew_auditSurvivesOuterRollback() {
        assertThrows(IllegalStateException.class, () -> demoService.outerWithRequiresNew(aliceId));

        long audits = auditRepository.count();
        System.out.println(">>> REQUIRES_NEW: audit rows = " + audits + ", Alice=" + balanceOf(aliceId));
        assertThat(audits).isEqualTo(1);
        // the debit itself was in the outer transaction, so it is rolled back
        assertThat(balanceOf(aliceId)).isEqualByComparingTo("1000.00");
    }
}
