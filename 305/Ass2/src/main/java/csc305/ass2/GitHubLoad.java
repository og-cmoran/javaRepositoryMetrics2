package csc305.ass2;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javiergs.tulip.github.GitHubHandler;
import javiergs.tulip.github.URLFactory;
import javiergs.tulip.github.URLObject;

/**
 * @author Christian Moran
 * @version 1.0
 * GitHubLoad class that is used to fetch all files from the repository.
*/
public final class GitHubLoad {
    private GitHubLoad() {
    }

    public static List<SourceMetrics.FileText> fetchAllJava(GitHubHandler gh, String url) throws IOException {
        String u = normalizeUserInput(url);
        URLObject uo = URLFactory.parseGitHubUrl(u);
        if (!uo.isDirectory()) {
            throw new IOException("Not a directory URL. Use a repository or a /tree/... folder.");
        }
        @SuppressWarnings("rawtypes")
        List raw = gh.listFilesRecursive(u);
        if (raw == null) {
            return List.of();
        }
        @SuppressWarnings("unchecked")
        List<String> paths = (List<String>) raw;
        List<SourceMetrics.FileText> out = new ArrayList<>();
        for (String p : paths) {
            if (p == null || !p.toLowerCase().endsWith(".java")) {
                continue;
            }
            try {
                String name = fileNameOf(p);
                String text = gh.getFileContent(uo.owner, uo.repository, p, uo.revision);
                out.add(new SourceMetrics.FileText(name, text));
            } catch (IOException ignored) {}
        }
        return out;
    }

    private static String fileNameOf(String p) {
        int i = p.lastIndexOf('/');
        return i < 0 ? p : p.substring(i + 1);
    }

    private static String normalizeUserInput(String input) {
        if (input == null) {
            return "";
        }
        String t = input.trim();
        if (t.startsWith("github.com/")) {
            t = "https://" + t;
        }
        return t;
    }
}
