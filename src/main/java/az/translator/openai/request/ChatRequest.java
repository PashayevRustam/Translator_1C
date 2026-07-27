package az.translator.openai.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class ChatRequest {

    private String model;

    private List<Message> messages;

    @JsonProperty("response_format")
    private ResponseFormat responseFormat;

    private double temperature = 0;

    public ChatRequest() {
    }

    public ChatRequest(String model,
                       List<Message> messages,
                       ResponseFormat responseFormat) {

        this.model = model;
        this.messages = messages;
        this.responseFormat = responseFormat;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public List<Message> getMessages() {
        return messages;
    }

    public void setMessages(List<Message> messages) {
        this.messages = messages;
    }

    public ResponseFormat getResponseFormat() {
        return responseFormat;
    }

    public void setResponseFormat(ResponseFormat responseFormat) {
        this.responseFormat = responseFormat;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }
}