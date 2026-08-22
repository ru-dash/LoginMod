package dev.cookielogin;

import java.util.UUID;

/**
 * Resolved account data ready to be applied to the running client.
 *
 * @param name   Player name
 * @param uuid   Player UUID
 * @param token  Minecraft services (session) access token
 * @param online Whether this is an online (authenticated) account
 */
public record LoginData(String name, UUID uuid, String token, boolean online) {
    @Override
    public String toString() {
        return "LoginData{name='" + this.name + "', uuid=" + this.uuid + ", token=[TOKEN], online=" + this.online + '}';
    }

    /**
     * Builds a {@link LoginData} from an undashed Mojang profile id (as returned by
     * the Minecraft profile API).
     */
    public static LoginData ofDashless(String name, String dashlessUuid, String token) {
        return new LoginData(name, dashlessToUuid(dashlessUuid), token, true);
    }

    private static UUID dashlessToUuid(String id) {
        if (id.contains("-")) {
            return UUID.fromString(id);
        }
        if (id.length() != 32) {
            throw new IllegalArgumentException("Invalid Minecraft profile id: " + id);
        }
        String dashed = id.substring(0, 8) + "-" + id.substring(8, 12) + "-"
                + id.substring(12, 16) + "-" + id.substring(16, 20) + "-" + id.substring(20, 32);
        return UUID.fromString(dashed);
    }
}
