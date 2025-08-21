package br.com.api.murillo.accounts.controller;

import br.com.api.murillo.accounts.model.Account;
import br.com.api.murillo.accounts.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class AccountController {

    @Autowired
    private AccountService accountService;

    @PostMapping("/save")
    public Account save(@RequestBody Account account) {
        return accountService.includeAccount(account);
    }

    @GetMapping("/list")
    public List<Account> listAll() {
        return accountService.findAll();
    }
}
