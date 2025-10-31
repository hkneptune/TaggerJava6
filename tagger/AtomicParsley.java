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

import java.io.IOException;
import java.util.HashMap;
import java.util.List;

/**
 * Legacy integration helper for invoking the external AtomicParsley tool.
 * <p>
 * AtomicParsley is a command line utility used to inspect and manipulate
 * MPEG-4 (MP4/M4A/M4V) file metadata atoms. This class provides a minimal
 * wrapper around process invocation and exposes static maps describing
 * the atoms supported by the application and their internal logical names.
 * </p>
 * <p>
 * Two mappings are maintained:
 * <ul>
 *   <li>{@code ATOMS}: Raw atom codes mapped to internal field identifiers or {@code null} if ignored.</li>
 *   <li>{@code I18N}: Atom codes (or qualified sub-fields) mapped to i18n message keys used for UI labels.</li>
 * </ul>
 * These structures are used by higher level components to translate between
 * user interface elements, localized labels and command line arguments when
 * constructing AtomicParsley calls.
 * </p>
 * <p>
 * For the modern asynchronous implementation see {@link AtomicParsleyModern}.
 * </p>
 *
 * @see AtomicParsleyModern
 * @see BidiLinkedHashMap
 */
class AtomicParsley {
    /** Mapping of raw MPEG-4 atom identifiers to internal logical field names. */
    static final HashMap<String, String> ATOMS = new HashMap<String, String>(52);
    /** Bi-directional mapping of atom identifiers (and sub-fields) to i18n resource keys. */
    static final BidiLinkedHashMap<String, String> I18N = new BidiLinkedHashMap<String, String>(35);

    static {
        ATOMS.put("©ART", "artist");
        ATOMS.put("©alb", "album");
        ATOMS.put("©cmt", "comment");
        ATOMS.put("©day", "year");
        ATOMS.put("©gen", "genre");
        ATOMS.put("©grp", "grouping");
        ATOMS.put("©lyr", "lyrics");
        ATOMS.put("©nam", "title");
        ATOMS.put("©too", "encodingTool");
        ATOMS.put("©wrt", "composer");
        ATOMS.put("aART", "albumArtist");
        ATOMS.put("akID", null);
        ATOMS.put("apID", null);
        ATOMS.put("atID", null);
        ATOMS.put("catg", "category");
        ATOMS.put("cmID", null);
        ATOMS.put("cnID", null);
        ATOMS.put("cpil", "compilation");
        ATOMS.put("cprt", "copyright");
        ATOMS.put("desc", "description");
        ATOMS.put("disk", "disk");
        ATOMS.put("egid", "podcastGUID");
        ATOMS.put("geID", null);
        ATOMS.put("iTunEXTC", null);
        ATOMS.put("iTunMOVI", null);
        ATOMS.put("iTunNORM", null);
        ATOMS.put("iTunSMPB", null);
        ATOMS.put("iTunes_CDDB_1", null);
        ATOMS.put("iTunes_CDDB_IDs", null);
        ATOMS.put("iTunes_CDDB_TrackNumber", null);
        ATOMS.put("keyw", "keyword");
        ATOMS.put("pcst", "podcastFlag");
        ATOMS.put("plID", null);
        ATOMS.put("pgap", "gapless");
        ATOMS.put("purd", "purchaseDate");
        ATOMS.put("purl", "podcastURL");
        ATOMS.put("rtng", "advisory");
        ATOMS.put("sfID", null);
        ATOMS.put("soaa", null);
        ATOMS.put("soal", null);
        ATOMS.put("soar", null);
        ATOMS.put("soco", null);
        ATOMS.put("sonm", null);
        ATOMS.put("sosn", null);
        ATOMS.put("stik", "stik");
        ATOMS.put("tmpo", "bpm");
        ATOMS.put("tool", null);
        ATOMS.put("trkn", "tracknum");
        ATOMS.put("tven", "TVEpisode");
        ATOMS.put("tves", "TVEpisodeNum");
        ATOMS.put("tvnn", "TVNetwork");
        ATOMS.put("tvsh", "TVShowName");
        ATOMS.put("tvsn", "TVSeasonNum");
    }

    static {
        I18N.put("©ART", "artist");
        I18N.put("©alb", "album");
        I18N.put("©cmt", "comment");
        I18N.put("©day", "year");
        I18N.put("©gen", "genre");
        I18N.put("©grp", "grouping");
        I18N.put("©lyr", "lyrics");
        I18N.put("©nam", "title");
        I18N.put("©too", "encoding_tool");
        I18N.put("©wrt", "composer");
        I18N.put("aART", "album_artist");
        I18N.put("catg", "category");
        I18N.put("cpil", "compilation");
        I18N.put("cprt", "copyright");
        I18N.put("desc", "description");
        I18N.put("disk.number", "disk.number");
        I18N.put("disk.total", "disk.total");
        I18N.put("egid", "podcast_guid");
        I18N.put("iTunEXTC", "content_rating");
        I18N.put("iTunMOVI", "cast");
        I18N.put("iTunNORM", "iTunNORM");
        I18N.put("iTunSMPB", "iTunSMPB");
        I18N.put("iTunes_CDDB_1", "iTunes_CDDB_1");
        I18N.put("iTunes_CDDB_IDs", "iTunes_CDDB_IDs");
        I18N.put("iTunes_CDDB_TrackNumber", "iTunes_CDDB_TrackNumber");
        I18N.put("keyw", "keyword");
        I18N.put("pcst", "podcast");
        I18N.put("pgap", "gapless");
        I18N.put("purd", "purchase_date");
        I18N.put("purl", "podcast_url");
        I18N.put("rtng", "advisory");
        I18N.put("soaa", "sort_album_artist");
        I18N.put("soal", "sort_album");
        I18N.put("soar", "sort_artist");
        I18N.put("soco", "sort_composer");
        I18N.put("sonm", "sort_name");
        I18N.put("sosn", "sort_show");
        I18N.put("stik", "kind");
        I18N.put("tmpo", "bpm");
        I18N.put("tool", "tool");
        I18N.put("trkn.number", "track.number");
        I18N.put("trkn.total", "track.total");
        I18N.put("tven", "episode_id");
        I18N.put("tves", "episode");
        I18N.put("tvnn", "network");
        I18N.put("tvsh", "show");
        I18N.put("tvsn", "season");
    }

    /**
     * Determines the platform-specific AtomicParsley executable name.
     * <p>
     * On Windows an additional {@code - utf8} suffix is appended to ensure
     * correct character encoding handling during metadata processing.
     * </p>
     *
     * @return the executable name to invoke for the current operating system
     */
    static String getExecutable() {
        if (System.getProperty("os.name").contains("Windows")) {
            return "AtomicParsley - utf8";
        }
        return "AtomicParsley";
    }

    /**
     * Executes an AtomicParsley process with the supplied argument array.
     * <p>
     * This is a thin wrapper over {@link ProcessBuilder} to standardize
     * process creation. The caller is responsible for consuming the
     * process streams and handling exit status.
     * </p>
     *
     * @param args the command line arguments including the executable name
     * @return the started {@link Process} instance
     * @throws IOException if process creation fails
     */
    static Process execute(String... args) throws IOException {
        return (new ProcessBuilder(args)).start();
    }

    /**
     * Executes an AtomicParsley process with the supplied argument list.
     * <p>
     * Convenience overload accepting a {@link List} allowing callers that
     * accumulate arguments in a collection to launch the process directly
     * without manual conversion.
     * </p>
     *
     * @param args ordered command line arguments including the executable name
     * @return the started {@link Process} instance
     * @throws IOException if process creation fails
     */
    static Process execute(List<String> args) throws IOException {
        return (new ProcessBuilder(args)).start();
    }
}
