module tagger {
    requires java.base;
    requires java.desktop;
    requires java.prefs;
    requires java.scripting;
    exports tagger;
    opens tagger to java.desktop;
}
