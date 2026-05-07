package csc305.ass2;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Christian Moran
 * @version 1.0
 * SourceMetrics class used to calc the source metrics for the repository.
 */
public final class SourceMetrics {
    public record FileText(String name, String text) {
    }

    private static final Pattern KEYWORDS = Pattern.compile("\\b(if|switch|while|for)\\b", Pattern.MULTILINE);
    private static final Pattern IMPORTS = Pattern.compile("(?m)^\\s*import\\s+([\\w\\.]+)\\s*;");
    private static final Pattern ABSTRACT_OR_INTERFACE =
            Pattern.compile("\\binterface\\b|\\babstract\\s+class\\b", Pattern.MULTILINE);

    private SourceMetrics() {
    }

    public static List<Square> toSquares(List<FileText> files) {
        if (files.isEmpty()) {
            return new ArrayList<>();
        }
        int n = files.size();
        Set<String> repoTypes = new HashSet<>();
        Map<String, Integer> typeToIndex = new HashMap<>();
        for (int i = 0; i < n; i++) {
            String type = baseTypeName(files.get(i).name());
            repoTypes.add(type);
            typeToIndex.put(type, i);
        }
        int[] lines = new int[n];
        // Cyclomatic complexity
        int[] cc = new int[n];
        int[] outgoing_deps = new int[n];
        int[] incoming_deps = new int[n];
        double[] instability = new double[n];
        int[] abstractness = new int[n];
        List<Set<String>> outgoing = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            String text = files.get(i).text();
            String code = removeComments(text);
            String selfType = baseTypeName(files.get(i).name());

            lines[i] = lineCount(text);
            cc[i] = countControlFlow(code);

            Set<String> deps = collectDependencies(code, repoTypes, selfType);
            outgoing.add(deps);
            outgoing_deps[i] = deps.size();

            abstractness[i] = isAbstractOrInterface(code) ? 1 : 0;
        }
        // Incoming dependencies
        for (int from = 0; from < n; from++) {
            for (String toType : outgoing.get(from)) {
                Integer to = typeToIndex.get(toType);
                if (to != null && to != from) {
                    incoming_deps[to]++;
                }
            }
        }
        // Instability
        for (int i = 0; i < n; i++) {
            int ce = outgoing_deps[i];
            int in = incoming_deps[i];
            instability[i] = (ce + in == 0) ? 0.0 : (double) ce / (ce + in);
        }
        int maxLoc = 0;
        double sumLoc = 0.0;
        for (int l : lines) {
            if (l > maxLoc) {
                maxLoc = l;
            }
            sumLoc += l;
        }
        double averageLoc = sumLoc / n;
        List<Square> out = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            float opacity = (maxLoc > 0) ? (float) lines[i] / maxLoc : 0.0f;
            out.add(new Square(files.get(i).name(), lines[i], cc[i], outgoing_deps[i], instability[i], abstractness[i], opacity,averageLoc));
        }

        return out;
    }

    private static String baseTypeName(String fileName) {
        if (fileName == null) {
            return "";
        }
        String n = fileName.trim();
        if (n.endsWith(".java")) {
            return n.substring(0, n.length() - 5);
        }
        return n;
    }

    private static Set<String> collectDependencies(String code, Set<String> repoTypes, String selfType) {
        Set<String> found = new HashSet<>();
        Matcher mi = IMPORTS.matcher(code);
        while (mi.find()) {
            String fqcn = mi.group(1);
            int dot = fqcn.lastIndexOf('.');
            String simple = dot >= 0 ? fqcn.substring(dot + 1) : fqcn;
            if (!simple.equals(selfType) && repoTypes.contains(simple)) {
                found.add(simple);
            }
        }
        for (String t : repoTypes) {
            if (t.equals(selfType)) {
                continue;
            }
            Pattern p = Pattern.compile("\\b" + Pattern.quote(t) + "\\b");
            if (p.matcher(code).find()) {
                found.add(t);
            }
        }
        return found;
    }

    private static boolean isAbstractOrInterface(String code) {
        return ABSTRACT_OR_INTERFACE.matcher(code).find();
    }

    private static int lineCount(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }

        String[] lines = text.split("\\R", -1);
        int count = 0;
        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                count++;
            }
        }
        return count;
    }

    private static int countControlFlow(String deCommented) {
        int n = 0;
        Matcher m = KEYWORDS.matcher(deCommented);
        while (m.find()) {
            n++;
        }
        return n;
    }

    private static String removeComments(String source) {
        if (source == null || source.isEmpty()) {
            return "";
        }
        String s = removeBlockComments(source);
        return removeLineComments(s);
    }

    private static String removeBlockComments(String s) {
        StringBuilder out = new StringBuilder();
        int i = 0;
        while (i < s.length()) {
            if (i < s.length() - 1 && s.charAt(i) == '/' && s.charAt(i + 1) == '*') {
                int j = s.indexOf("*/", i + 2);
                if (j < 0) {
                    break;
                }
                for (int k = i; k < j; k++) {
                    if (s.charAt(k) == '\n') {
                        out.append('\n');
                    } else {
                        out.append(' ');
                    }
                }
                i = j + 2;
            } else {
                out.append(s.charAt(i));
                i++;
            }
        }
        return out.toString();
    }

    private static String removeLineComments(String s) {
        String[] lines = s.split("\\R", -1);
        StringBuilder b = new StringBuilder();
        for (int l = 0; l < lines.length; l++) {
            if (l > 0) {
                b.append('\n');
            }
            inStringCopy(lines[l], b);
        }
        return b.toString();
    }

    private static void inStringCopy(String line, StringBuilder b) {
        boolean inDq = false;
        boolean inSq = false;
        int i = 0;
        while (i < line.length()) {
            char c = line.charAt(i);
            if (c == '"' && !inSq) {
                inDq = !inDq;
            } else if (c == '\'' && !inDq) {
                inSq = !inSq;
            } else if (!inDq && !inSq && c == '/' && i + 1 < line.length() && line.charAt(i + 1) == '/') {
                break;
            }
            b.append(c);
            i++;
        }
    }
}