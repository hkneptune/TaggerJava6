/*
 * TaggerJava6 - Audio File Metadata Editor
 * 
 * Copyright 2025 TaggerJava6 Project
 * 
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * 
 *     http://www.apache.org/licenses/LICENSE-2.0
 * 
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * 
 * @author Claude, Gemini and GPT
 * @version 6.0
 * @since JDK 17
 */
package tagger;

import java.util.LinkedHashMap;

/**
 * A simple bi-directional map implementation preserving insertion order.
 * <p>
 * This data structure allows lookups from key to value (standard {@link LinkedHashMap})
 * and also reverse lookups from value back to key. It is intended for use with
 * relatively small collections where constant-time insertion and retrieval in
 * both directions is helpful (e.g. mapping atom codes to i18n keys and vice versa).
 * </p>
 * <p>
 * Note: Value uniqueness is required for reverse lookup correctness. If multiple
 * keys map to the same value, the last inserted key will be returned by
 * {@link #getKeyForValue(Object)}.
 * </p>
 *
 * @param <K> key type
 * @param <V> value type
 */
class BidiLinkedHashMap<K, V> extends LinkedHashMap<K, V> {
    private final LinkedHashMap<V, K> myMirror;

    /**
     * Creates a new bi-directional map with an initial capacity hint.
     *
     * @param size initial capacity (hint for internal hash structures)
     */
    BidiLinkedHashMap(int size) {
        super(size);
        this.myMirror = new LinkedHashMap<V, K>(size);
    }

    /**
     * Retrieves the key associated with the given value.
     *
     * @param value value whose key should be returned
     * @return key previously mapped to the value or {@code null} if none
     */
    K getKeyForValue(V value) {
        return this.myMirror.get(value);
    }

    /**
     * Associates the specified value with the specified key, updating the
     * reverse mapping simultaneously.
     *
     * @param key key with which the specified value is to be associated
     * @param value value to be associated with the specified key
     * @return the value that was inserted (for convenience)
     */
    public V put(K key, V value) {
        super.put(key, value);
        this.myMirror.put(value, key);
        return value;
    }
}
