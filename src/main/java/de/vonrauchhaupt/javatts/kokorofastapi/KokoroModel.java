package de.vonrauchhaupt.javatts.kokorofastapi;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import de.vonrauchhaupt.javatts.model.NarratorModelRecord;

import java.util.List;
import java.util.Locale;

@JsonIgnoreProperties(ignoreUnknown = true)
public class KokoroModel {
    private String id;
    private String object;
    private Long created;
    private String ownedBy;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getObject() {
        return object;
    }

    public void setObject(String object) {
        this.object = object;
    }

    public Long getCreated() {
        return created;
    }

    public void setCreated(Long created) {
        this.created = created;
    }

    public String getOwnedBy() {
        return ownedBy;
    }

    public void setOwnedBy(String ownedBy) {
        this.ownedBy = ownedBy;
    }

    public NarratorModelRecord toModelRecord() {
        return new NarratorModelRecord(getId(), null, List.of(Locale.ENGLISH), 24000);
    }
}
