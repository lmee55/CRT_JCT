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
            response.setHeader(
                    "Access-Control-Allow-Origin", "*");
            response.setHeader(
                    "Access-Control-Allow-Methods", "GET, OPTIONS");
            response.setHeader(
                    "Access-Control-Allow-Headers", "Content-Type");
            response.setHeader(
                    "X-Content-Type-Options", "nosniff");
            response.setHeader(
                    "X-Frame-Options", "DENY");
            response.setHeader(
                    "Cache-Control", "public, max-age=3600");

            response.getWriter().write(
                    configService.getConfig());

        } catch (Exception e) {

            response.setStatus(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            throw new ServletException(e);
        }
    }

    @Override
    protected void doOptions(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader(
                "Access-Control-Allow-Origin", "*");
        response.setHeader(
                "Access-Control-Allow-Methods", "GET, OPTIONS");
        response.setHeader(
                "Access-Control-Allow-Headers", "Content-Type");
        response.setHeader(
                "X-Content-Type-Options", "nosniff");
        response.setStatus(
                HttpServletResponse.SC_OK);
    }
}
