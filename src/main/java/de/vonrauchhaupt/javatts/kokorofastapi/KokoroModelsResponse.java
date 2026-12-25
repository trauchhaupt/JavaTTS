package de.vonrauchhaupt.javatts.kokorofastapi;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;

import java.util.Collections;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class KokoroModelsResponse {
    private String object;
    private List<KokoroModel> data;

    public String getObject() {
        return object;
    }

    public void setObject(String object) {
        this.object = object;
    }

    @NotNull
    public List<KokoroModel> getData() {
        return data == null ? Collections.emptyList() : data;
    }

    public void setData(List<KokoroModel> data) {
        this.data = data;
    }
}
