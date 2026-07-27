package az.translator.model;

import java.util.ArrayList;
import java.util.List;

public class TranslationRecord {

    private long id;

    private final String source;

    private String target;

    private final List<TranslationOccurrence> occurrences =
            new ArrayList<>();

    public TranslationRecord(long id, String source) {

        this.id = id;
        this.source = source;

    }

    public TranslationRecord(String source) {

        this(0, source);

    }

    public long getId() {

        return id;

    }

    public void setId(long id) {

        this.id = id;

    }

    public String getSource() {

        return source;

    }

    public String getTarget() {

        return target;

    }

    public void setTarget(String target) {

        this.target = target;

    }

    public void addOccurrence(TranslationOccurrence occurrence) {

        occurrences.add(occurrence);

    }

    public List<TranslationOccurrence> getOccurrences() {

        return occurrences;

    }

    public int getCount() {

        return occurrences.size();

    }

    @Override
    public String toString() {

        return String.format(
                "%5d | %-45s",
                occurrences.size(),
                source
        );

    }

}