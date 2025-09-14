package com.example.edralabs.dto;

import java.time.Instant;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UrlDto {
    private String url;
    private String alias;
    private Long visits;
    private Long ttlSeconds;
    private List<Instant> accessTimes;
    private Instant createdAt;
}
