package com.wiremit.transfers;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Converter
public class EncryptedStringConverter implements AttributeConverter<String, String> {
    private SensitiveDataCrypto crypto;

    protected EncryptedStringConverter() {
    }

    @Autowired
    public EncryptedStringConverter(SensitiveDataCrypto crypto) {
        this.crypto = crypto;
    }

    @Override
    public String convertToDatabaseColumn(String attribute) {
        return crypto.encrypt(attribute);
    }

    @Override
    public String convertToEntityAttribute(String value) {
        return crypto.decrypt(value);
    }
}
