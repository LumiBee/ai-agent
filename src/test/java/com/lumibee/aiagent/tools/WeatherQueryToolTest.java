package com.lumibee.aiagent.tools;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.http.HttpClient;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class WeatherQueryToolTest {

    @Value("${qweather.api.key}")
    private String qweatherApiKey;
    @Value("${qweather.api.weather-base-url}")
    private String qweatherApiBaseUrl;
    @Value("${qweather.api.geo-base-url}")
    private String geoApiBaseUrl;

    @Test
    void getDailyForecast() {
        String city = "扬州";
        String data = "3d";
        WeatherQueryTool weatherQueryTool = new WeatherQueryTool(qweatherApiKey, qweatherApiBaseUrl, geoApiBaseUrl, HttpClient.newHttpClient());
        String result = weatherQueryTool.getDailyForecast(city, data);
        System.out.println(result);
        assertNotNull(result);

    }
}