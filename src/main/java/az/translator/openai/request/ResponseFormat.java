package az.translator.openai.request;

public class ResponseFormat {

    private String type = "json_object";

    public ResponseFormat() {
    }

    public ResponseFormat(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}