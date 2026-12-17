package com.wilson.inkwell.databasedump.batch.model;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Json mapped POJO from:
 * https://openlibrary.org/type/author
 */
@NoArgsConstructor
@Setter
@Getter
public class AuthorJson {

    private String name;
    private Boolean easternOrder;
    private Set<String> alternateNames = new HashSet<>();
    private String bio;
    private String birthDate;
    private String deathDate;
    private Integer photo;

    private String line;
    private Integer lineNumber;
}
