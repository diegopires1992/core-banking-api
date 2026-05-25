package com.diegopires.core_banking_api.pix;

import com.diegopires.core_banking_api.account.Account;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "pix_keys")
public class PixKey {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Tipos: CPF, CNPJ, EMAIL, PHONE, RANDOM
    @Column(nullable = false)
    private String keyType;

    @Column(nullable = false, unique = true)
    private String keyValue;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    @JsonIgnore
    private Account account;

    public PixKey() {}

    public PixKey(String keyType, String keyValue, Account account) {
        this.keyType = keyType;
        this.keyValue = keyValue;
        this.account = account;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getKeyType() { return keyType; }
    public void setKeyType(String keyType) { this.keyType = keyType; }

    public String getKeyValue() { return keyValue; }
    public void setKeyValue(String keyValue) { this.keyValue = keyValue; }

    public Account getAccount() { return account; }
    public void setAccount(Account account) { this.account = account; }
}
