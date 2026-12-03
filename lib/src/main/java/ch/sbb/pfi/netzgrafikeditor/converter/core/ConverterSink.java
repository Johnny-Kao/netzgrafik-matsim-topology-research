package ch.sbb.pfi.netzgrafikeditor.converter.core;

import java.io.IOException;

/**
 * Use a fresh sink for each conversion unless its implementation explicitly supports reuse.
 */
public interface ConverterSink<T> {

    void save(T result) throws IOException;

}
