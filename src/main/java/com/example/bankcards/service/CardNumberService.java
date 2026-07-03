package com.example.bankcards.service;

import com.example.bankcards.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

@Service
public class CardNumberService {

    private static final int IV_LENGTH_BYTES = 12;
    private static final int TAG_LENGTH_BITS = 128;
    private static final String CARD_NUMBER_PATTERN = "\\d{16}";
    private static final String CIPHER_ALGORITHM = "AES/GCM/NoPadding";
    private static final String KEY_ALGORITHM = "AES";

    private final SecureRandom secureRandom = new SecureRandom();
    private final SecretKeySpec secretKey;

    public CardNumberService(@Value("${app.card.encryption-secret}") String secret) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("Card encryption secret must be configured");
        }
        this.secretKey = new SecretKeySpec(sha256(secret), KEY_ALGORITHM);
    }

    public String encrypt(String cardNumber) {
        validate(cardNumber);
        try {
            byte[] iv = new byte[IV_LENGTH_BYTES];
            secureRandom.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, new GCMParameterSpec(TAG_LENGTH_BITS, iv));
            byte[] encrypted = cipher.doFinal(cardNumber.getBytes(StandardCharsets.UTF_8));

            return Base64.getEncoder()
                    .encodeToString(ByteBuffer.allocate(iv.length + encrypted.length)
                            .put(iv)
                            .put(encrypted)
                            .array());
        } catch (Exception e) {
            throw new BadRequestException("Failed to encrypt card number");
        }
    }

    public String lastFourDigits(String cardNumber) {
        validate(cardNumber);
        return cardNumber.substring(cardNumber.length() - 4);
    }

    public String mask(String lastFourDigits) {
        if (lastFourDigits == null || !lastFourDigits.matches("\\d{4}")) {
            throw new BadRequestException("Invalid card number suffix");
        }
        return "**** **** **** " + lastFourDigits;
    }

    private void validate(String cardNumber) {
        if (cardNumber == null || !cardNumber.matches(CARD_NUMBER_PATTERN)) {
            throw new BadRequestException("Card number must contain exactly 16 digits");
        }
    }

    private byte[] sha256(String secret) {
        try {
            return MessageDigest.getInstance("SHA-256")
                    .digest(secret.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new IllegalStateException("Failed to initialize card encryption key", e);
        }
    }
}
