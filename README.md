# Cryptome Pay Java SDK

> Official Java SDK for Cryptome Pay - Multi-chain cryptocurrency payment gateway

[![Maven Central](https://img.shields.io/maven-central/v/com.cryptomepay/cryptomepay-java.svg)](https://search.maven.org/artifact/com.cryptomepay/cryptomepay-java)
[![Java](https://img.shields.io/badge/Java-11%2B-blue.svg)](https://www.oracle.com/java/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

## Installation

### Maven

```xml
<dependency>
    <groupId>com.cryptomepay</groupId>
    <artifactId>cryptomepay-java</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Gradle

```groovy
implementation 'com.cryptomepay:cryptomepay-java:1.0.0'
```

## Quick Start

```java
import com.cryptomepay.*;

public class Example {
    public static void main(String[] args) throws Exception {
        CryptomePayClient client = new CryptomePayClient(
            "sk_live_your_api_key",
            "your_api_secret"
        );

        // Create a payment
        CreatePaymentParams params = new CreatePaymentParams()
            .setOrderId("ORDER_001")
            .setCurrency("USDT")
            .setAmount(100.00)
            .setNotifyUrl("https://your-site.com/webhook")
            .setChainType(ChainType.BSC);

        ApiResponse<PaymentData> response = client.createPayment(params);

        if (response.isSuccess()) {
            System.out.println("Payment URL: " + response.getData().getPaymentUrl());
            System.out.println("Amount: " + response.getData().getActualAmount() + " USDT");
        }
    }
}
```

## Features

- **Multi-chain support**: TRC20, BSC, Polygon, Ethereum, Arbitrum
- **Non-custodial**: Payments go directly to your wallet
- **Java 11+**: Modern Java with type safety
- **Spring Boot ready**: Easy integration with Spring Boot
- **Thread-safe**: Can be shared across threads

## Usage

### Create Payment

```java
import com.cryptomepay.*;

CryptomePayClient client = new CryptomePayClient("sk_live_xxx", "your_secret");

CreatePaymentParams params = new CreatePaymentParams()
    .setOrderId("ORDER_" + System.currentTimeMillis())
    .setCurrency("USDT")
    .setAmount(100.00)
    .setNotifyUrl("https://example.com/webhook")
    .setRedirectUrl("https://example.com/success")  // Optional
    .setChainType(ChainType.BSC);

ApiResponse<PaymentData> response = client.createPayment(params);

if (response.isSuccess()) {
    PaymentData data = response.getData();
    System.out.println("Trade ID: " + data.getTradeId());
    System.out.println("Pay " + data.getActualAmount() + " USDT to " + data.getToken());
    System.out.println("Payment URL: " + data.getPaymentUrl());
}
```

### Query Payment

```java
// By trade_id
ApiResponse<OrderData> result = client.queryPaymentByTradeId("CP202312271648380592");

// By order_id
ApiResponse<OrderData> result = client.queryPaymentByOrderId("ORDER_001");

if (result.isSuccess()) {
    OrderData order = result.getData();
    System.out.println("Status: " + PaymentStatus.getName(order.getStatus()));

    if (order.isPaid()) {
        System.out.println("TX: " + order.getBlockTransactionId());
    }
}
```

### List Orders

```java
ListOrdersParams params = new ListOrdersParams()
    .setPage(1)
    .setPageSize(20)
    .setStatus(PaymentStatus.PAID)
    .setChainType(ChainType.BSC)
    .setStartDate("2025-12-01")
    .setEndDate("2025-12-31");

ApiResponse<OrderListData> response = client.listOrders(params);

for (OrderData order : response.getData().getList()) {
    System.out.println(order.getOrderId() + ": " + order.getActualAmount() + " USDT");
}

System.out.println("Total: " + response.getData().getTotal() + " orders");
```

### Verify Webhook Signature

```java
import java.util.Map;

// In your webhook handler
public void handleWebhook(Map<String, Object> payload) {
    if (!client.verifyWebhookSignature(payload)) {
        throw new SecurityException("Invalid signature");
    }

    int status = ((Number) payload.get("status")).intValue();
    if (PaymentStatus.isPaid(status)) {
        String orderId = (String) payload.get("order_id");
        String txHash = (String) payload.get("block_transaction_id");
        // Fulfill order...
    }
}
```

### Sandbox Environment

```java
// Switch to sandbox for testing
client.useSandbox();

// Create test payment
CreatePaymentParams params = new CreatePaymentParams()
    .setOrderId("TEST_001")
    .setCurrency("USDT")
    .setAmount(100.01)  // Auto-success amount
    .setNotifyUrl("https://webhook.site/test");

ApiResponse<PaymentData> response = client.createPayment(params);

// Switch back to production
client.useProduction();
```

## Spring Boot Integration

### Configuration

```java
// src/main/java/com/example/config/CryptomePayConfig.java

@Configuration
public class CryptomePayConfig {

    @Value("${cryptomepay.api-key}")
    private String apiKey;

    @Value("${cryptomepay.api-secret}")
    private String apiSecret;

    @Bean
    public CryptomePayClient cryptomePayClient() {
        return new CryptomePayClient(apiKey, apiSecret);
    }
}
```

```yaml
# application.yml
cryptomepay:
  api-key: ${CRYPTOMEPAY_API_KEY}
  api-secret: ${CRYPTOMEPAY_API_SECRET}
```

### Controller

```java
// src/main/java/com/example/controller/PaymentController.java

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final CryptomePayClient cryptomePayClient;
    private final OrderService orderService;

    public PaymentController(CryptomePayClient cryptomePayClient, OrderService orderService) {
        this.cryptomePayClient = cryptomePayClient;
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<?> createPayment(@RequestBody CreatePaymentRequest request) {
        try {
            // Create order in database
            Order order = orderService.create(request.getUserId(), request.getAmount());

            // Create payment
            CreatePaymentParams params = new CreatePaymentParams()
                .setOrderId("ORD_" + order.getId())
                .setCurrency(order.getCurrency())
                .setAmount(order.getAmount())
                .setNotifyUrl("https://api.example.com/webhooks/cryptomepay")
                .setRedirectUrl("https://example.com/orders/" + order.getId())
                .setChainType(ChainType.BSC);

            ApiResponse<PaymentData> response = cryptomePayClient.createPayment(params);

            if (!response.isSuccess()) {
                return ResponseEntity.badRequest().body(Map.of("error", response.getMessage()));
            }

            // Update order with trade_id
            order.setTradeId(response.getData().getTradeId());
            orderService.save(order);

            return ResponseEntity.ok(Map.of(
                "success", true,
                "paymentUrl", response.getData().getPaymentUrl(),
                "tradeId", response.getData().getTradeId()
            ));

        } catch (CryptomePayException e) {
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/webhooks/cryptomepay")
    public ResponseEntity<String> webhook(@RequestBody Map<String, Object> payload) {
        // Verify signature
        if (!cryptomePayClient.verifyWebhookSignature(payload)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid signature");
        }

        String orderId = ((String) payload.get("order_id")).replace("ORD_", "");
        Order order = orderService.findById(Long.parseLong(orderId));

        if (order == null || order.getStatus().equals("paid")) {
            return ResponseEntity.ok("ok");
        }

        int status = ((Number) payload.get("status")).intValue();
        if (PaymentStatus.isPaid(status)) {
            order.setStatus("paid");
            order.setTxHash((String) payload.get("block_transaction_id"));
            order.setPaidAmount(((Number) payload.get("actual_amount")).doubleValue());
            order.setPaidAt(LocalDateTime.now());
            orderService.save(order);

            // Trigger fulfillment
            orderService.fulfill(order);
        }

        return ResponseEntity.ok("ok");
    }
}
```

## Constants

```java
import com.cryptomepay.*;

// Chain types
ChainType.TRC20      // TRON network
ChainType.BSC        // BNB Smart Chain
ChainType.POLYGON    // Polygon PoS
ChainType.ETH        // Ethereum Mainnet
ChainType.ARBITRUM   // Arbitrum One

// Payment status
PaymentStatus.PENDING  // 1
PaymentStatus.PAID     // 2
PaymentStatus.EXPIRED  // 3

// Helper methods
PaymentStatus.getName(2)     // "Paid"
PaymentStatus.isPaid(2)      // true
ChainType.isValid("BSC")     // true
```

## Error Handling

```java
import com.cryptomepay.*;
import com.cryptomepay.exception.*;

CryptomePayClient client = new CryptomePayClient("xxx", "secret");

try {
    CreatePaymentParams params = new CreatePaymentParams()
        .setOrderId("ORDER_001")
        .setCurrency("USDT")
        .setAmount(100.00)
        .setNotifyUrl("https://example.com/webhook");

    ApiResponse<PaymentData> response = client.createPayment(params);

    if (!response.isSuccess()) {
        System.out.println("API error: " + response.getMessage());
        System.out.println("Request ID: " + response.getRequestId());
    }

} catch (NetworkException e) {
    System.out.println("Network error: " + e.getMessage());
} catch (ApiException e) {
    System.out.println("API error: " + e.getMessage());
    System.out.println("Status code: " + e.getStatusCode());
    System.out.println("Request ID: " + e.getRequestId());
} catch (CryptomePayException e) {
    System.out.println("Error: " + e.getMessage());
}
```

## API Reference

### CryptomePayClient

| Method | Description |
|--------|-------------|
| `createPayment(CreatePaymentParams)` | Create a new payment |
| `queryPaymentByTradeId(String)` | Query payment by trade_id |
| `queryPaymentByOrderId(String)` | Query payment by order_id |
| `listOrders(ListOrdersParams)` | List orders with filters |
| `verifyWebhookSignature(Map)` | Verify webhook signature |
| `useSandbox()` | Switch to sandbox environment |
| `useProduction()` | Switch to production environment |

## Requirements

- Java 11 or higher
- OkHttp 4.x
- Gson 2.x

## License

MIT License - see [LICENSE](LICENSE) for details.

## Support

- Documentation: https://docs.cryptomepay.com
- Email: support@cryptomepay.com
- GitHub Issues: https://github.com/cryptome-ai/cryptome-pay-java/issues
