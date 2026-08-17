package de.lufthansa.usermaintenance.api;

import de.lufthansa.usermaintenance.service.ConfigService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/api/config")
public class ConfigServlet extends HttpServlet {

    private final ConfigService configService =
            new ConfigService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        try {

            response.setContentType(
                    "application/json");

            response.setCharacterEncoding(
                    "UTF-8");

            response.getWriter().write(
                    configService.getConfig());

        } catch (Exception e) {

            throw new ServletException(e);
        }
    }
}
