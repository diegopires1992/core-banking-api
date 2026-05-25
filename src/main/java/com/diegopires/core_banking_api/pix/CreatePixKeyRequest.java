package com.diegopires.core_banking_api.pix;

/**
 * DTO para registrar uma chave PIX.
 * Para tipo RANDOM, o keyValue é gerado automaticamente.
 */
public class CreatePixKeyRequest {

    private String keyType;
    private String keyValue;

    public CreatePixKeyRequest() {}

    public String getKeyType() { return keyType; }
    public void setKeyType(String keyType) { this.keyType = keyType; }

    public String getKeyValue() { return keyValue; }
    public void setKeyValue(String keyValue) { this.keyValue = keyValue; }
}
