package com.todolist.architecture;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads the imports of the real source files and checks the direction of every dependency. */
public class LayerTest {

    private static final Path ROOT = Path.of("src", "main", "java", "com", "todolist");
    private static final Pattern IMPORT = Pattern.compile("^import com\\.todolist\\.([a-z.]+)\\.[A-Z]");

    private static final Map<String, Set<String>> ALLOWED = Map.of(
            "model", Set.of(),
            "repository", Set.of("model"),
            "repository.memory", Set.of("model", "repository"),
            "service", Set.of("model", "repository"),
            "security", Set.of("model", "service"),
            "cli", Set.of("model", "service"),
            "app", Set.of("cli", "service", "repository", "repository.memory", "security"));

    @Test
    public void everyPackageImportsOnlyWhatItsLayerAllows() throws IOException {
        Map<String, Set<String>> violations = new TreeMap<>();
        List<Path> sources;
        try (var files = Files.walk(ROOT)) {
            sources = files.filter(file -> file.toString().endsWith(".java")).toList();
        }
        for (Path source : sources) {
            String layer = ROOT.relativize(source.getParent()).toString().replace('\\', '.').replace('/', '.');
            for (String line : Files.readAllLines(source)) {
                Matcher matcher = IMPORT.matcher(line);
                if (matcher.find() && !ALLOWED.get(layer).contains(matcher.group(1))) {
                    violations.computeIfAbsent(source.getFileName().toString(), key -> new TreeSet<>())
                            .add(matcher.group(1));
                }
            }
        }
        assertEquals(Map.of(), violations);
    }
}
