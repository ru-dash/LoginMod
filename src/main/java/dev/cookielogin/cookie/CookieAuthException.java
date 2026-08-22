package dev.cookielogin.cookie;

/**
 * Cookie import / authentication failure with an optional human-readable reason.
 */
public class CookieAuthException extends Exception {
    private static final long serialVersionUID = 1L;
    private final String reasonKey;

    public CookieAuthException(String message) {
        this(message, null);
    }

    public CookieAuthException(String message, String reasonKey) {
        super(message);
        this.reasonKey = reasonKey;
    }

    public String reasonKey() {
        return this.reasonKey;
    }
}
