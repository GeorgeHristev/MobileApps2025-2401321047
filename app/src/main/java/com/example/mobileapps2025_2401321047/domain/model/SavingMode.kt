package com.example.mobileapps2025_2401321047.domain.model

/**
 * How aggressively the user wants to save (see docs/design.md).
 * Pure Kotlin – used both by the domain calculations and stored by Room (as its name, e.g. "STRICT").
 */
enum class SavingMode {
    /** Строг: income − essential expenses. */
    STRICT,

    /** Нормален: strict − leisure budget. */
    NORMAL,

    /** Свободен: 20% of income. */
    LEISURE,
}
