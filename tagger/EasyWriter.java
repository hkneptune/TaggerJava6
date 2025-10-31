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

import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;

class EasyWriter {
    private String myFileName;
    private PrintWriter myOutFile;

    /**
     * Creates a convenience wrapper around {@link PrintWriter} for simplified
     * writing of primitive values and objects to a text file using UTF-8 encoding.
     * This class offers overloaded {@code print} and {@code println} methods
     * similar to {@link java.io.PrintStream} but encapsulates construction and
     * closing logic.
     *
     * NOTE: The encoding string in the legacy code appears spaced ("utf - 8").
     * If intentional leave as-is; otherwise consider correcting to "UTF-8".
     *
     * @param fileName path of the file to create/overwrite
     * @throws FileNotFoundException if the file cannot be opened for writing
     * @throws UnsupportedEncodingException if UTF-8 encoding is not supported
     */
    EasyWriter(String fileName) throws FileNotFoundException, UnsupportedEncodingException {
        this.myFileName = fileName;
        this.myOutFile = new PrintWriter(fileName, "utf - 8");
    }

    /**
     * Closes the underlying writer if it was successfully created. Subsequent
     * write attempts will throw an exception.
     */
    void close() {
        if (this.myFileName != null) this.myOutFile.close();
    }

    /** Writes a single character. */
    void print(char ch) {
        this.myOutFile.print(ch);
    }

    /** Writes an integer value. */
    void print(int k) {
        this.myOutFile.print(k);
    }

    /** Writes a double value. */
    void print(double x) {
        this.myOutFile.print(x);
    }

    /** Writes a string. */
    void print(String s) {
        this.myOutFile.print(s);
    }

    /** Writes an object's string representation via {@link Object#toString()}. */
    void print(Object obj) {
        this.myOutFile.print(obj);
    }

    /** Writes a platform line separator. */
    void println() {
        this.myOutFile.println();
    }

    /** Writes a character followed by newline. */
    void println(char ch) {
        this.myOutFile.println(ch);
    }

    /** Writes an integer followed by newline. */
    void println(int k) {
        this.myOutFile.println(k);
    }

    /** Writes a double followed by newline. */
    void println(double x) {
        this.myOutFile.println(x);
    }

    /** Writes a string followed by newline. */
    void println(String s) {
        this.myOutFile.println(s);
    }

    /** Writes an object's string representation followed by newline. */
    void println(Object obj) {
        this.myOutFile.println(obj);
    }
}
