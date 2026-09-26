package com.krct.cab.config;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.ui.Model;
import org.springframework.beans.factory.annotation.Value;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.PrintWriter;
import java.io.StringWriter;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    @Value("${app.debug:false}")
    private boolean debugEnabled;

    @ExceptionHandler(Exception.class)
    public String handleException(Exception ex, Model model, HttpServletRequest request, HttpServletResponse response) {
        log.error("Unhandled exception on {} {}", request.getMethod(), request.getRequestURI(), ex);
        response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("exceptionClass", ex.getClass().getName());
        model.addAttribute("debugEnabled", debugEnabled);
        if (debugEnabled) {
            StringWriter stringWriter = new StringWriter();
            ex.printStackTrace(new PrintWriter(stringWriter));
            model.addAttribute("stackTrace", stringWriter.toString());
        }
        return "error"; 
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public String handleNotFound(NoResourceFoundException ex, Model model, HttpServletRequest request, HttpServletResponse response) {
        log.warn("Not found on {} {}", request.getMethod(), request.getRequestURI(), ex);
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        model.addAttribute("errorMessage", "Page not found");
        model.addAttribute("exceptionClass", ex.getClass().getName());
        model.addAttribute("debugEnabled", debugEnabled);
        if (debugEnabled) {
            StringWriter stringWriter = new StringWriter();
            ex.printStackTrace(new PrintWriter(stringWriter));
            model.addAttribute("stackTrace", stringWriter.toString());
        }
        return "error";
    }
}
