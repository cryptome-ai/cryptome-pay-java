package com.cryptomepay;

/**
 * Supported blockchain networks.
 */
public final class ChainType {

    public static final String TRC20 = "TRC20";
    public static final String BSC = "BSC";
    public static final String POLYGON = "POLYGON";
    public static final String ETH = "ETH";
    public static final String ARBITRUM = "ARBITRUM";

    private ChainType() {
        // Prevent instantiation
    }

    /**
     * Get all supported chain types.
     *
     * @return array of chain types
     */
    public static String[] all() {
        return new String[]{TRC20, BSC, POLYGON, ETH, ARBITRUM};
    }

    /**
     * Check if a chain type is valid.
     *
     * @param chainType chain type to check
     * @return true if valid
     */
    public static boolean isValid(String chainType) {
        for (String type : all()) {
            if (type.equals(chainType)) {
                return true;
            }
        }
        return false;
    }
}
