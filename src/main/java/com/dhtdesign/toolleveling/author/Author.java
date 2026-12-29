package com.dhtdesign.toolleveling.author;

import java.util.UUID;

/**
 * An easter egg for the person who made this mod. It is only for show:
 * - Met the Maker, a hidden advancement for players who meet them (AdvancementEvents).
 * - A cape, see client/author/AuthorCape.
 * - A Training Dummy that looks like them talks back, see client/author/AuthorLines. Data packs can do that for other players.
 */
public final class Author {

    /** The Minecraft account. Unlike the name it never changes, and nobody else can take it. */
    public static final UUID ID = UUID.fromString("e6939943-dda0-4f25-905c-8c99361a351e");

    private Author() {
    }
}
