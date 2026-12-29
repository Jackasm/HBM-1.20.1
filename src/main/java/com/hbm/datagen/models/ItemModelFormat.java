package com.hbm.datagen.models;

/**
 * Формат сериализации item-модели.
 *
 * <p>{@link #DEFAULT} — обычный generated-формат (Gson, LF, {@code minecraft:}-родители).
 * {@link #LEGACY_EXACT} — побайтовый формат ручных JSON из #301 (CRLF, короткие
 * родители, без завершающего перевода строки). Второго набора типов/методов нет:
 * формат передаётся в тот же {@link ItemModelType} и те же методы генератора.</p>
 */
public enum ItemModelFormat {
    DEFAULT,
    LEGACY_EXACT
}
