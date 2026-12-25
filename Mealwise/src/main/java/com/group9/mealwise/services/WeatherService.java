package com.group9.mealwise.services;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.group9.mealwise.models.MealSuggestion;
import com.group9.mealwise.models.User;
import com.group9.mealwise.models.WeatherRecord;
import com.group9.mealwise.repositories.MealSuggestionRepository;
import com.group9.mealwise.repositories.WeatherRecordRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

/**
 * Fetches live weather from Open-Meteo and saves it in weather_records.
 * The hot/cold rule is applied on the screens. Sample meal names are not created.
 *
 * Group 9 rule:
 * - hot weather  -> light meals
 * - cold weather -> warm meals
 */
public class WeatherService {

    // Accra is treated as hot at 26°C and above.
    private static final double HOT_TEMPERATURE = 26.0;

    private final WeatherRecordRepository weatherRecordRepository = new WeatherRecordRepository();
    private final MealSuggestionRepository mealSuggestionRepository = new MealSuggestionRepository();
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .build();

    public Optional<WeatherRecord> findLatest(User user) throws SQLException {
        return weatherRecordRepository.findLatestForUser(user.getUserId());
    }

    public List<MealSuggestion> findSuggestions(WeatherRecord weather) throws SQLException {
        if (weather == null) {
            return List.of();
        }
        // Only ideas saved for this weather reading. Older rows are not reused as dummy cards.
        return mealSuggestionRepository.findForWeather(weather.getWeatherId());
    }

    /**
     * Calls the API and saves a new weather_records row.
     * Meal names are not invented here. The screens use the hot/cold rule instead.
     */
    public WeatherRecord refreshWeather(User user) throws IOException, InterruptedException, SQLException {
        String city = cleanCity(user.getCity());
        Coordinates coordinates = geocode(city);
        WeatherRecord weather = fetchCurrentWeather(user.getUserId(), city, coordinates);
        weatherRecordRepository.save(weather);
        return weather;
    }

    public boolean isHot(WeatherRecord weather) {
        return weather != null
                && weather.getTemperature() != null
                && weather.getTemperature().doubleValue() >= HOT_TEMPERATURE;
    }

    public String suggestionHeading(WeatherRecord weather) {
        if (weather == null || weather.getTemperature() == null) {
            return "No weather suggestion yet.";
        }
        if (isHot(weather)) {
            return "Warm day.\nKeep meals light.";
        }
        return "Cool day.\nChoose a warm meal.";
    }

    public String suggestionDescription(WeatherRecord weather) {
        if (weather == null) {
            return "Meal ideas will appear here after live weather is fetched for your city.";
        }
        String city = weather.getCity() == null ? "your city" : weather.getCity();
        if (isHot(weather)) {
            return "It's " + weather.summary() + " in " + city
                    + ". Try a fresh, simple meal and keep water close between lectures.";
        }
        return "It's " + weather.summary() + " in " + city
                + ". A warm dish such as porridge, soup, or stew is a practical choice.";
    }

    private Coordinates geocode(String city) throws IOException, InterruptedException {
        String url = "https://geocoding-api.open-meteo.com/v1/search?name="
                + URLEncoder.encode(city, StandardCharsets.UTF_8)
                + "&count=1&language=en&format=json&countryCode=GH";

        JsonObject root = getJson(url);
        JsonArray results = root.has("results") ? root.getAsJsonArray("results") : null;
        if (results == null || results.isEmpty()) {
            // Accra fallback keeps the app usable if the city name is not found.
            return new Coordinates(5.55602, -0.1969);
        }

        JsonObject first = results.get(0).getAsJsonObject();
        return new Coordinates(
                first.get("latitude").getAsDouble(),
                first.get("longitude").getAsDouble()
        );
    }

    private WeatherRecord fetchCurrentWeather(int userId, String city, Coordinates coordinates)
            throws IOException, InterruptedException {

        String url = "https://api.open-meteo.com/v1/forecast?latitude=" + coordinates.latitude
                + "&longitude=" + coordinates.longitude
                + "&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m"
                + "&timezone=auto";

        JsonObject current = getJson(url).getAsJsonObject("current");

        WeatherRecord weather = new WeatherRecord();
        weather.setUserId(userId);
        weather.setCity(city);
        weather.setTemperature(decimal(current.get("temperature_2m").getAsDouble()));
        weather.setApparentTemperature(decimal(current.get("apparent_temperature").getAsDouble()));
        weather.setHumidity(current.get("relative_humidity_2m").getAsInt());
        weather.setWindSpeed(decimal(current.get("wind_speed_10m").getAsDouble()));
        weather.setWeatherCondition(conditionFromCode(current.get("weather_code").getAsInt()));
        return weather;
    }

    private JsonObject getJson(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("Weather API returned status " + response.statusCode());
        }
        return JsonParser.parseString(response.body()).getAsJsonObject();
    }

    private String conditionFromCode(int code) {
        if (code == 0) {
            return "Clear sky";
        }
        if (code <= 3) {
            return "Partly cloudy";
        }
        if (code <= 48) {
            return "Foggy";
        }
        if (code <= 67) {
            return "Rainy";
        }
        if (code <= 77) {
            return "Snowy";
        }
        if (code <= 82) {
            return "Rain showers";
        }
        if (code <= 99) {
            return "Thunderstorm";
        }
        return "Cloudy";
    }

    private BigDecimal decimal(double value) {
        return BigDecimal.valueOf(value).setScale(1, RoundingMode.HALF_UP);
    }

    private String cleanCity(String city) {
        if (city == null || city.isBlank()) {
            return "Accra";
        }
        return city.replace(", Ghana", "").trim();
    }

    private record Coordinates(double latitude, double longitude) {
    }
}
