package de.vonrauchhaupt.javatts.kokorofastapi;

import de.vonrauchhaupt.javatts.AbstractFilePipelineNarrator;
import de.vonrauchhaupt.javatts.PropertyKeysEnum;
import de.vonrauchhaupt.javatts.model.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.time.Duration;
import java.util.*;

public class KokoroFastApiTextNarrator extends AbstractFilePipelineNarrator {
    private static final Logger LOGGER = LogManager.getLogger(KokoroFastApiTextNarrator.class);
    private ObjectMapper objectMapper;
    private HttpClient client;
    private String kokoroFastApiServer = "http://localhost:8880";

    @Override
    public boolean checkIfPresent() {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(kokoroFastApiServer + "/health"))
                .timeout(Duration.ofSeconds(1))
                .GET()
                .build();

        try {
            HttpResponse<Void> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.discarding()
            );
            int status = response.statusCode();
            return status >= 200 && status < 300;
        } catch (IOException e) {
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    @Override
    public void setup(Properties properties) {
        client = HttpClient.newHttpClient();
        objectMapper = new ObjectMapper();
        if (properties.containsKey(PropertyKeysEnum.KOKORO_FAST_API_URL)) {
            kokoroFastApiServer = properties.getProperty(PropertyKeysEnum.KOKORO_FAST_API_URL.name());
        }
    }

    @Override
    public Set<NarratorModelRecord> getModels() {
        assertOnline();
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(kokoroFastApiServer + "/v1/models"))
                    .timeout(Duration.ofSeconds(15))
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            int statusCode = response.statusCode();
            if (statusCode < 200 || statusCode >= 300) {
                throw new NarratorException(NarratorErrorTypeEnum.EXECUTION_FAILED,
                        "Unexpected HTTP status " + statusCode + " from " + kokoroFastApiServer + "/v1/audio/voices"
                                + ": " + response.body()
                );
            }
            return parseModelsJson(response.body());
        } catch (Exception e) {
            throw new NarratorException(NarratorErrorTypeEnum.EXECUTION_FAILED, "Failed to execute request " + kokoroFastApiServer + "/v1/audio/voices", e);
        }
    }

    @Override
    public String getDefaultModelName() {
        return "kokoro";
    }

    public Set<NarratorModelRecord> parseModelsJson(String jsonBody) {
        KokoroModelsResponse parsed = objectMapper.readValue(jsonBody, KokoroModelsResponse.class);
        List<KokoroModel> entries = parsed.getData();
        Set<NarratorModelRecord> result = new HashSet<>(entries.size());

        for (KokoroModel entry : entries) {
            result.add(new NarratorModelRecord(entry.getId(), null, List.of(Locale.ENGLISH), 24000));
        }

        return result;
    }

    @Override
    public Set<SpeakerVoiceRecord> getVoices() {
        assertOnline();
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(kokoroFastApiServer + "/v1/audio/voices"))
                    .timeout(Duration.ofSeconds(15))
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            int statusCode = response.statusCode();
            if (statusCode < 200 || statusCode >= 300) {
                throw new NarratorException(NarratorErrorTypeEnum.EXECUTION_FAILED,
                        "Unexpected HTTP status " + statusCode + " from " + kokoroFastApiServer + "/v1/audio/voices"
                                + ": " + response.body()
                );
            }
            return parseVoicesJson(response.body());
        } catch (Exception e) {
            throw new NarratorException(NarratorErrorTypeEnum.EXECUTION_FAILED, "Failed to execute request " + kokoroFastApiServer + "/v1/audio/voices", e);
        }
    }

    @Override
    public String getDefaultVoiceName() {
        return "bf_emma";
    }

    public Set<SpeakerVoiceRecord> parseVoicesJson(String jsonBody) {
        KokoroVoicesResponse parsed = objectMapper.readValue(jsonBody, KokoroVoicesResponse.class);
        List<KokoroVoice> entries = parsed.getVoices();
        Set<SpeakerVoiceRecord> result = new HashSet<>(entries.size());

        for (KokoroVoice entry : entries) {
            String[] parts = entry.getId().split("_");
            if (parts.length == 2) {
                SpeakerGender gender = null;
                final Locale locale;
                String languagePrefix = parts[0].substring(0, 1);
                switch (languagePrefix) {
                    case "a", "b" -> // american English or British english
                            locale = Locale.ENGLISH;
                    case "e" -> // Spanish
                            locale = Locale.forLanguageTag("es");
                    case "f" -> locale = Locale.FRENCH;
                    case "h" -> locale = Locale.forLanguageTag("hi");
                    case "i" -> locale = Locale.ITALIAN;
                    case "j" -> locale = Locale.JAPANESE;
                    case "p" -> locale = Locale.forLanguageTag("pt");
                    case "z" -> locale = Locale.CHINESE;
                    default -> {
                        locale = Locale.ENGLISH;
                        LOGGER.warn("Unknown language prefix: {} in kokoro voice id: {} - assuming english", languagePrefix, entry.getId());
                    }
                }

                String genderPrefix = parts[0].substring(1, 2);
                if (genderPrefix.equals("f"))
                    gender = SpeakerGender.FEMALE;
                else if (genderPrefix.equals("m"))
                    gender = SpeakerGender.MALE;
                else
                    LOGGER.warn("Unknown gender prefix: {} in kokoro voice id: {}", genderPrefix, entry.getId());


                result.add(new SpeakerVoiceRecord(parts[1], locale, entry.getId(), gender, null));
            }
        }

        return result;
    }

    @Override
    public Object prepareNarration(String text) {
        assertOnline();
        if (text == null || text.isBlank())
            return null;
        Path outputFile = newOutputWavPath(Path.of("."));
        KokoroSpeechRequest requestInput = new KokoroSpeechRequest(getModel(), getVoice(), text);
        String jsonBody = objectMapper.writeValueAsString(requestInput);
        String tmpUrlString = kokoroFastApiServer + "/v1/audio/speech";
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(tmpUrlString))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<Path> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofFile(outputFile)
            );
            if (response.statusCode() != 200) {
                throw new NarratorException(NarratorErrorTypeEnum.EXECUTION_FAILED, "Request to '" + tmpUrlString + "' returned code " + response.statusCode());
            }
        } catch (Exception e) {
            throw new NarratorException(NarratorErrorTypeEnum.EXECUTION_FAILED, "Failed to execute request '" + tmpUrlString + "'", e);
        }

        return outputFile;
    }

    @Override
    protected Logger logger() {
        return LOGGER;
    }
}
