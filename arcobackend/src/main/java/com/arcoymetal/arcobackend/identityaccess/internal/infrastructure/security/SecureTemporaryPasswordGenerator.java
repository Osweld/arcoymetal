package com.arcoymetal.arcobackend.identityaccess.internal.infrastructure.security;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Component;

import com.arcoymetal.arcobackend.identityaccess.internal.application.port.out.TemporaryPasswordGenerator;

@Component
public class SecureTemporaryPasswordGenerator implements TemporaryPasswordGenerator {

    private static final String UPPERCASE = "ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String LOWERCASE = "abcdefghijkmnopqrstuvwxyz";
    private static final String DIGITS = "23456789";
    private static final String SYMBOLS = "!@#$%&*?";
    private static final String ALL = UPPERCASE + LOWERCASE + DIGITS + SYMBOLS;
    private static final int LENGTH = 12;

    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public String generate() {
        List<Character> chars = new ArrayList<>(LENGTH);
        chars.add(randomChar(UPPERCASE));
        chars.add(randomChar(LOWERCASE));
        chars.add(randomChar(DIGITS));
        chars.add(randomChar(SYMBOLS));

        for (int i = 4; i < LENGTH; i++) {
            chars.add(randomChar(ALL));
        }

        Collections.shuffle(chars, secureRandom);
        StringBuilder sb = new StringBuilder(LENGTH);
        for (char c : chars) {
            sb.append(c);
        }
        return sb.toString();
    }

    private char randomChar(String pool) {
        return pool.charAt(secureRandom.nextInt(pool.length()));
    }
}
