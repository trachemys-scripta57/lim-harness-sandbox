package com.pilot_bro.harness.automation

interface SingleNoteProcessor {
    fun processNote(noteContent: String): NoteTaggingResult
    fun findPotentialLinks(noteContent: String): List<LinkRecommendation>
}
