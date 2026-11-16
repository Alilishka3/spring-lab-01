package kz.iitu.springlab.lab11;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

import static kz.iitu.springlab.lab11.Invoice.Classification.INTERNAL;
import static kz.iitu.springlab.lab11.Invoice.Classification.PUBLIC;

/**
 * Lab 11, task E. ABAC: the decision is made from attributes of the subject, the resource
 * and the environment. A user may read an invoice only when all conditions hold:
 * <ol>
 *     <li>subject.department equals resource.department;</li>
 *     <li>resource.classification is internal or public;</li>
 *     <li>environment.device_managed is true;</li>
 *     <li>extension: environment.time is inside the working window 08:00-20:00
 *     (switched on with app.lab11.working-hours-only).</li>
 * </ol>
 * The conditions are checked in this order and the first one that fails is the reason for the denial.
 */
@Component
public class InvoiceAccessPolicy {

    static final LocalTime WINDOW_START = LocalTime.of(8, 0);
    static final LocalTime WINDOW_END = LocalTime.of(20, 0);

    private final boolean workingHoursOnly;

    @Autowired
    public InvoiceAccessPolicy(Lab11Properties props) {
        this(props.workingHoursOnly());
    }

    InvoiceAccessPolicy(boolean workingHoursOnly) {
        this.workingHoursOnly = workingHoursOnly;
    }

    public AccessDecision canRead(String subjectDepartment, Invoice invoice,
                                  boolean deviceManaged, LocalTime now) {
        if (subjectDepartment == null || !subjectDepartment.equals(invoice.department())) {
            return AccessDecision.deny("department mismatch: subject " + subjectDepartment
                    + ", resource " + invoice.department());
        }
        if (invoice.classification() != INTERNAL && invoice.classification() != PUBLIC) {
            return AccessDecision.deny("classification not permitted: " + invoice.classification());
        }
        if (!deviceManaged) {
            return AccessDecision.deny("device is not managed");
        }
        if (workingHoursOnly && (now.isBefore(WINDOW_START) || !now.isBefore(WINDOW_END))) {
            return AccessDecision.deny("outside the working window " + WINDOW_START + "-" + WINDOW_END);
        }
        return AccessDecision.allow("all ABAC conditions are true");
    }
}
