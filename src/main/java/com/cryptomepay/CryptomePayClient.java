package com.cryptomepay;

import com.cryptomepay.exception.ApiException;
import com.cryptomepay.exception.CryptomePayException;
import com.cryptomepay.exception.NetworkException;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import okhttp3.*;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.concurrent.TimeUnit;

/**
 * Cryptome Pay API Client
 *
 * <p>Example usage:</p>
 * <pre>{@code
 * CryptomePayClient client = new CryptomePayClient("sk_live_xxx", "your_secret");
 *
 * CreatePaymentParams params = new CreatePaymentParams()
 *     .setOrderId("ORDER_001")
 *     .setAmount(100.00)
 *     .setNotifyUrl("https://example.com/webhook")
 *     .setChainType(ChainType.BSC);
 *
 * ApiResponse<PaymentData> response = client.createPayment(params);
 * System.out.println("Payment URL: " + response.getData().getPaymentUrl());
 * }</pre>
 */
public class CryptomePayClient {

    public static final String VERSION = "1.0.0";
    public static final String PRODUCTION_URL = "https://api.cryptomepay.com/api/v1";
    public static final String SANDBOX_URL = "https://sandbox.cryptomepay.com/api/v1";

    private final String apiKey;
    private final String apiSecret;
    private String baseUrl;
    private final OkHttpClient httpClient;
    private final Gson gson;

    /**
     * Create a new CryptomePayClient with default settings.
     *
     * @param apiKey    Your API key
     * @param apiSecret Your API secret
     */
    public CryptomePayClient(String apiKey, String apiSecret) {
        this(apiKey, apiSecret, PRODUCTION_URL, 30);
    }

    /**
     * Create a new CryptomePayClient with custom settings.
     *
     * @param apiKey    Your API key
     * @param apiSecret Your API secret
     * @param baseUrl   Custom base URL
     * @param timeout   Request timeout in seconds
     */
    public CryptomePayClient(String apiKey, String apiSecret, String baseUrl, int timeout) {
        this.apiKey = apiKey;
        this.apiSecret = apiSecret;
        this.baseUrl = baseUrl.replaceAll("/+$", "");
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(timeout, TimeUnit.SECONDS)
                .writeTimeout(timeout, TimeUnit.SECONDS)
                .build();
        this.gson = new GsonBuilder()
                .setFieldNamingPolicy(com.google.gson.FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
                .create();
    }

    /**
     * Switch to sandbox environment.
     *
     * @return this client for chaining
     */
    public CryptomePayClient useSandbox() {
        this.baseUrl = SANDBOX_URL;
        return this;
    }

    /**
     * Switch to production environment.
     *
     * @return this client for chaining
     */
    public CryptomePayClient useProduction() {
        this.baseUrl = PRODUCTION_URL;
        return this;
    }

    /**
     * Create a new payment order.
     *
     * @param params Payment creation parameters
     * @return API response with payment data
     * @throws CryptomePayException on API or network errors
     */
    public ApiResponse<PaymentData> createPayment(CreatePaymentParams params) throws CryptomePayException {
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
        String nonce = generateNonce();

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("api_key", apiKey);
        body.put("timestamp", timestamp);
        body.put("nonce", nonce);
        body.put("order_id", params.getOrderId());
        body.put("amount", String.format("%.2f", params.getAmount()));
        body.put("notify_url", params.getNotifyUrl());

        if (params.getRedirectUrl() != null) {
            body.put("redirect_url", params.getRedirectUrl());
        }
        if (params.getChainType() != null) {
            body.put("chain_type", params.getChainType());
        }

        body.put("signature", generateSignature(body));

        Type responseType = new TypeToken<ApiResponse<PaymentData>>() {}.getType();
        return request("POST", "/order/create-transaction", body, responseType);
    }

    /**
     * Query payment by trade ID.
     *
     * @param tradeId The trade ID from createPayment response
     * @return API response with order data
     * @throws CryptomePayException on API or network errors
     */
    public ApiResponse<OrderData> queryPaymentByTradeId(String tradeId) throws CryptomePayException {
        Map<String, Object> params = new HashMap<>();
        params.put("trade_id", tradeId);

        Type responseType = new TypeToken<ApiResponse<OrderData>>() {}.getType();
        return request("GET", "/merchant/order/query", params, responseType);
    }

    /**
     * Query payment by order ID.
     *
     * @param orderId Your order ID
     * @return API response with order data
     * @throws CryptomePayException on API or network errors
     */
    public ApiResponse<OrderData> queryPaymentByOrderId(String orderId) throws CryptomePayException {
        Map<String, Object> params = new HashMap<>();
        params.put("order_id", orderId);

        Type responseType = new TypeToken<ApiResponse<OrderData>>() {}.getType();
        return request("GET", "/merchant/order/query", params, responseType);
    }

    /**
     * List orders with optional filters.
     *
     * @param params List orders parameters
     * @return API response with orders list
     * @throws CryptomePayException on API or network errors
     */
    public ApiResponse<OrderListData> listOrders(ListOrdersParams params) throws CryptomePayException {
        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("page", params.getPage());
        queryParams.put("page_size", params.getPageSize());

        if (params.getStatus() != null) {
            queryParams.put("status", params.getStatus());
        }
        if (params.getChainType() != null) {
            queryParams.put("chain_type", params.getChainType());
        }
        if (params.getStartDate() != null) {
            queryParams.put("start_date", params.getStartDate());
        }
        if (params.getEndDate() != null) {
            queryParams.put("end_date", params.getEndDate());
        }

        Type responseType = new TypeToken<ApiResponse<OrderListData>>() {}.getType();
        return request("GET", "/merchant/orders", queryParams, responseType);
    }

    /**
     * Verify webhook signature (supports both SHA256 and legacy MD5).
     *
     * @param payload The webhook payload as a map
     * @return true if signature is valid
     */
    public boolean verifyWebhookSignature(Map<String, Object> payload) {
        Object signatureObj = payload.get("signature");
        if (signatureObj == null) {
            return false;
        }

        String receivedSignature = signatureObj.toString().toLowerCase();

        // Get signature version (default to 1 for legacy MD5)
        int signatureVersion = 1;
        Object versionObj = payload.get("signature_version");
        if (versionObj != null) {
            try {
                signatureVersion = Integer.parseInt(versionObj.toString());
            } catch (NumberFormatException e) {
                signatureVersion = 1;
            }
        }

        String expectedSignature = calculateSignature(payload, signatureVersion).toLowerCase();

        return MessageDigest.isEqual(
                expectedSignature.getBytes(StandardCharsets.UTF_8),
                receivedSignature.getBytes(StandardCharsets.UTF_8)
        );
    }

    /**
     * Calculate signature based on version.
     *
     * @param params Parameters to sign
     * @param version Signature version (1=MD5, 2=SHA256)
     * @return Signature string
     */
    private String calculateSignature(Map<String, Object> params, int version) {
        // Filter and sort
        TreeMap<String, String> filtered = new TreeMap<>();
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();

            if (key.equals("signature") || key.equals("signature_version")) continue;
            if (value == null) continue;

            String strValue;
            // Format numbers correctly
            if (key.equals("amount") && value instanceof Number) {
                strValue = String.format("%.2f", ((Number) value).doubleValue());
            } else if (key.equals("actual_amount") && value instanceof Number) {
                strValue = String.format("%.4f", ((Number) value).doubleValue());
            } else {
                strValue = value.toString();
            }

            if (strValue.isEmpty()) continue;
            filtered.put(key, strValue);
        }

        // Build query string
        StringBuilder queryBuilder = new StringBuilder();
        for (Map.Entry<String, String> entry : filtered.entrySet()) {
            if (queryBuilder.length() > 0) {
                queryBuilder.append("&");
            }
            queryBuilder.append(entry.getKey()).append("=").append(entry.getValue());
        }

        String queryString = queryBuilder.toString();

        if (version == 2) {
            // HMAC-SHA256 (recommended)
            try {
                Mac mac = Mac.getInstance("HmacSHA256");
                SecretKeySpec secretKeySpec = new SecretKeySpec(apiSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
                mac.init(secretKeySpec);
                byte[] hash = mac.doFinal(queryString.getBytes(StandardCharsets.UTF_8));
                StringBuilder hexString = new StringBuilder();
                for (byte b : hash) {
                    String hex = Integer.toHexString(0xff & b);
                    if (hex.length() == 1) hexString.append('0');
                    hexString.append(hex);
                }
                return hexString.toString();
            } catch (Exception e) {
                throw new RuntimeException("HMAC-SHA256 error", e);
            }
        } else {
            // Legacy MD5 (deprecated)
            try {
                MessageDigest md = MessageDigest.getInstance("MD5");
                byte[] hash = md.digest((queryString + apiSecret).getBytes(StandardCharsets.UTF_8));
                StringBuilder hexString = new StringBuilder();
                for (byte b : hash) {
                    String hex = Integer.toHexString(0xff & b);
                    if (hex.length() == 1) hexString.append('0');
                    hexString.append(hex);
                }
                return hexString.toString();
            } catch (Exception e) {
                throw new RuntimeException("MD5 error", e);
            }
        }
    }

    /**
     * Generate HMAC-SHA256 signature for parameters.
     *
     * @param params Parameters to sign
     * @return HMAC-SHA256 signature (64 hex characters)
     */
    public String generateSignature(Map<String, Object> params) {
        // Filter and sort
        TreeMap<String, String> filtered = new TreeMap<>();
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();

            if (key.equals("signature")) continue;
            if (value == null) continue;

            String strValue = value.toString();
            if (strValue.isEmpty()) continue;

            filtered.put(key, strValue);
        }

        // Build query string
        StringBuilder queryBuilder = new StringBuilder();
        for (Map.Entry<String, String> entry : filtered.entrySet()) {
            if (queryBuilder.length() > 0) {
                queryBuilder.append("&");
            }
            queryBuilder.append(urlEncode(entry.getKey()))
                    .append("=")
                    .append(urlEncode(entry.getValue()));
        }

        // Generate HMAC-SHA256
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(apiSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(queryBuilder.toString().getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("HMAC-SHA256 error", e);
        }
    }

    /**
     * Generate a random nonce string.
     *
     * @return 32-character hex string
     */
    private String generateNonce() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[16];
        random.nextBytes(bytes);
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    }

    private String urlEncode(String value) {
        try {
            return java.net.URLEncoder.encode(value, StandardCharsets.UTF_8.name())
                    .replace("+", "%20")
                    .replace("*", "%2A")
                    .replace("%7E", "~");
        } catch (java.io.UnsupportedEncodingException e) {
            return value;
        }
    }

    private <T> T request(String method, String endpoint, Map<String, Object> data, Type responseType)
            throws CryptomePayException {

        String url = baseUrl + endpoint;
        Request.Builder requestBuilder = new Request.Builder()
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .header("User-Agent", "CryptomePay-Java/" + VERSION);

        RequestBody body = null;

        if (method.equals("GET")) {
            if (data != null && !data.isEmpty()) {
                HttpUrl.Builder urlBuilder = HttpUrl.parse(url).newBuilder();
                for (Map.Entry<String, Object> entry : data.entrySet()) {
                    if (entry.getValue() != null) {
                        urlBuilder.addQueryParameter(entry.getKey(), entry.getValue().toString());
                    }
                }
                url = urlBuilder.build().toString();
            }
            requestBuilder.url(url).get();
        } else {
            requestBuilder.url(url);
            if (data != null) {
                body = RequestBody.create(
                        gson.toJson(data),
                        MediaType.parse("application/json")
                );
            }
            if (method.equals("POST")) {
                requestBuilder.post(body);
            } else if (method.equals("PUT")) {
                requestBuilder.put(body);
            }
        }

        try {
            Response response = httpClient.newCall(requestBuilder.build()).execute();
            String responseBody = response.body() != null ? response.body().string() : "";

            if (!response.isSuccessful()) {
                throw new ApiException(
                        "HTTP " + response.code() + ": " + responseBody,
                        response.code()
                );
            }

            return gson.fromJson(responseBody, responseType);

        } catch (IOException e) {
            throw new NetworkException("Network error: " + e.getMessage(), e);
        }
    }

    /**
     * Get the current base URL.
     *
     * @return base URL
     */
    public String getBaseUrl() {
        return baseUrl;
    }

    /**
     * Get the API key.
     *
     * @return API key
     */
    public String getApiKey() {
        return apiKey;
    }
}
