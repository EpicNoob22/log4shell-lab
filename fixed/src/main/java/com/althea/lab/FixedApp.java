package com.althea.lab;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

/**
 * Application CORRIGÉE — Log4Shell (CVE-2021-44228)
 * 
 * Corrections appliquées :
 * 1. Log4j mis à jour vers 2.17.1 (patch officiel)
 * 2. Variable LOG4J_FORMAT_MSG_NO_LOOKUPS=true (défense en profondeur)
 * 3. Sanitisation des inputs avant logging
 * 4. Validation des paramètres utilisateur
 */
public class FixedApp {

    // Log4j 2.17.1 — VERSION CORRIGÉE (JNDI lookup désactivé par défaut)
    private static final Logger logger = LogManager.getLogger(FixedApp.class);

    // Pattern de sanitisation : bloque les caractères JNDI dangereux
    private static final Pattern DANGEROUS_PATTERN = Pattern.compile(
        "\\$\\{.*?\\}|%\\{.*?\\}",
        Pattern.CASE_INSENSITIVE
    );

    public static void main(String[] args) throws Exception {
        System.out.println("=================================================");
        System.out.println("  App CORRIGÉE Log4Shell — CVE-2021-44228 PATCHED");
        System.out.println("  Log4j version : 2.17.1 (SECURE)");
        System.out.println("  Serveur démarré sur http://localhost:8081");
        System.out.println("=================================================\n");

        System.out.println("[SÉCURITÉ] Corrections appliquées :");
        System.out.println("  ✅ Log4j 2.17.1 — JNDI lookup désactivé par défaut");
        System.out.println("  ✅ Sanitisation des inputs avant logging");
        System.out.println("  ✅ Validation et rejet des payloads suspects\n");

        HttpServer server = HttpServer.create(new InetSocketAddress(8081), 0);
        server.createContext("/login", new LoginHandler());
        server.createContext("/", new HomeHandler());
        server.start();

        System.out.println("[INFO] Serveur sécurisé démarré sur le port 8081");
    }

    /**
     * Sanitise l'input avant de le logger.
     * Neutralise les patterns JNDI et autres injections Log4j.
     */
    public static String sanitize(String input) {
        if (input == null) return "null";
        // Supprime les expressions ${...} potentiellement dangereuses
        String sanitized = DANGEROUS_PATTERN.matcher(input).replaceAll("[BLOCKED]");
        // Limite la longueur
        if (sanitized.length() > 100) {
            sanitized = sanitized.substring(0, 100) + "...[TRUNCATED]";
        }
        return sanitized;
    }

    static class HomeHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String response = "<html><body>"
                + "<h1>App CORRIGÉE — Log4Shell patché</h1>"
                + "<p>Log4j 2.17.1 — JNDI lookup désactivé</p>"
                + "<p>Test : <a href='/login?username=alice'>/login?username=alice</a></p>"
                + "<p>Test payload (neutralisé) : "
                + "<a href='/login?username=${jndi:ldap://127.0.0.1:1389/exploit}'>"
                + "/login?username=${jndi:...}</a></p>"
                + "</body></html>";
            exchange.sendResponseHeaders(200, response.getBytes().length);
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
        }
    }

    static class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String query = exchange.getRequestURI().getQuery();
            String rawUsername = "anonymous";

            if (query != null && query.startsWith("username=")) {
                rawUsername = URLDecoder.decode(query.substring(9), StandardCharsets.UTF_8);
            }

            // ✅ CORRECTION 1 : Sanitisation de l'input avant logging
            String safeUsername = sanitize(rawUsername);

            // ✅ CORRECTION 2 : Log4j 2.17.1 — même sans sanitisation,
            // les JNDI lookups sont désactivés par défaut
            logger.info("Tentative de connexion : {}", safeUsername);

            // ✅ CORRECTION 3 : Rejet des inputs suspects
            String response;
            if (!rawUsername.equals(safeUsername)) {
                logger.warn("Input suspect détecté et bloqué pour : {}", safeUsername);
                response = "⛔ Payload suspect détecté et neutralisé. Accès refusé.";
                exchange.sendResponseHeaders(400, response.getBytes().length);
            } else {
                response = "✅ Bonjour " + safeUsername + " ! (Log4j 2.17.1 — sécurisé)";
                exchange.sendResponseHeaders(200, response.getBytes().length);
            }

            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
        }
    }
}
