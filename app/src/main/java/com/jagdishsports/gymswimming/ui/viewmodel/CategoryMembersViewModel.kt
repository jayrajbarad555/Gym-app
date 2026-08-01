package com.jagdishsports.gymswimming.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jagdishsports.gymswimming.data.MemberEntity
import com.jagdishsports.gymswimming.data.MemberRepository
import com.jagdishsports.gymswimming.data.endDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

abstract class CategoryMembersViewModel(
    application: Application,
    category: String
) : AndroidViewModel(application) {
    private val repository = MemberRepository.getInstance(application)

    val members: StateFlow<List<MemberEntity>> = repository
        .observeMembersByCategory(category)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun delete(member: MemberEntity) {
        viewModelScope.launch {
            repository.deleteMember(member)
        }
    }

    fun renewMember(member: MemberEntity, additionalMonths: Long) {
        viewModelScope.launch {
            val today = java.time.LocalDate.now()
            val currentEnd = member.endDate()
            val baseDate = if (currentEnd.isBefore(today)) today else currentEnd
            val newEnd = baseDate.plusMonths(additionalMonths)
            val updatedMember = member.copy(
                startDateEpochDay = if (currentEnd.isBefore(today)) today.toEpochDay() else member.startDateEpochDay,
                endDateEpochDay = newEnd.toEpochDay(),
                archived = false
            )
            repository.saveMember(updatedMember)
        }
    }
}
