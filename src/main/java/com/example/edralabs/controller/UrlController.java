package com.example.edralabs.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.view.RedirectView;

import com.example.edralabs.dto.UpdateUrlDto;
import com.example.edralabs.dto.UrlDto;
import com.example.edralabs.service.UrlService;


@RestController
@RequestMapping("/api")
public class UrlController {

    @Autowired
    UrlService urlService;

    @PostMapping("/shorten")
    public ResponseEntity<?> shortenUrl(@RequestBody UrlDto urlDto) {
        try {
            String alias = urlService.shortenUrl(urlDto);
            return new ResponseEntity(alias, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/analytics/{alias}")
    public ResponseEntity<?> getAnalytics(@PathVariable("alias") String alias) {
        try {
            UrlDto urlDto = urlService.getAnalytics(alias);
            return ResponseEntity.ok(urlDto);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/{alias}")
    public RedirectView redirect(@PathVariable("alias") String alias) {
        try {
            String url = urlService.redirect(alias);
            return new RedirectView(url);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping("/update/{alias}")
    public ResponseEntity<?> updateUrl(@PathVariable("alias") String alias, @RequestBody UpdateUrlDto updateUrlDto) {
        try {
            urlService.updateUrl(alias, updateUrlDto);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/delete/{alias}")
    public ResponseEntity<?> deleteUrl(@PathVariable("alias") String alias) {
        try {
            urlService.getAnalytics(alias);
            urlService.deleteUrl(alias);
            return new ResponseEntity<>("Successfully deleted", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Alias not found", HttpStatus.NOT_FOUND);
        }
    }
}
