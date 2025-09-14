package com.example.edralabs.service;

import com.example.edralabs.dto.UpdateUrlDto;
import com.example.edralabs.dto.UrlDto;

public interface UrlService {
    String shortenUrl(UrlDto urlDto);
    String redirect(String alias);
    UrlDto getAnalytics(String alias);
    void updateUrl(String alias, UpdateUrlDto updateUrlDto);
    void deleteUrl(String alias);
    void cleanUp();
}
