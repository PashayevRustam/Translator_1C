package az.translator.mxl.parser;

import az.translator.mxl.model.MxlString;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MxlReader {

    private static final String LOCATION_COLUMN =
            "Расположение";

    private static final String RUSSIAN_COLUMN =
            "Русский (ru)";

    private static final String AZERBAIJANI_COLUMN =
            "fcАзербайджанский (az)";

    public List<MxlString> read(
            BufferedReader reader)
            throws IOException {

        List<MxlString> result =
                new ArrayList<>();

        List<String> headers = readRow(reader);

        if (headers == null) {
            return result;
        }

        int locationIndex =
                headers.indexOf(LOCATION_COLUMN);

        int russianIndex =
                headers.indexOf(RUSSIAN_COLUMN);

        int azIndex =
                headers.indexOf(AZERBAIJANI_COLUMN);

        if (locationIndex < 0) {
            throw new IOException(
                    "Не найдена колонка \"" +
                            LOCATION_COLUMN + "\"");
        }

        if (russianIndex < 0) {
            throw new IOException(
                    "Не найдена колонка \"" +
                            RUSSIAN_COLUMN + "\"");
        }

        if (azIndex < 0) {
            throw new IOException(
                    "Не найдена колонка \"" +
                            AZERBAIJANI_COLUMN + "\"");
        }

        List<String> row;

        while ((row = readRow(reader)) != null) {

            if (row.size() <= russianIndex) {
                continue;
            }

            String russian =
                    row.get(russianIndex);

            if (russian == null
                    || russian.isBlank()) {

                continue;
            }

            String location =
                    row.get(locationIndex);

            result.add(
                    new MxlString(
                            location,
                            russian
                    )
            );
        }

        return result;
    }

    private List<String> readRow(
            BufferedReader reader)
            throws IOException {

        String line;

        while ((line = reader.readLine()) != null) {

            line = line.trim();

            if (line.isEmpty()) {
                continue;
            }

            List<String> row =
                    parseLine(line);

            if (!row.isEmpty()) {
                return row;
            }
        }

        return null;
    }

    private List<String> parseLine(
            String line) {

        List<String> values =
                new ArrayList<>();

        boolean inString = false;

        StringBuilder value =
                new StringBuilder();

        for (int i = 0; i < line.length(); i++) {

            char c = line.charAt(i);

            if (c == '"') {

                inString = !inString;

                continue;
            }

            if (c == ','
                    && !inString) {

                values.add(value.toString());

                value.setLength(0);

                continue;
            }

            if (c == '{'
                    || c == '}') {

                continue;
            }

            value.append(c);
        }

        values.add(value.toString());

        return values;
    }

}