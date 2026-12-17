package com.wilson.inkwell.databasedump.batch.model;

import java.time.Instant;
import java.time.LocalDateTime;

/**
 * <p> Record that models a single line of a dump file from open library. Each item is
 * a tab separated value with 5 (five) columns with the following format (in order):
 * 
 * <li> type - type of record (/type/edition, /type/work etc.)
 * <li> key - unique key of the record (/books/OL1M etc.)
 * <li> revision - revision number of the record
 * <li> last_modified - last modified timestamp
 * <li> JSON - the complete record in JSON format
 * 
 * Source:
 * https://openlibrary.org/developers/dumps
 */
public record AuthorLine(
    String type,
    String key,
    String revision,
    LocalDateTime lastModified,
    AuthorJson json
) {
    
}
