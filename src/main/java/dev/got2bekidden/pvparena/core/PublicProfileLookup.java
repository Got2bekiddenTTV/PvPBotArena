package dev.got2bekidden.pvparena.core;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Resolves public Java Edition profile data only. It never logs into an account,
 * requests credentials, or impersonates a player session.
 */
public final class PublicProfileLookup {
    public record PublicProfile(String username, String uuid, String skinUrl, String capeUrl) {}

    private static final Pattern ID = Pattern.compile("\"id\"\\s*:\\s*\"([0-9a-fA-F]{32})\"");
    private static final Pattern NAME = Pattern.compile("\"name\"\\s*:\\s*\"([A-Za-z0-9_]{1,16})\"");
    private static final Pattern VALUE = Pattern.compile("\"value\"\\s*:\\s*\"([A-Za-z0-9+/=]+)\"");
    private static final Pattern SKIN = Pattern.compile("\"SKIN\"\\s*:\\s*\\{[^}]*\"url\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern CAPE = Pattern.compile("\"CAPE\"\\s*:\\s*\\{[^}]*\"url\"\\s*:\\s*\"([^\"]+)\"");

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8)).build();

    public CompletableFuture<PublicProfile> lookup(String username) {
        if (username == null || !username.matches("[A-Za-z0-9_]{1,16}"))
            return CompletableFuture.failedFuture(new IllegalArgumentException("Enter a valid Java username."));
        URI uri = URI.create("https://api.mojang.com/users/profiles/minecraft/" + username);
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(12))
                .header("User-Agent", "PvPBotArena/0.1 (public profile lookup)")
                .GET().build();
        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
                .thenCompose(response -> {
                    if (response.statusCode() == 404)
                        return CompletableFuture.failedFuture(new IllegalArgumentException("Minecraft profile not found."));
                    if (response.statusCode() == 429)
                        return CompletableFuture.failedFuture(new IllegalStateException("Profile service rate limit; try again later."));
                    if (response.statusCode() / 100 != 2)
                        return CompletableFuture.failedFuture(new IllegalStateException("Profile service returned HTTP " + response.statusCode()));
                    String uuid = capture(ID, response.body());
                    String canonicalName = capture(NAME, response.body());
                    if (uuid == null || canonicalName == null)
                        return CompletableFuture.failedFuture(new IllegalStateException("Profile response was incomplete."));
                    return fetchSkin(canonicalName, uuid);
                });
    }

    private CompletableFuture<PublicProfile> fetchSkin(String name, String uuid) {
        URI uri = URI.create("https://sessionserver.mojang.com/session/minecraft/profile/" + uuid);
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(12)).GET().build();
        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
                .thenApply(response -> {
                    String skin = null, cape = null;
                    if (response.statusCode() / 100 == 2) {
                        String encoded = capture(VALUE, response.body());
                        if (encoded != null) {
                            try {
                                String decoded = new String(Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8);
                                skin = capture(SKIN, decoded);
                                cape = capture(CAPE, decoded);
                            } catch (IllegalArgumentException ignored) {
                                // Profile exists; texture metadata may be unavailable.
                            }
                        }
                    }
                    return new PublicProfile(name, uuid, skin, cape);
                });
    }

    private static String capture(Pattern pattern, String text) {
        Matcher matcher = pattern.matcher(text);
        return matcher.find() ? matcher.group(1) : null;
    }

    public static String dashedUuid(String uuid) {
        if (uuid == null || !uuid.matches("[0-9a-fA-F]{32}")) throw new IllegalArgumentException("Invalid UUID");
        return uuid.substring(0,8) + "-" + uuid.substring(8,12) + "-" + uuid.substring(12,16)
                + "-" + uuid.substring(16,20) + "-" + uuid.substring(20);
    }
}
