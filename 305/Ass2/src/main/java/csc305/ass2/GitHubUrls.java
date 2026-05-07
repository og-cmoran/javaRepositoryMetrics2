package csc305.ass2;

import java.awt.Component;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.swing.JOptionPane;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * @author Christian Moran
 * @version 1.0
 * GitHubUrls class that is used to validate and expand the GitHub URL.
 */
public final class GitHubUrls {
    private static final int PER_PAGE = 100;
    private static final String UA = "csc305-ass1/1.0";
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    private GitHubUrls() {
    }

    public static String requireGitHubHttpUrl(String input) {
        String t = input.trim();
        if (t.startsWith("github.com/")) {
            t = "https://" + t;
        }
        t = t.replace("https://www.github.com/", "https://github.com/");
        t = t.replace("http://www.github.com/", "http://github.com/");
        if (!t.startsWith("https://github.com/") && !t.startsWith("http://github.com/")) {
            throw new IllegalArgumentException(
                    "Not a GitHub URL. Use File → Open, or paste https://github.com/owner/repo (or /tree/branch, /blob/...).");
        }
        return t;
    }

    public static String expandProfileToRepository(Component parent, String githubUrl, String token)
            throws IOException {
        String owner = pathSegmentIfProfileOnly(githubUrl);
        if (owner == null) {
            return githubUrl;
        }
        List<String> repos = listRepositoryFullNames(owner, token);
        if (repos.isEmpty()) {
            throw new IOException("No public repositories were returned for " + owner
                    + ". Add GITHUB_TOKEN for private access, or paste a full repository URL (org/repo).");
        }
        if (repos.size() == 1) {
            return "https://github.com/" + repos.get(0);
        }
        String chosen = (String) JOptionPane.showInputDialog(
                parent,
                "That link is a user or organization, not a single repository. Choose a repository:",
                "Select repository",
                JOptionPane.QUESTION_MESSAGE,
                null,
                repos.toArray(),
                repos.get(0));
        if (chosen == null) {
            return null;
        }
        return "https://github.com/" + chosen;
    }

    public static String pathSegmentIfProfileOnly(String url) {
        try {
            URI u = URI.create(url.trim().replace(" ", "%20"));
            if (u.getHost() == null) {
                return null;
            }
            if (!"github.com".equalsIgnoreCase(u.getHost()) && !"www.github.com".equalsIgnoreCase(u.getHost())) {
                return null;
            }
            String path = u.getPath();
            if (path == null) {
                return null;
            }
            path = path.replaceFirst("/+$", "");
            if (path.isEmpty() || !path.startsWith("/")) {
                return null;
            }
            String rest = path.substring(1);
            if (rest.isEmpty() || rest.contains("/")) {
                return null;
            }
            for (String reserved : new String[] {
                    "settings", "new", "notifications", "explore", "marketplace", "pricing", "sponsors"}) {
                if (reserved.equalsIgnoreCase(rest)) {
                    return null;
                }
            }
            return rest;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public static List<String> listRepositoryFullNames(String orgOrUser, String token) throws IOException {
        String orgUrl = "https://api.github.com/orgs/" + enc(orgOrUser) + "/repos?per_page=" + PER_PAGE + "&sort=full_name";
        String body = getJsonOrNullOn404(orgUrl, token);
        if (body == null) {
            String userUrl = "https://api.github.com/users/" + enc(orgOrUser) + "/repos?per_page=" + PER_PAGE
                    + "&sort=full_name";
            body = getJsonOrNullOn404(userUrl, token);
        }
        if (body == null) {
            throw new IOException("Could not find GitHub organization or user: " + orgOrUser);
        }
        return parseFullNames(body);
    }

    private static List<String> parseFullNames(String body) {
        JSONArray arr = new JSONArray(body);
        List<String> all = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.getJSONObject(i);
            if (o.has("full_name")) {
                all.add(o.getString("full_name"));
            }
        }
        Collections.sort(all);
        return all;
    }

    private static String getJsonOrNullOn404(String apiUrl, String token) throws IOException {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(apiUrl))
                .header("Accept", "application/vnd.github+json")
                .header("X-GitHub-Api-Version", "2022-11-28")
                .header("User-Agent", UA)
                .GET()
                .timeout(Duration.ofSeconds(30));
        if (token != null && !token.isBlank()) {
            b.header("Authorization", "Bearer " + token.trim());
        }
        try {
            HttpResponse<String> resp = HTTP.send(b.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (resp.statusCode() == 404) {
                return null;
            }
            if (resp.statusCode() != 200) {
                String msg = resp.body();
                try {
                    msg = new JSONObject(msg).optString("message", msg);
                } catch (JSONException ignored) {
                }
                throw new IOException("GitHub API " + resp.statusCode() + ": " + msg);
            }
            return resp.body();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted", e);
        }
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8).replace("+", "%20");
    }
}
