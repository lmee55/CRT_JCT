package de.lufthansa.usermaintenance.api;

public class ExecuteRequest {

    private String script;

    public String getScript() {
        return script;
    }

    public void setScript(String script) {
        if (script != null) {
            this.script = script.trim();
        } else {
            this.script = script;
        }
    }

    public boolean isValid() {
        return script != null && !script.isBlank();
    }
}