package com.dobee.server.web;

import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.InitBinder;

@ControllerAdvice
public class InputSanitizationAdvice {

    @InitBinder
    public void initBinder(WebDataBinder binder) {
        // Trim incoming strings; convert empty strings to null for validation
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }
}


