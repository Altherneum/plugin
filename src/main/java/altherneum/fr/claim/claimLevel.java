package altherneum.fr.claim;

public enum claimLevel {
    OFF, FRIENDS, ALL;

    public static claimLevel fromString(String value) {
        if (value == null) {
            return OFF;
        }
        try {
            return valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return OFF;
        }
    }
}
