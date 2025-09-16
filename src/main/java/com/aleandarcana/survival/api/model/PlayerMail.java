package com.aleandarcana.survival.api.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Mailbox embedded in the player profile. */
public final class PlayerMail {
    private final List<MailItem> mail = new ArrayList<>();

    public List<MailItem> getAll() { return mail; }

    public MailItem getById(UUID id) {
        for (var m : mail) if (m.getId().equals(id)) return m;
        return null;
    }
}
