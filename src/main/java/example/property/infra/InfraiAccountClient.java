package example.property.infra;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public final class InfraiAccountClient {
    private static final String CAPABILITY = "auth.session.list_for_user";
    private final InfraiConfig config;
    private final HttpClient http;

    public InfraiAccountClient(InfraiConfig config) {
        this.config = config;
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    }

    public List<String> listSessions(String userId) throws IOException, InterruptedException {
        String body = send("GET", "/auth/session/list_for_user/" + encode(userId), "");
        List<String> ids = new ArrayList<>();
        int cursor = 0;
        while ((cursor = body.indexOf("session_id", cursor)) >= 0) {
            int colon = body.indexOf(':', cursor);
            int start = body.indexOf('"', colon) + 1;
            int end = body.indexOf('"', start);
            if (colon < 0 || start <= 0 || end < 0) break;
            ids.add(body.substring(start, end));
            cursor = end + 1;
        }
        return ids;
    }

    public void revokeSession(String sessionId, String idempotencyKey) throws IOException, InterruptedException {
        send("POST", "/auth/session/revoke/" + encode(sessionId),
                "{\"session_id\":\"" + json(sessionId) + "\",\"idempotency_key\":\""
                        + json(idempotencyKey) + "\"}");
    }

    public void revokeAccountKey(String keyId) throws IOException, InterruptedException {
        send("DELETE", "/account/keys/revoke/" + encode(keyId), "");
    }

    private String send(String method, String path, String body) throws IOException, InterruptedException {
        for (int attempt = 0; attempt < 4; attempt++) {
            HttpRequest request = HttpRequest.newBuilder(URI.create(config.baseUrl() + path))
                    .timeout(Duration.ofSeconds(20)).header("Authorization", "Bearer " + config.apiKey())
                    .header("Content-Type", "application/json").method(method, HttpRequest.BodyPublishers.ofString(body)).build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            String envelope = response.body();
            if (envelope.contains("\"ok\":false")) {
                throw new IOException("Infrai request rejected: " + envelope);
            }
            if (response.statusCode() == 429 && attempt < 3) {
                long retryAfter = response.headers().firstValue("Retry-After").map(Long::parseLong).orElse(1L << attempt);
                Thread.sleep(retryAfter * 1000L);
                continue;
            }
            if (response.statusCode() >= 500) throw new IOException("Infrai transport status " + response.statusCode());
            return envelope;
        }
        throw new IOException("Infrai request retry budget exhausted");
    }

    private static String encode(String value) { return value.replace(" ", "%20"); }
    private static String json(String value) { return value.replace("\\", "\\\\").replace("\"", "\\\""); }
}
