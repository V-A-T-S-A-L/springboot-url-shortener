package com.example.edralabs.service.impl;

import java.time.Instant;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.example.edralabs.Model.UrlMetadata;
import com.example.edralabs.dto.UpdateUrlDto;
import com.example.edralabs.dto.UrlDto;
import com.example.edralabs.service.UrlService;

@Service
public class UrlServiceImpl implements UrlService {

    private final Map<String, UrlMetadata> store = new ConcurrentHashMap<>();

    private static final Long KEEPALIVE_TTL = (long) 120;

    @Override
    public String shortenUrl(UrlDto urlDto) {

        String alias;
        Long ttlSeconds;

        if (urlDto.getAlias() == null) {
            alias = UUID.randomUUID().toString().split("-")[0];
        } else {
            alias = urlDto.getAlias();
        }

        if(store.containsKey(alias)) {
            throw new RuntimeException("Alias already in store");
        }

        if (urlDto.getTtlSeconds() == null) {
            ttlSeconds = KEEPALIVE_TTL;
        } else {
            ttlSeconds = urlDto.getTtlSeconds();
        }

        List<Instant> accessTimes = new ArrayList();

        UrlMetadata urlMetadata = new UrlMetadata(
                urlDto.getUrl(),
                alias,
                (long) 0,
                ttlSeconds,
                accessTimes,
                Instant.now());

        store.put(alias, urlMetadata);

        return alias;
    }

    @Override
    public String redirect(String alias) {
        UrlMetadata urlMetadata = store.get(alias);

        urlMetadata.setVisits(urlMetadata.getVisits() + 1);
        
        List<Instant> list = urlMetadata.getAccessTimes();
        list.add(Instant.now());
        urlMetadata.setAccessTimes(list);

        String url = urlMetadata.getUrl();

        return url;
    }

    @Override
    public UrlDto getAnalytics(String alias) {
        UrlMetadata urlMetadata = store.get(alias);

        UrlDto urlDto = new UrlDto(
                urlMetadata.getUrl(),
                urlMetadata.getAlias(),
                urlMetadata.getVisits(),
                urlMetadata.getTtlSeconds(),
                urlMetadata.getAccessTimes(),
                urlMetadata.getCreatedAt());

        return urlDto;
    }

    @Override
    public void updateUrl(String alias, UpdateUrlDto updateUrlDto) {

        UrlMetadata urlMetadata = store.remove(alias);

        urlMetadata.setAlias(updateUrlDto.getCustomAlias());
        urlMetadata.setTtlSeconds(updateUrlDto.getTtlSeconds());
 
        store.put(updateUrlDto.getCustomAlias(), urlMetadata);
    }

    @Override
    public void deleteUrl(String alias) {
        store.remove(alias);
    }

    @Override
    @Scheduled(fixedRate = 2000)
    public void cleanUp() {
        for (String alias : store.keySet()) {

            UrlMetadata urlMetadata = store.get(alias);

            Long seconds = ChronoUnit.SECONDS.between(
                    urlMetadata.getCreatedAt().atZone(ZoneId.systemDefault()),
                    Instant.now().atZone(ZoneId.systemDefault()));

            if(seconds > urlMetadata.getTtlSeconds()) {
                store.remove(alias);
            }
        }
    }
}
