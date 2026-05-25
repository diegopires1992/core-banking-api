package com.diegopires.core_banking_api.account;

/**
 * DTO para criação de conta — apenas os campos que o cliente envia.
 * Campos como id, accountNumber, balance e pixKeys são gerados pelo sistema.
 */
public class CreateAccountRequest {

    private String accountType;
    private String holderName;
    private String document;
    private String email;
    private String phone;

    public CreateAccountRequest() {}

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
}
