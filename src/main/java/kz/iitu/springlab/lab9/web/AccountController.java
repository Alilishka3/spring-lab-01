package kz.iitu.springlab.lab9.web;

import kz.iitu.springlab.lab9.entity.Account;
import kz.iitu.springlab.lab9.repository.AccountRepository;
import kz.iitu.springlab.lab9.service.TransferService;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AccountController {

    private final AccountRepository accountRepository;
    private final TransferService transferService;

    public AccountController(AccountRepository accountRepository, TransferService transferService) {
        this.accountRepository = accountRepository;
        this.transferService = transferService;
    }

    @GetMapping("/accounts")
    public List<Account> accounts() {
        return accountRepository.findAll();
    }

    // example: POST /api/transfers?from=1&to=2&amount=100.00
    @PostMapping("/transfers")
    public Map<String, String> transfer(@RequestParam Long from,
                                        @RequestParam Long to,
                                        @RequestParam BigDecimal amount) {
        transferService.transfer(from, to, amount);
        return Map.of("result", "OK");
    }

    @ExceptionHandler({IllegalStateException.class, IllegalArgumentException.class})
    public ResponseEntity<Map<String, String>> badRequest(RuntimeException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }

    // conflict is reported to the client instead of being overwritten silently
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<Map<String, String>> conflict(ObjectOptimisticLockingFailureException e) {
        return ResponseEntity.status(409).body(Map.of("error", "Account was changed by someone else, reload and try again"));
    }
}
