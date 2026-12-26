package com.cryptomepay;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for CryptomePayClient.
 */
class CryptomePayClientTest {

    private CryptomePayClient client;

    @BeforeEach
    void setUp() {
        client = new CryptomePayClient("sk_test_key", "test_secret");
    }

    @Test
    void testCurrencyRequired() {
        assertThrows(IllegalArgumentException.class, () -> client.createPayment(new CreatePaymentParams()));
        assertThrows(IllegalArgumentException.class, () -> client.createPayment(new CreatePaymentParams().setCurrency("EUR")));
    }

    @Test
    void testInit() {
        assertEquals("sk_test_key", client.getApiKey());
        assertEquals(CryptomePayClient.PRODUCTION_URL, client.getBaseUrl());
    }

    @Test
    void testCustomBaseUrl() {
        CryptomePayClient customClient = new CryptomePayClient(
                "key",
                "secret",
                "https://custom.example.com/api/v1/",
                30
        );
        assertEquals("https://custom.example.com/api/v1", customClient.getBaseUrl());
    }

    @Test
    void testUseSandbox() {
        CryptomePayClient result = client.useSandbox();
        assertEquals(CryptomePayClient.SANDBOX_URL, client.getBaseUrl());
        assertSame(client, result);
    }

    @Test
    void testUseProduction() {
        client.useSandbox();
        CryptomePayClient result = client.useProduction();
        assertEquals(CryptomePayClient.PRODUCTION_URL, client.getBaseUrl());
        assertSame(client, result);
    }

    @Test
    void testGenerateSignature() {
        Map<String, Object> params = new HashMap<>();
        params.put("order_id", "ORDER_001");
        params.put("amount", "100.00");
        params.put("notify_url", "https://example.com/webhook");

        String signature1 = client.generateSignature(params);
        String signature2 = client.generateSignature(params);

        assertEquals(64, signature1.length());
        assertEquals(signature1, signature2);
    }

    @Test
    void testSignatureOrderIndependent() {
        Map<String, Object> params1 = new HashMap<>();
        params1.put("order_id", "ORDER_001");
        params1.put("amount", "100.00");
        params1.put("notify_url", "https://example.com");

        Map<String, Object> params2 = new HashMap<>();
        params2.put("notify_url", "https://example.com");
        params2.put("order_id", "ORDER_001");
        params2.put("amount", "100.00");

        assertEquals(
                client.generateSignature(params1),
                client.generateSignature(params2)
        );
    }

    @Test
    void testSignatureExcludesEmpty() {
        Map<String, Object> params1 = new HashMap<>();
        params1.put("order_id", "ORDER_001");
        params1.put("amount", "100.00");

        Map<String, Object> params2 = new HashMap<>();
        params2.put("order_id", "ORDER_001");
        params2.put("amount", "100.00");
        params2.put("chain_type", "");

        assertEquals(
                client.generateSignature(params1),
                client.generateSignature(params2)
        );
    }

    @Test
    void testVerifyValidSignature() {
        Map<String, Object> params = new HashMap<>();
        params.put("trade_id", "CP123");
        params.put("order_id", "ORDER_001");
        params.put("amount", "100.00");
        params.put("actual_amount", "15.6250");
        params.put("token", "0xabc");
        params.put("chain_type", "BSC");
        params.put("block_transaction_id", "0x123");
        params.put("status", "2");

        String validSignature = client.generateSignature(params);

        Map<String, Object> payload = new HashMap<>(params);
        payload.put("signature", validSignature);

        assertTrue(client.verifyWebhookSignature(payload));
    }

    @Test
    void testVerifyInvalidSignature() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("trade_id", "CP123");
        payload.put("order_id", "ORDER_001");
        payload.put("amount", "100.00");
        payload.put("signature", "invalid_signature_here");

        assertFalse(client.verifyWebhookSignature(payload));
    }

    @Test
    void testVerifyMissingSignature() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("trade_id", "CP123");
        payload.put("order_id", "ORDER_001");

        assertFalse(client.verifyWebhookSignature(payload));
    }
}

/**
 * Tests for ChainType.
 */
class ChainTypeTest {

    @Test
    void testChainTypes() {
        assertEquals("TRC20", ChainType.TRC20);
        assertEquals("BSC", ChainType.BSC);
        assertEquals("POLYGON", ChainType.POLYGON);
        assertEquals("ETH", ChainType.ETH);
        assertEquals("ARBITRUM", ChainType.ARBITRUM);
    }

    @Test
    void testAllChainTypes() {
        String[] all = ChainType.all();
        assertEquals(5, all.length);
    }

    @Test
    void testIsValid() {
        assertTrue(ChainType.isValid("BSC"));
        assertTrue(ChainType.isValid("TRC20"));
        assertFalse(ChainType.isValid("INVALID"));
    }
}

/**
 * Tests for PaymentStatus.
 */
class PaymentStatusTest {

    @Test
    void testPaymentStatus() {
        assertEquals(1, PaymentStatus.PENDING);
        assertEquals(2, PaymentStatus.PAID);
        assertEquals(3, PaymentStatus.EXPIRED);
    }

    @Test
    void testGetName() {
        assertEquals("Pending", PaymentStatus.getName(1));
        assertEquals("Paid", PaymentStatus.getName(2));
        assertEquals("Expired", PaymentStatus.getName(3));
        assertEquals("Unknown", PaymentStatus.getName(99));
    }

    @Test
    void testStatusChecks() {
        assertTrue(PaymentStatus.isPending(1));
        assertFalse(PaymentStatus.isPending(2));

        assertTrue(PaymentStatus.isPaid(2));
        assertFalse(PaymentStatus.isPaid(1));

        assertTrue(PaymentStatus.isExpired(3));
        assertFalse(PaymentStatus.isExpired(1));
    }
}
