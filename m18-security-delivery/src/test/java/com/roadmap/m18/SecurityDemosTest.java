package com.roadmap.m18;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import javax.crypto.spec.SecretKeySpec;
import java.security.GeneralSecurityException;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** C205 unit/integration style checks and C206 test doubles; no mocking framework required. */
class SecurityDemosTest {
    @Nested
    class Validation {
        @ParameterizedTest
        @ValueSource(strings = {"reader", "editor"})
        void acceptsAllowListedRoles(String role) {
            assertEquals(role, SecurityDemos.allowListed(role, Set.of("reader", "editor")));
        }
        @Test void rejectsUnknownRoleAndTraversal() {
            assertThrows(IllegalArgumentException.class, () -> SecurityDemos.allowListed("admin", Set.of("reader")));
            assertThrows(IllegalArgumentException.class,
                    () -> SecurityDemos.confinedPath(java.nio.file.Path.of("C:\\uploads"), "..\\secret.txt"));
        }
    }

    @Test
    void passwordHashVerifiesAndRejectsWrongPassword() throws GeneralSecurityException {
        byte[] salt = new byte[16]; java.util.Arrays.fill(salt, (byte) 7);
        byte[] hash = SecurityDemos.Passwords.derive("good".toCharArray(), salt, 1_000);
        assertTrue(SecurityDemos.Passwords.verify("good".toCharArray(), salt, hash, 1_000));
        assertFalse(SecurityDemos.Passwords.verify("bad".toCharArray(), salt, hash, 1_000));
    }

    @Test
    void gcmDetectsTampering() throws GeneralSecurityException {
        var key = new SecretKeySpec(new byte[16], "AES"); byte[] nonce = new byte[12];
        byte[] encrypted = SecurityDemos.AesGcm.encrypt(key, nonce, new byte[]{1, 2, 3});
        encrypted[0] ^= 1;
        assertThrows(GeneralSecurityException.class, () -> SecurityDemos.AesGcm.decrypt(key, nonce, encrypted));
    }

    @Test
    void checkoutUsesHandWrittenFakeAndRejectsInvalidQuantity() {
        interface Catalog { int cents(String sku); }
        class FakeCatalog implements Catalog { public int cents(String sku) { return 250; } }
        class Checkout {
            final Catalog catalog; Checkout(Catalog catalog) { this.catalog = catalog; }
            int total(int quantity) { if (quantity <= 0) throw new IllegalArgumentException(); return catalog.cents("sku") * quantity; }
        }
        // Integration-style test at the service boundary with a deterministic fake.
        Checkout service = new Checkout(new FakeCatalog());
        assertEquals(750, service.total(3));
        assertThrows(IllegalArgumentException.class, () -> service.total(0));
    }
}
