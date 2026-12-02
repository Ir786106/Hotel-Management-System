package Hotel.Management.System;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.stream.Collectors;

final class RoomCsv {
    private RoomCsv() {}

    static void write(Path path, List<List<String>> rows) throws IOException {
        try (var writer = Files.newBufferedWriter(path, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
            for (var row : rows) {
                writer.write(row.stream().map(RoomCsv::encode).collect(Collectors.joining(",")));
                writer.write("\r\n");
            }
        }
    }

    static String encode(String value) {
        String normalized = value.stripLeading();
        if ((!normalized.isEmpty() && "=+-@".indexOf(normalized.charAt(0)) >= 0)
                || value.startsWith("\t") || value.startsWith("\r") || value.startsWith("\n")) {
            value = "'" + value;
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
