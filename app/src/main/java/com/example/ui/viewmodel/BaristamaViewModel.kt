package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.BaristamaRepository
import com.example.data.model.Achievement
import com.example.data.model.AgendaEvent
import com.example.data.model.Announcement
import com.example.data.model.AppRole
import com.example.data.model.AttendanceRecord
import com.example.data.model.AttendanceSession
import com.example.data.model.AttendanceStatus
import com.example.data.model.GalleryPhoto
import com.example.data.model.InventoryItem
import com.example.data.model.InventoryTransaction
import com.example.data.model.LearningMaterial
import com.example.data.model.MemberAssessment
import com.example.data.model.QuizAttempt
import com.example.data.model.QuizQuestion
import com.example.data.model.ScoutMember
import com.example.data.model.StaffAccount
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class MemberAttendanceStat(
    val member: ScoutMember,
    val hadir: Int,
    val izin: Int,
    val sakit: Int,
    val alpa: Int,
    val totalMeetings: Int,
    val percentage: Double
) {
    val categoryLabel: String
        get() = when {
            percentage >= 90.0 -> "Sangat Baik"
            percentage >= 80.0 -> "Baik"
            percentage >= 70.0 -> "Cukup"
            else -> "Perlu Perhatian"
        }
}

class BaristamaViewModel(
    private val repository: BaristamaRepository,
    val currentUserId: String,
    val userEmail: String,
    val userDisplayName: String
) : ViewModel() {

    private val _activeRole = MutableStateFlow(AppRole.ADMIN)
    val activeRole: StateFlow<AppRole> = _activeRole.asStateFlow()

    private val _activePortalName = MutableStateFlow(userDisplayName.ifBlank { "Administrator Baristama" })
    val activePortalName: StateFlow<String> = _activePortalName.asStateFlow()

    private val _linkedMemberId = MutableStateFlow("mem_01")
    val linkedMemberId: StateFlow<String> = _linkedMemberId.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private fun <T> Flow<List<T>>.toSafeStateFlow(tag: String): StateFlow<UiState<List<T>>> =
        this.map<List<T>, UiState<List<T>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w("BaristamaVM", "Error observing $tag", rootError)
                emit(UiState.Error(rootError.message ?: "Gagal memuat $tag"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val staffAccountsState = repository.observeStaffAccounts(currentUserId).toSafeStateFlow("akun")
    val membersState = repository.observeMembers(currentUserId).toSafeStateFlow("anggota")
    val sessionsState = repository.observeAttendanceSessions(currentUserId).toSafeStateFlow("sesi absensi")
    val recordsState = repository.observeAttendanceRecords(currentUserId).toSafeStateFlow("catatan absensi")
    val materialsState = repository.observeLearningMaterials(currentUserId).toSafeStateFlow("bahan ajar")
    val quizQuestionsState = repository.observeQuizQuestions(currentUserId).toSafeStateFlow("soal kuis")
    val quizAttemptsState = repository.observeQuizAttempts(currentUserId).toSafeStateFlow("riwayat kuis")
    val agendaState = repository.observeAgendaEvents(currentUserId).toSafeStateFlow("agenda")
    val assessmentsState = repository.observeAssessments(currentUserId).toSafeStateFlow("penilaian")
    val achievementsState = repository.observeAchievements(currentUserId).toSafeStateFlow("prestasi")
    val inventoryState = repository.observeInventoryItems(currentUserId).toSafeStateFlow("inventaris")
    val transactionsState = repository.observeInventoryTransactions(currentUserId).toSafeStateFlow("transaksi inventaris")
    val galleryState = repository.observeGalleryPhotos(currentUserId).toSafeStateFlow("galeri")
    val announcementsState = repository.observeAnnouncements(currentUserId).toSafeStateFlow("pengumuman")

    init {
        viewModelScope.launch {
            _isBusy.value = true
            repository.ensureWorkspaceSeeded(currentUserId, userDisplayName, userEmail)
                .onFailure { err ->
                    _feedbackMessage.value = "Gagal menyiapkan data awal: ${err.localizedMessage}"
                }
            _isBusy.value = false
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun showMessage(msg: String) {
        _feedbackMessage.value = msg
    }

    fun switchRole(role: AppRole, portalName: String? = null, memberId: String? = null) {
        _activeRole.value = role
        _activePortalName.value = portalName ?: when (role) {
            AppRole.ADMIN -> "Admin Gudep 22.119-22.120"
            AppRole.PEMBINA -> "Kak Hendra Wijaya, S.Pd."
            AppRole.ANGGOTA -> "Raka Pratama (Pinru)"
        }
        if (!memberId.isNullOrBlank()) {
            _linkedMemberId.value = memberId
        }
        _feedbackMessage.value = "Masuk sebagai ${role.label}: ${_activePortalName.value}"
    }

    fun loginWithStaffAccount(account: StaffAccount, enteredPin: String): Boolean {
        if (!account.active) {
            _feedbackMessage.value = "Akun ini sedang dinonaktifkan."
            return false
        }
        if (account.pinCode != enteredPin.trim()) {
            _feedbackMessage.value = "PIN salah. Coba lagi."
            return false
        }
        switchRole(
            role = account.appRole,
            portalName = account.fullName,
            memberId = account.linkedMemberId.ifBlank { "mem_01" }
        )
        return true
    }

    val canManageMembers: Boolean get() = _activeRole.value == AppRole.ADMIN || _activeRole.value == AppRole.PEMBINA
    val canManageAdmin: Boolean get() = _activeRole.value == AppRole.ADMIN

    private fun runMutation(successMessage: String, block: suspend () -> Result<Any>) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = block()
            result.onSuccess {
                _feedbackMessage.value = successMessage
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Operasi gagal diproses."
            }
            _isBusy.value = false
        }
    }

    fun saveStaffAccount(account: StaffAccount) =
        runMutation("Akun berhasil disimpan") { repository.saveStaffAccount(account) }

    fun deleteStaffAccount(id: String) =
        runMutation("Akun dihapus") { repository.deleteStaffAccount(id) }

    fun saveMember(member: ScoutMember) =
        runMutation("Data anggota disimpan") { repository.saveMember(member) }

    fun deleteMember(id: String) =
        runMutation("Anggota dihapus") { repository.deleteMember(id) }

    fun importMembersFromCsvRows(rows: List<List<String>>) {
        viewModelScope.launch {
            _isBusy.value = true
            var count = 0
            rows.forEach { cols ->
                if (cols.size >= 2) {
                    val nia = cols.getOrNull(0)?.trim().orEmpty()
                    val name = cols.getOrNull(1)?.trim().orEmpty()
                    if (nia.length >= 2 && name.length >= 2) {
                        val gender = cols.getOrNull(2)?.trim().let { if (it == "Putri") "Putri" else "Putra" }
                        val className = cols.getOrNull(3)?.trim()?.ifBlank { "Kelas 5" } ?: "Kelas 5"
                        val regu = cols.getOrNull(4)?.trim().let {
                            if (it == "Bougenville") "Bougenville" else if (gender == "Putri") "Bougenville" else "Meong Congkok"
                        }
                        val roleInRegu = cols.getOrNull(5)?.trim()?.ifBlank { "Anggota" } ?: "Anggota"
                        val res = repository.saveMember(
                            ScoutMember(
                                nia = nia,
                                fullName = name,
                                gender = gender,
                                className = className,
                                regu = regu,
                                roleInRegu = roleInRegu,
                                status = "Aktif",
                                joinDate = "2026-12-01",
                                qrCode = "BARISTAMA:$nia"
                            )
                        )
                        if (res.isSuccess) count++
                    }
                }
            }
            _feedbackMessage.value = "$count anggota berhasil diimpor dari Excel/CSV"
            _isBusy.value = false
        }
    }

    fun saveAttendanceSession(session: AttendanceSession, records: List<AttendanceRecord>) =
        runMutation("Absensi latihan disimpan") { repository.saveAttendanceSessionAndRecords(session, records) }

    fun deleteAttendanceSession(sessionId: String) =
        runMutation("Riwayat absensi dihapus") { repository.deleteAttendanceSession(sessionId) }

    fun saveLearningMaterial(material: LearningMaterial) =
        runMutation("Bahan ajar disimpan") { repository.saveLearningMaterial(material) }

    fun toggleMaterialCompleted(material: LearningMaterial) =
        runMutation(if (material.completed) "Materi dibuka kembali" else "Materi ditandai selesai!") {
            repository.toggleMaterialCompleted(material)
        }

    fun deleteLearningMaterial(id: String) =
        runMutation("Bahan ajar dihapus") { repository.deleteLearningMaterial(id) }

    fun saveQuizQuestion(question: QuizQuestion) =
        runMutation("Soal kuis ditambahkan") { repository.saveQuizQuestion(question) }

    fun saveQuizAttempt(attempt: QuizAttempt) =
        runMutation("Skor kuis tersimpan ke papan peringkat!") { repository.saveQuizAttempt(attempt) }

    fun saveAgendaEvent(event: AgendaEvent) =
        runMutation("Agenda kegiatan disimpan") { repository.saveAgendaEvent(event) }

    fun deleteAgendaEvent(id: String) =
        runMutation("Agenda dihapus") { repository.deleteAgendaEvent(id) }

    fun saveAssessment(assessment: MemberAssessment) =
        runMutation("Penilaian anggota tersimpan") { repository.saveAssessment(assessment) }

    fun deleteAssessment(id: String) =
        runMutation("Penilaian dihapus") { repository.deleteAssessment(id) }

    fun saveAchievement(achievement: Achievement) =
        runMutation("Prestasi berhasil disimpan") { repository.saveAchievement(achievement) }

    fun deleteAchievement(id: String) =
        runMutation("Prestasi dihapus") { repository.deleteAchievement(id) }

    fun saveInventoryItem(item: InventoryItem) =
        runMutation("Data inventaris disimpan") { repository.saveInventoryItem(item) }

    fun deleteInventoryItem(id: String) =
        runMutation("Barang inventaris dihapus") { repository.deleteInventoryItem(id) }

    fun recordInventoryTransaction(
        item: InventoryItem,
        txType: String,
        qty: Long,
        note: String,
        date: String
    ) = runMutation("Transaksi $txType dicatat") {
        repository.recordInventoryTransaction(item, txType, qty, note, date)
    }

    fun saveGalleryPhoto(photo: GalleryPhoto) =
        runMutation("Foto dokumentasi disimpan") { repository.saveGalleryPhoto(photo) }

    fun deleteGalleryPhoto(id: String) =
        runMutation("Foto dihapus dari galeri") { repository.deleteGalleryPhoto(id) }

    fun saveAnnouncement(announcement: Announcement) =
        runMutation("Pengumuman diterbitkan") { repository.saveAnnouncement(announcement) }

    fun deleteAnnouncement(id: String) =
        runMutation("Pengumuman dihapus") { repository.deleteAnnouncement(id) }

    fun resetDemoData() = runMutation("Data demonstrasi Baristama berhasil disetel ulang") {
        repository.resetAndReseedDemoData(currentUserId, userDisplayName, userEmail)
    }

    fun restoreFromBackupJson(jsonText: String) = viewModelScope.launch {
        _isBusy.value = true
        repository.restoreMembersFromBackupJson(jsonText)
            .onSuccess { count -> _feedbackMessage.value = "Berhasil memulihkan $count data anggota dari cadangan" }
            .onFailure { err -> _feedbackMessage.value = "Gagal memulihkan cadangan: ${err.localizedMessage}" }
        _isBusy.value = false
    }

    fun buildBackupJson(
        members: List<ScoutMember>,
        agendaEvents: List<AgendaEvent>,
        achievements: List<Achievement>,
        inventoryItems: List<InventoryItem>,
        announcements: List<Announcement>
    ): String = repository.buildBackupJson(members, agendaEvents, achievements, inventoryItems, announcements)

    companion object {
        fun computeMemberStats(
            members: List<ScoutMember>,
            sessions: List<AttendanceSession>,
            records: List<AttendanceRecord>
        ): List<MemberAttendanceStat> {
            val validSessionIds = sessions.map { it.id }.toSet()
            val totalMeetings = sessions.size
            return members.map { member ->
                val memberRecs = records.filter {
                    it.memberId == member.id && (validSessionIds.isEmpty() || it.sessionId in validSessionIds)
                }
                val hadir = memberRecs.count { it.attendanceStatus == AttendanceStatus.HADIR }
                val izin = memberRecs.count { it.attendanceStatus == AttendanceStatus.IZIN }
                val sakit = memberRecs.count { it.attendanceStatus == AttendanceStatus.SAKIT }
                val alpa = memberRecs.count { it.attendanceStatus == AttendanceStatus.ALPA }
                val denom = totalMeetings.coerceAtLeast(memberRecs.size)
                val pct = if (denom == 0) 0.0 else (hadir.toDouble() / denom.toDouble()) * 100.0
                MemberAttendanceStat(
                    member = member,
                    hadir = hadir,
                    izin = izin,
                    sakit = sakit,
                    alpa = alpa,
                    totalMeetings = denom,
                    percentage = pct
                )
            }
        }
    }
}
