package com.studynotes.app.data.model

/**
 * How the library puts documents together. [DATE] groups by the day the document was last opened,
 * [TYPE] by whether it is a PDF or a note made in the app.
 */
enum class LibraryGroup { NONE, DATE, TYPE }

/** What the library sorts by. The direction is stored separately, so any of these can be reversed. */
enum class LibrarySort { NAME, DATE, SIZE, PAGES }
