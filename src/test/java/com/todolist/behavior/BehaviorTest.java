package com.todolist.behavior;

import static org.junit.Assert.assertEquals;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameter;
import org.junit.runners.Parameterized.Parameters;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Compares every scenario with the transcript recorded from the initial version. */
@RunWith(Parameterized.class)
public class BehaviorTest {

    private static final Path FOLDER = Path.of("src", "test", "resources", "scenarios");

    @Parameter
    public String name;

    @Parameters(name = "{0}")
    public static List<String> scenarios() throws IOException {
        try (Stream<Path> files = Files.list(FOLDER)) {
            return files.map(file -> file.getFileName().toString())
                    .filter(file -> file.endsWith(".in.txt"))
                    .map(file -> file.replace(".in.txt", ""))
                    .sorted()
                    .collect(Collectors.toList());
        }
    }

    @Test
    public void matchesTheRecordedTranscript() throws IOException {
        String actual = ScenarioRunner.play(FOLDER.resolve(name + ".in.txt"));
        Path recorded = FOLDER.resolve(name + ".out.txt");
        if (Boolean.getBoolean("record")) { // -Drecord=true, used once on the initial version
            Files.writeString(recorded, actual);
        }
        assertEquals(Files.readString(recorded).replace("\r\n", "\n"), actual);
    }
}
