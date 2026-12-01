package kz.iitu.springlab.lab9.repository;

import kz.iitu.springlab.lab9.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByOwnerName(String ownerName);
}
