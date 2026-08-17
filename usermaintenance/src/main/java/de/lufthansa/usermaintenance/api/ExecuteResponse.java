package de.lufthansa.usermaintenance.api;

public class ExecuteResponse {

    private boolean success;
    private String message;

    public ExecuteResponse() {
    }

    public ExecuteResponse(
            boolean success,
            String message) {

        this.success = success;
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}