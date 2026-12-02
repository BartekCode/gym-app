package pl.fitness.adapter.security;

import pl.fitness.application.port.out.PasswordHasher;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.security.GeneralSecurityException;
import java.util.Base64;

public class Pbkdf2PasswordHasher implements PasswordHasher {

    @Override
    public String hash(String password) {

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        var spec = new PBEKeySpec(
                password.toCharArray(), salt, 600_000, 256);

        try {
            var factory = SecretKeyFactory.getInstance(
                    "PBKDF2WithHmacSHA256");

            byte[] hash = factory.generateSecret(spec).getEncoded();

            return Base64.getEncoder().encodeToString(salt)
                    + ":" +
                    Base64.getEncoder().encodeToString(hash);

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        } finally {
            spec.clearPassword();
        }
    }
}
