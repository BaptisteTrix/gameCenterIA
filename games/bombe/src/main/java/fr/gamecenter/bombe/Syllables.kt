package fr.gamecenter.bombe

/** Syllabes à placer dans un mot. Faciles : on trouve des dizaines de mots ; difficiles : il faut chercher. */
object Syllables {
    val EASY = listOf(
        "AN", "ON", "OU", "IN", "EN", "RE", "TE", "LA", "MA", "PA", "CA", "TO", "RI", "LI", "NE",
        "CH", "OI", "AI", "ER", "AR", "OR", "UR", "IR", "AL", "EL", "IL", "OL", "MO", "BO", "PO",
        "TA", "TI", "SA", "SE", "SI", "SO", "DE", "DI", "DO", "VA", "VI", "BA", "BI", "FA", "FI",
        "GA", "GO", "NA", "NI", "NO", "PI", "PE", "ME", "MI", "LE", "LO", "RA", "RO", "CO", "CI",
        "TR", "PR", "BR", "CR", "GR", "PL", "BL", "CL", "FL", "ST",
    )
    val HARD = listOf(
        "TRA", "TRO", "PRI", "BRI", "CRA", "GRE", "PLA", "BLE", "CLO", "FLE", "STA", "SPO",
        "OIR", "ENT", "ION", "EUR", "EAU", "AIN", "OIN", "ILL", "GNE", "QUE", "QUI", "PHO",
        "ULE", "ATE", "IQU", "OUS", "ANT", "INE", "ETTE", "OUR", "ARD", "ACE", "ISE", "OSE",
        "UPE", "IFF", "AGE", "EIL", "OUV", "CHA", "CHE", "CHO", "VER", "VEN", "MEN", "MON",
        "SCU", "STR", "SPR", "ERB", "ORT", "ULT", "IST", "EST", "OCT", "UME", "IVE", "AVE",
    )
}
