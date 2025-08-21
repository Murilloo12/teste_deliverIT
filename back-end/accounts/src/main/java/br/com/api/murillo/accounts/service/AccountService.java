package br.com.api.murillo.accounts.service;

import br.com.api.murillo.accounts.model.Account;
import br.com.api.murillo.accounts.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    public List<Account> findAll() {
        return accountRepository.findAll();
    }

    public Account includeAccount(Account account) {
        validateAccount(account);
        calculateAdjustedValue(account);
        return accountRepository.save(account);
    }

    public void validateAccount(Account account) {
        if (account.getName() == null || account.getOriginalValue() == null || account.getDueDate() == null || account.getPaymentDate() == null) {
            throw new IllegalArgumentException("Todos os campos são obrigatórios.");
        }
    }

    private void calculateAdjustedValue(Account account) {
        if (account.getPaymentDate() != null) {
            long daysLate = ChronoUnit.DAYS.between(account.getDueDate(), account.getPaymentDate());

            if (daysLate <= 0) {
                account.setDaysLate(0);
                account.setAdjustedValue(account.getOriginalValue());
                return;
            }

            account.setDaysLate((int) daysLate);

            double finePercent;
            double dailyInterestPercent;

            if (daysLate > 5) {
                finePercent = 5.0;
                dailyInterestPercent = 0.3;
            } else if (daysLate > 3) {
                finePercent = 3.0;
                dailyInterestPercent = 0.2;
            } else {
                finePercent = 2.0;
                dailyInterestPercent = 0.1;
            }

            double fine = account.getOriginalValue().doubleValue() * (finePercent / 100.0);
            double interest = account.getOriginalValue().doubleValue() * ((dailyInterestPercent / 100.0) * daysLate);

            account.setAdjustedValue(account.getOriginalValue().doubleValue() + fine + interest);
        } else {
            account.setDaysLate(0);
            account.setAdjustedValue(account.getOriginalValue());
        }
    }
}
