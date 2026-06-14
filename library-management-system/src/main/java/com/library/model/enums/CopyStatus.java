package com.library.model.enums;

/** Lifecycle status of a single physical copy of a book. */
public enum CopyStatus {
    AVAILABLE,
    BORROWED,
    RESERVED,
    IN_TRANSIT // used while transferring between branches
}
