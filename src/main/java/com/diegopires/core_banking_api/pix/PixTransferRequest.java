package com.diegopires.core_banking_api.pix;

import java.math.BigDecimal;

/**
 * fromAccountNumber = número da conta de quem está enviando
 * toPixKey = chave PIX do destinatário (CPF, email, telefone ou chave aleatória)
 */
public class PixTransferRequest {

    private String fromAccountNumber;
    private String toPixKey;
    private BigDecimal amount;

    public PixTransferRequest() {}

    public String getFromAccountNumber() { return fromAccountNumber; }
    public void setFromAccountNumber(String fromAccountNumber) { this.fromAccountNumber = fromAccountNumber; }

    public String getToPixKey() { return toPixKey; }
    public void setToPixKey(String toPixKey) { this.toPixKey = toPixKey; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}
