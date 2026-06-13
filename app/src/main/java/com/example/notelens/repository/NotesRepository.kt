package com.example.notelens.repository

import android.graphics.Bitmap
import com.example.notelens.data.local.dao.NoteDao
import com.example.notelens.data.local.entity.NoteEntity
import com.smartnotes.ocr.data.local.dao.NoteDao
import com.smartnotes.ocr.data.local.entity.NoteEntity
import com.smartnotes.ocr.data.ml.OcrManager
import com.smartnotes.ocr.data.ml.OcrResult
import kotlinx.coroutines.flow.Flow

class NotesRepository(
    private val noteDao: NoteDao,
    private val ocrManager: OcrManager
) {

    fun getAllNotes(): Flow<List<NoteEntity>> = noteDao.getAllNotes()

    fun searchNotes(query: String): Flow<List<NoteEntity>> = noteDao.searchNotes(query)

    suspend fun getNoteById(id: Long): NoteEntity? = noteDao.getNoteById(id)

    suspend fun saveNote(title: String, content: String, imagePath: String? = null): Long {
        val wordCount = content.split("\\s+".toRegex()).filter { it.isNotBlank() }.size
        val note = NoteEntity(
            title = title,
            content = content,
            imagePath = imagePath,
            wordCount = wordCount
        )
        return noteDao.insertNote(note)
    }

    suspend fun updateNote(note: NoteEntity) {
        val wordCount = note.content.split("\\s+".toRegex()).filter { it.isNotBlank() }.size
        noteDao.updateNote(
            note.copy(
                updatedAt = System.currentTimeMillis(),
                wordCount = wordCount
            )
        )
    }

    suspend fun deleteNote(note: NoteEntity) = noteDao.deleteNote(note)

    suspend fun deleteNoteById(id: Long) = noteDao.deleteNoteById(id)

    suspend fun extractTextFromBitmap(bitmap: Bitmap): OcrResult {
        return ocrManager.extractText(bitmap)
    }

    suspend fun getNoteCount(): Int = noteDao.getNoteCount()
}