package com.diegopires.core_banking_api.pix;

import java.math.BigDecimal;

public class PixTransferRequest {

    private String fromAccountNumber;
    private String toPixKey;
    private BigDecimal amount;
    private boolean forceTransfer = false;

    public PixTransferRequest() {}

    public String getFromAccountNumber() { return fromAccountNumber; }
    public void setFromAccountNumber(String fromAccountNumber) { this.fromAccountNumber = fromAccountNumber; }

    public String getToPixKey() { return toPixKey; }
    public void setToPixKey(String toPixKey) { this.toPixKey = toPixKey; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public boolean isForceTransfer() { return forceTransfer; }
    public void setForceTransfer(boolean forceTransfer) { this.forceTransfer = forceTransfer; }
}
