package de.lufthansa.usermaintenance.api;

import de.lufthansa.usermaintenance.service.ScriptService;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/api/execute")
public class ExecuteServlet extends HttpServlet {

    private final ScriptService scriptService =
            new ScriptService();

    private final ObjectMapper objectMapper =
            new ObjectMapper();

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType(
                "application/json");

        response.setCharacterEncoding(
                "UTF-8");
        response.setHeader(
                "Access-Control-Allow-Origin", "*");
        response.setHeader(
                "Access-Control-Allow-Methods", "POST, OPTIONS");
        response.setHeader(
                "Access-Control-Allow-Headers", "Content-Type, X-Requested-With");
        response.setHeader(
                "X-Content-Type-Options", "nosniff");
        response.setHeader(
                "X-Frame-Options", "DENY");

        String clientIp = request.getHeader("X-Forwarded-For");
        if (clientIp == null || clientIp.isEmpty()) {
            clientIp = request.getRemoteAddr();
        }

        try {

            ExecuteRequest executeRequest =
                    objectMapper.readValue(
                            request.getInputStream(),
                            ExecuteRequest.class);

            if (!executeRequest.isValid()) {
                response.setStatus(
                        HttpServletResponse.SC_BAD_REQUEST);
                ExecuteResponse executeResponse =
                        new ExecuteResponse(
                                false,
                                "Script name is required");
                objectMapper.writeValue(
                        response.getWriter(),
                        executeResponse);
                return;
            }

            String output =
                    scriptService.executeScript(
                            executeRequest.getScript());

            ExecuteResponse executeResponse =
                    new ExecuteResponse(
                            true,
                            output);

            response.setStatus(
                    HttpServletResponse.SC_OK);
            objectMapper.writeValue(
                    response.getWriter(),
                    executeResponse);

            logExecutionAudit(
                    clientIp,
                    executeRequest.getScript(),
                    "SUCCESS");

        } catch (IllegalArgumentException e) {

            response.setStatus(
                    HttpServletResponse.SC_BAD_REQUEST);
            ExecuteResponse executeResponse =
                    new ExecuteResponse(
                            false,
                            e.getMessage());
            objectMapper.writeValue(
                    response.getWriter(),
                    executeResponse);

            logExecutionAudit(
                    clientIp,
                    "unknown",
                    "VALIDATION_ERROR");

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            ExecuteResponse executeResponse =
                    new ExecuteResponse(
                            false,
                            "The selected task could not be executed. Please contact support if the problem persists.");

            objectMapper.writeValue(
                    response.getWriter(),
                    executeResponse);

            logExecutionAudit(
                    clientIp,
                    "unknown",
                    "EXECUTION_ERROR");
        }
    }

    private void logExecutionAudit(
            String clientIp,
            String scriptName,
            String status) {
        scriptService.logAudit(
                clientIp,
                scriptName,
                status);
    }

    @Override
    protected void doOptions(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader(
                "Access-Control-Allow-Origin", "*");
        response.setHeader(
                "Access-Control-Allow-Methods", "POST, OPTIONS");
        response.setHeader(
                "Access-Control-Allow-Headers", "Content-Type, X-Requested-With");
        response.setHeader(
                "X-Content-Type-Options", "nosniff");
        response.setStatus(
                HttpServletResponse.SC_OK);
    }
}
