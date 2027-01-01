package com.todolist.behavior;

import com.todolist.app.Main;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Iterator;
import java.util.List;

/**
 * Plays a scenario file through the real program and returns the full screen transcript.
 *
 * <p>In a scenario file a line starting with {@code #} is a comment, {@code @days N} moves the clock
 * forward, and every other line is what the user types. The same files are used before and after
 * the refactoring, so equal transcripts mean equal behaviour.
 */
final class ScenarioRunner {

    private ScenarioRunner() {
    }

    static String play(Path scenario) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        MovableClock clock = new MovableClock(Instant.parse("2027-01-10T08:00:00Z"));
        Main.run(new ScriptedInput(Files.readAllLines(scenario), clock, out), out, clock);
        return bytes.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    /** Feeds the typed lines to the program and echoes them, as a terminal would. */
    private static final class ScriptedInput extends BufferedReader {

        private final Iterator<String> lines;
        private final MovableClock clock;
        private final PrintStream out;

        ScriptedInput(List<String> lines, MovableClock clock, PrintStream out) {
            super(new StringReader(""));
            this.lines = lines.iterator();
            this.clock = clock;
            this.out = out;
        }

        @Override
        public String readLine() {
            while (lines.hasNext()) {
                String line = lines.next();
                if (line.startsWith("#")) {
                    continue;
                }
                if (line.startsWith("@days ")) {
                    clock.forwardDays(Integer.parseInt(line.substring(6)));
                    continue;
                }
                out.println(line);
                return line;
            }
            return null;
        }
    }

    private static final class MovableClock extends Clock {

        private Instant now;

        MovableClock(Instant now) {
            this.now = now;
        }

        void forwardDays(int days) {
            now = now.plus(days, ChronoUnit.DAYS);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}
