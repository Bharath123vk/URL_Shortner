package com.linkvault.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.linkvault.dto.CreateUrlRequest;

import jakarta.validation.Valid;

import org.hibernate.dialect.unique.CreateTableUniqueDelegate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController 
@RequestMapping ("/api/v1/urls")
public class UrlController {
    
    @PostMapping
    public String createShortUrl(@Valid  @RequestBody CreateUrlRequest request) {
        
        
        
        return entity;
    }
    

}
