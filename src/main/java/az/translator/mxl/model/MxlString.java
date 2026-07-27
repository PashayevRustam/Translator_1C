package az.translator.mxl.model;

public class MxlString {

    private final String location;

    private final String russian;

    public MxlString(
            String location,
            String russian) {

        this.location = location;
        this.russian = russian;
    }

    public String getLocation() {
        return location;
    }

    public String getRussian() {
        return russian;
    }
}