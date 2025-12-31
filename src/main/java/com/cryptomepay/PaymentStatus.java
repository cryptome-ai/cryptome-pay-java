package com.cryptomepay;

/**
 * Payment status constants.
 */
public final class PaymentStatus {

    public static final int PENDING = 1;
    public static final int PAID = 2;
    public static final int EXPIRED = 3;

    private PaymentStatus() {
        // Prevent instantiation
    }

    /**
     * Get human-readable status name.
     *
     * @param status status code
     * @return status name
     */
    public static String getName(int status) {
        if (status == PENDING) {
            return "Pending";
        } else if (status == PAID) {
            return "Paid";
        } else if (status == EXPIRED) {
            return "Expired";
        } else {
            return "Unknown";
        }
    }

    /**
     * Check if payment is pending.
     *
     * @param status status code
     * @return true if pending
     */
    public static boolean isPending(int status) {
        return status == PENDING;
    }

    /**
     * Check if payment is paid.
     *
     * @param status status code
     * @return true if paid
     */
    public static boolean isPaid(int status) {
        return status == PAID;
    }

    /**
     * Check if payment is expired.
     *
     * @param status status code
     * @return true if expired
     */
    public static boolean isExpired(int status) {
        return status == EXPIRED;
    }
}
