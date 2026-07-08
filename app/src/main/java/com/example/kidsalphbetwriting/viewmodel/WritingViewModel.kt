package com.ruqiazaitoon.kidsalphbetwriting.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ruqiazaitoon.kidsalphbetwriting.data.AppDatabase
import com.ruqiazaitoon.kidsalphbetwriting.data.PracticeRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class WritingViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).practiceDao()
    val history: Flow<List<PracticeRecord>> = dao.getAllRecords()

    fun savePractice(letter: String) {
        viewModelScope.launch {
            dao.insertRecord(PracticeRecord(letter = letter))
        }
    }
}
