package com.diegopires.core_banking_api.account;

import com.diegopires.core_banking_api.pix.PixKey;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String accountNumber;

    // Tipo da conta: PF (pessoa física) ou PJ (pessoa jurídica)
    @Column(nullable = false)
    private String accountType;

    @Column(nullable = false)
    private String holderName;

    // CPF (11 dígitos) ou CNPJ (14 dígitos) dependendo do accountType
    @Column(nullable = false, unique = true)
    private String document;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String phone;

    // @Transient = NÃO existe no banco, é calculado em tempo real pelo Ledger
    @Transient
    private BigDecimal balance;

    // Até 5 chaves PIX por conta
    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PixKey> pixKeys = new ArrayList<>();

    public Account() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }

    public String getHolderName() { return holderName; }
    public void setHolderName(String holderName) { this.holderName = holderName; }

    public String getDocument() { return document; }
    public void setDocument(String document) { this.document = document; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public List<PixKey> getPixKeys() { return pixKeys; }
    public void setPixKeys(List<PixKey> pixKeys) { this.pixKeys = pixKeys; }
}
