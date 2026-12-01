package kz.iitu.springlab.lab9;

import kz.iitu.springlab.lab9.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;

@SpringBootTest
public abstract class BaseLabTest {

    @Autowired
    protected AccountRepository accountRepository;

    @Autowired
    protected JdbcTemplate jdbcTemplate;

    protected Long aliceId;
    protected Long bobId;

    // every test starts from the same data as after V1: Alice 1000, Bob 500
    @BeforeEach
    void resetData() {
        jdbcTemplate.update("DELETE FROM audit_log");
        jdbcTemplate.update("UPDATE accounts SET balance = 1000.00, version = 0 WHERE owner_name = 'Alice'");
        jdbcTemplate.update("UPDATE accounts SET balance = 500.00, version = 0 WHERE owner_name = 'Bob'");
        aliceId = accountRepository.findByOwnerName("Alice").orElseThrow().getId();
        bobId = accountRepository.findByOwnerName("Bob").orElseThrow().getId();
    }

    protected BigDecimal balanceOf(Long id) {
        return accountRepository.findById(id).orElseThrow().getBalance();
    }
}
