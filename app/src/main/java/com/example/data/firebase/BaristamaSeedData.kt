package com.example.data.firebase

import com.example.data.model.Achievement
import com.example.data.model.AgendaEvent
import com.example.data.model.Announcement
import com.example.data.model.AttendanceRecord
import com.example.data.model.AttendanceSession
import com.example.data.model.GalleryPhoto
import com.example.data.model.InventoryItem
import com.example.data.model.InventoryTransaction
import com.example.data.model.LearningMaterial
import com.example.data.model.MemberAssessment
import com.example.data.model.QuizAttempt
import com.example.data.model.QuizQuestion
import com.example.data.model.ScoutMember
import com.example.data.model.StaffAccount

object BaristamaSeedData {

    fun staffAccounts(): List<Pair<String, StaffAccount>> = listOf(
        "staff_admin" to StaffAccount(
            username = "admin",
            pinCode = "1234",
            fullName = "Admin Gudep 22.119-22.120",
            role = "ADMIN",
            active = true
        ),
        "staff_pembina_1" to StaffAccount(
            username = "pembina",
            pinCode = "2211",
            fullName = "Kak Hendra Wijaya, S.Pd.",
            role = "PEMBINA",
            active = true
        ),
        "staff_pembina_2" to StaffAccount(
            username = "pembina_putri",
            pinCode = "2212",
            fullName = "Kak Rina Marlina, S.Pd.",
            role = "PEMBINA",
            active = true
        ),
        "staff_anggota" to StaffAccount(
            username = "anggota",
            pinCode = "0001",
            fullName = "Raka Pratama (Pinru Meong Congkok)",
            role = "ANGGOTA",
            linkedMemberId = "mem_01",
            active = true
        )
    )

    fun members(): List<Pair<String, ScoutMember>> = listOf(
        "mem_01" to ScoutMember(
            nia = "22119-001",
            fullName = "Raka Pratama",
            gender = "Putra",
            birthPlace = "Bandung",
            birthDate = "2014-05-14",
            className = "Kelas 6",
            regu = "Meong Congkok",
            roleInRegu = "Pinru",
            address = "Kp. Kencana Indah RT 02/04, Rancaekek",
            parentName = "Budi Pratama",
            parentPhone = "081221001101",
            joinDate = "2024-07-15",
            status = "Aktif",
            qrCode = "BARISTAMA:22119-001"
        ),
        "mem_02" to ScoutMember(
            nia = "22119-002",
            fullName = "Dimas Saputra",
            gender = "Putra",
            birthPlace = "Sumedang",
            birthDate = "2014-08-21",
            className = "Kelas 6",
            regu = "Meong Congkok",
            roleInRegu = "Wapinru",
            address = "Perum Kencana Blok C4, Rancaekek",
            parentName = "Agus Saputra",
            parentPhone = "081221001102",
            joinDate = "2024-07-15",
            status = "Aktif",
            qrCode = "BARISTAMA:22119-002"
        ),
        "mem_03" to ScoutMember(
            nia = "22119-003",
            fullName = "Fajar Ramadhan",
            gender = "Putra",
            birthPlace = "Bandung",
            birthDate = "2015-03-09",
            className = "Kelas 5",
            regu = "Meong Congkok",
            roleInRegu = "Logistik",
            address = "Jl. Teratai No. 8, Rancaekek",
            parentName = "Dedi Kurniawan",
            parentPhone = "081221001103",
            joinDate = "2025-01-10",
            status = "Aktif",
            qrCode = "BARISTAMA:22119-003"
        ),
        "mem_04" to ScoutMember(
            nia = "22119-004",
            fullName = "Bagas Aditya",
            gender = "Putra",
            birthPlace = "Garut",
            birthDate = "2015-11-02",
            className = "Kelas 5",
            regu = "Meong Congkok",
            roleInRegu = "P3K",
            address = "Kp. Bojongloa RT 01/02, Rancaekek",
            parentName = "Hendra Aditya",
            parentPhone = "081221001104",
            joinDate = "2025-01-10",
            status = "Aktif",
            qrCode = "BARISTAMA:22119-004"
        ),
        "mem_05" to ScoutMember(
            nia = "22119-005",
            fullName = "Ilham Maulana",
            gender = "Putra",
            birthPlace = "Bandung",
            birthDate = "2016-02-18",
            className = "Kelas 4",
            regu = "Meong Congkok",
            roleInRegu = "Anggota",
            address = "Perum Kencana Blok A2, Rancaekek",
            parentName = "Ujang Maulana",
            parentPhone = "081221001105",
            joinDate = "2025-07-20",
            status = "Aktif",
            qrCode = "BARISTAMA:22119-005"
        ),
        "mem_06" to ScoutMember(
            nia = "22119-006",
            fullName = "Zaki Alamsyah",
            gender = "Putra",
            birthPlace = "Cimahi",
            birthDate = "2016-06-27",
            className = "Kelas 4",
            regu = "Meong Congkok",
            roleInRegu = "Anggota",
            address = "Jl. Melati No. 19, Rancaekek",
            parentName = "Taufik Alamsyah",
            parentPhone = "081221001106",
            joinDate = "2025-07-20",
            status = "Aktif",
            qrCode = "BARISTAMA:22119-006"
        ),
        "mem_07" to ScoutMember(
            nia = "22120-001",
            fullName = "Siti Aisyah",
            gender = "Putri",
            birthPlace = "Bandung",
            birthDate = "2014-04-03",
            className = "Kelas 6",
            regu = "Bougenville",
            roleInRegu = "Pinru",
            address = "Perum Kencana Blok D7, Rancaekek",
            parentName = "Ahmad Fauzi",
            parentPhone = "081221002201",
            joinDate = "2024-07-15",
            status = "Aktif",
            qrCode = "BARISTAMA:22120-001"
        ),
        "mem_08" to ScoutMember(
            nia = "22120-002",
            fullName = "Nadia Putri Kirana",
            gender = "Putri",
            birthPlace = "Bandung",
            birthDate = "2014-09-15",
            className = "Kelas 6",
            regu = "Bougenville",
            roleInRegu = "Wapinru",
            address = "Jl. Anggrek No. 5, Rancaekek",
            parentName = "Yusuf Hidayat",
            parentPhone = "081221002202",
            joinDate = "2024-07-15",
            status = "Aktif",
            qrCode = "BARISTAMA:22120-002"
        ),
        "mem_09" to ScoutMember(
            nia = "22120-003",
            fullName = "Zahra Khairunnisa",
            gender = "Putri",
            birthPlace = "Tasikmalaya",
            birthDate = "2015-01-29",
            className = "Kelas 5",
            regu = "Bougenville",
            roleInRegu = "Bendahara",
            address = "Kp. Cikijing RT 03/01, Rancaekek",
            parentName = "Rahmat Santoso",
            parentPhone = "081221002203",
            joinDate = "2025-01-10",
            status = "Aktif",
            qrCode = "BARISTAMA:22120-003"
        ),
        "mem_10" to ScoutMember(
            nia = "22120-004",
            fullName = "Kayla Azzahra",
            gender = "Putri",
            birthPlace = "Bandung",
            birthDate = "2015-07-11",
            className = "Kelas 5",
            regu = "Bougenville",
            roleInRegu = "Sekretaris",
            address = "Perum Kencana Blok B9, Rancaekek",
            parentName = "Eko Prasetyo",
            parentPhone = "081221002204",
            joinDate = "2025-01-10",
            status = "Aktif",
            qrCode = "BARISTAMA:22120-004"
        ),
        "mem_11" to ScoutMember(
            nia = "22120-005",
            fullName = "Citra Lestari",
            gender = "Putri",
            birthPlace = "Bandung",
            birthDate = "2016-03-25",
            className = "Kelas 4",
            regu = "Bougenville",
            roleInRegu = "Anggota",
            address = "Jl. Mawar No. 14, Rancaekek",
            parentName = "Slamet Widodo",
            parentPhone = "081221002205",
            joinDate = "2025-07-20",
            status = "Aktif",
            qrCode = "BARISTAMA:22120-005"
        ),
        "mem_12" to ScoutMember(
            nia = "22120-006",
            fullName = "Salma Nurfadilah",
            gender = "Putri",
            birthPlace = "Sumedang",
            birthDate = "2016-10-08",
            className = "Kelas 4",
            regu = "Bougenville",
            roleInRegu = "Anggota",
            address = "Kp. Rancakendal RT 04/05, Rancaekek",
            parentName = "Asep Saepudin",
            parentPhone = "081221002206",
            joinDate = "2025-07-20",
            status = "Aktif",
            qrCode = "BARISTAMA:22120-006"
        )
    )

    fun sessions(): List<Pair<String, AttendanceSession>> = listOf(
        "ses_01" to AttendanceSession(
            date = "2026-09-11",
            topic = "Dasa Darma & Tri Satya",
            reguFilter = "Semua",
            classFilter = "Semua",
            notes = "Latihan pembukaan semester ganjil",
            createdBy = "Kak Hendra Wijaya"
        ),
        "ses_02" to AttendanceSession(
            date = "2026-10-09",
            topic = "Simpul Pangkal, Jangkar & Tali Temali",
            reguFilter = "Semua",
            classFilter = "Semua",
            notes = "Praktik tongkat pramuka",
            createdBy = "Kak Hendra Wijaya"
        ),
        "ses_03" to AttendanceSession(
            date = "2026-11-06",
            topic = "Isyarat Semaphore & Sandi Morse",
            reguFilter = "Semua",
            classFilter = "Semua",
            notes = "Uji kirim pesan antarregu",
            createdBy = "Kak Rina Marlina"
        ),
        "ses_04" to AttendanceSession(
            date = "2026-11-20",
            topic = "PBB Dasar & Yel-Yel Regu",
            reguFilter = "Semua",
            classFilter = "Semua",
            notes = "Persiapan Lomba Kwarran",
            createdBy = "Kak Hendra Wijaya"
        ),
        "ses_05" to AttendanceSession(
            date = "2026-12-01",
            topic = "Pioneering Kaki Tiga & P3K Dasar",
            reguFilter = "Semua",
            classFilter = "Semua",
            notes = "Evaluasi kesiapan Perkemahan",
            createdBy = "Kak Rina Marlina"
        )
    )

    fun attendanceRecords(): List<Pair<String, AttendanceRecord>> {
        val memberIds = (1..12).map { "mem_%02d".format(it) }
        val sessionDates = listOf(
            "ses_01" to "2026-09-11",
            "ses_02" to "2026-10-09",
            "ses_03" to "2026-11-06",
            "ses_04" to "2026-11-20",
            "ses_05" to "2026-12-01"
        )
        val result = mutableListOf<Pair<String, AttendanceRecord>>()
        sessionDates.forEachIndexed { sIdx, (sesId, date) ->
            memberIds.forEachIndexed { mIdx, memId ->
                val status = when {
                    mIdx == 0 || mIdx == 6 -> "HADIR" // Pinru 100%
                    (sIdx == 2 && mIdx == 4) || (sIdx == 4 && mIdx == 11) -> "IZIN"
                    (sIdx == 1 && mIdx == 5) || (sIdx == 3 && mIdx == 10) -> "SAKIT"
                    (sIdx == 3 && mIdx == 5) || (sIdx == 4 && mIdx == 5) -> "ALPA"
                    else -> "HADIR"
                }
                val note = when (status) {
                    "IZIN" -> "Acara keluarga"
                    "SAKIT" -> "Demam ringan"
                    "ALPA" -> "Tanpa keterangan"
                    else -> ""
                }
                result += "${sesId}_${memId}" to AttendanceRecord(
                    sessionId = sesId,
                    memberId = memId,
                    date = date,
                    status = status,
                    note = note
                )
            }
        }
        return result
    }

    fun learningMaterials(): List<Pair<String, LearningMaterial>> = listOf(
        "mat_01" to LearningMaterial(
            title = "Dasa Darma & Tri Satya Pramuka",
            category = "A. Pengetahuan Kepramukaan",
            description = "Memahami kode kehormatan Penggalang berupa Tri Satya dan sepuluh Dasa Darma.",
            objectives = "Anggota hafal dan mampu menerapkan nilai Tri Satya serta Dasa Darma di sekolah.",
            content = "Tri Satya adalah janji Pramuka Penggalang yang terdiri atas tiga kewajiban suci kepada Tuhan, Negara Kesatuan Republik Indonesia, dan sesama.\n\nDasa Darma Pramuka:\n1. Takwa kepada Tuhan Yang Maha Esa\n2. Cinta alam dan kasih sayang sesama manusia\n3. Patriot yang sopan dan kesatria\n4. Patuh dan suka bermusyawarah\n5. Rela menolong dan tabah\n6. Rajin, terampil, dan gembira\n7. Hemat, cermat, dan bersahaja\n8. Disiplin, berani, dan setia\n9. Bertanggung jawab dan dapat dipercaya\n10. Suci dalam pikiran, perkataan, dan perbuatan.",
            videoUrl = "https://www.youtube.com/results?search_query=dasa+darma+pramuka+penggalang",
            completed = true,
            createdBy = "Kak Hendra Wijaya"
        ),
        "mat_02" to LearningMaterial(
            title = "Sejarah Gerakan Pramuka & Baden-Powell",
            category = "A. Pengetahuan Kepramukaan",
            description = "Mengenal Bapak Pandu Dunia Lord Robert Baden-Powell dan lahirnya Gerakan Pramuka Indonesia.",
            objectives = "Menjelaskan hari Pramuka 14 Agustus 1961 dan riwayat kepanduan dunia.",
            content = "Lord Robert Stephenson Smyth Baden-Powell lahir 22 Februari 1857 di London. Pada 1907 ia mengadakan perkemahan pertama di Pulau Brownsea dan menulis buku Scouting for Boys (1908).\n\nDi Indonesia, Presiden Soekarno meresmikan Gerakan Pramuka pada 14 Agustus 1961 (Hari Pramuka) dengan Sri Sultan Hamengkubuwono IX sebagai Bapak Pramuka Indonesia.",
            videoUrl = "https://www.youtube.com/results?search_query=sejarah+gerakan+pramuka",
            completed = true,
            createdBy = "Kak Hendra Wijaya"
        ),
        "mat_03" to LearningMaterial(
            title = "Lambang Tunas Kelapa & Struktur Organisasi",
            category = "A. Pengetahuan Kepramukaan",
            description = "Makna filosofis Tunas Kelapa karya Soenardjo Atmodipurwo dan tingkatan Siaga-Penggalang.",
            objectives = "Menyebutkan 6 arti lambang Tunas Kelapa dan tingkatan Penggalang (Ramu, Rakit, Terap).",
            content = "Lambang Gerakan Pramuka berbentuk bayangan Tunas Kelapa melambangkan:\n• Buah nyiur tumbuh (cikal): Pramuka sebagai inti kelangsungan hidup bangsa.\n• Tahan lama: jasmani & rohani kuat.\n• Tumbuh di mana saja: mudah menyesuaikan diri.\n• Menjulang lurus: cita-cita tinggi.\n• Akar kuat: berpegang pada dasar kokoh.\n• Serbaguna: bermanfaat bagi tanah air.\n\nStruktur Basis: Gudep 22.119 (Putra - Regu Meong Congkok) & 22.120 (Putri - Regu Bougenville), Kwarran Rancaekek.",
            completed = false,
            createdBy = "Kak Rina Marlina"
        ),
        "mat_04" to LearningMaterial(
            title = "Semaphore: Teknik Mengirim & Menerima",
            category = "B. Keterampilan Kepramukaan",
            description = "Menguasai posisi jarum jam bendera semaphore huruf A sampai Z untuk komunikasi jarak jauh.",
            objectives = "Mengirim dan membaca minimal 5 kata semaphore dengan cepat dan tepat.",
            content = "Semaphore menggunakan sepasang bendera berukuran 45x45 cm berwarna merah-kuning.\n\nPosisi Lingkaran 1 (A–G):\n• A: Tangan kanan ke bawah-kiri (arah jam 7-8), kiri lurus bawah\n• B: Kanan mendatar kiri, kiri lurus bawah\n• C: Kanan miring atas-kiri, kiri lurus bawah\n• D: Kanan lurus atas, kiri lurus bawah\n\nTips: Lakukan gerakan tegas, siku lurus, dan beri jeda spasi dengan posisi silang di bawah.",
            videoUrl = "https://www.youtube.com/results?search_query=belajar+semaphore+pramuka",
            completed = true,
            createdBy = "Kak Rina Marlina"
        ),
        "mat_05" to LearningMaterial(
            title = "Sandi Morse, Sandi Kotak & Sandi Rumput",
            category = "B. Keterampilan Kepramukaan",
            description = "Dasar titik (.) dan garis (-) Morse serta konversinya ke Sandi Rumput dan Sandi Angka.",
            objectives = "Memecahkan pesan sandi Morse, Sandi Kotak I, dan Sandi Rumput.",
            content = "Kode Morse terdiri dari titik (.) pendek dan garis (-) panjang:\nA = .-\nB = -...\nC = -.-.\nD = -..\nE = .\nI = ..\nM = --\nO = ---\nS = ...\nT = -\n\nSandi Rumput: Titik (.) digambar rumput pendek, garis (-) digambar rumput tinggi, pemisah huruf berupa garis datar pendek.",
            completed = false,
            createdBy = "Kak Hendra Wijaya"
        ),
        "mat_06" to LearningMaterial(
            title = "Tali-Temali, Pioneering & Kompas Peta Pita",
            category = "B. Keterampilan Kepramukaan",
            description = "Simpul mati, simpul pangkal, ikatan palang, pioneering kaki tiga, serta membaca arah kompas 8 penjuru.",
            objectives = "Membuat rak piring mini/kaki tiga dan menentukan azimuth kompas.",
            content = "Simpul Wajib Penggalang:\n1. Simpul Mati: menyambung dua tali sama besar.\n2. Simpul Pangkal: memulai dan mengakhiri ikatan pada tongkat.\n3. Simpul Jangkar: membuat tandu darurat.\n4. Ikatan Palang: mengikat dua tongkat bersilangan tegak lurus.\n5. Kompas Bidik: Utara (0°/360°), Timur (90°), Selatan (180°), Barat (270°).",
            completed = false,
            createdBy = "Kak Hendra Wijaya"
        ),
        "mat_07" to LearningMaterial(
            title = "Peraturan Baris-Berbaris (PBB) Dasar",
            category = "B. Keterampilan Kepramukaan",
            description = "Aba-aba petunjuk, peringatan, pelaksanaan serta gerakan di tempat dan berjalan.",
            objectives = "Melakukan sikap sempurna, hadap kanan/kiri, balik kanan, dan langkah tegap kompak.",
            content = "Aba-aba PBB terbagi 3: Petunjuk (Untuk perhatian), Peringatan (Siap), dan Pelaksanaan (Gerak/Jalan/Mulai).\n\nSikap Sempurna: Tumit rapat, ujung kaki dibuka 45°, tangan mengepal lurus di jahitan celana/rok, pandangan lurus ke depan.",
            completed = false,
            createdBy = "Kak Hendra Wijaya"
        ),
        "mat_08" to LearningMaterial(
            title = "Pancasila, Wawasan Kebangsaan & ASEAN",
            category = "C. Pengetahuan Umum",
            description = "Mengamalkan sila Pancasila, mengenal lagu nasional Indonesia, dan 10 negara sahabat ASEAN.",
            objectives = "Menghafal lambang sila Pancasila dan ibu kota negara ASEAN.",
            content = "Lambang Sila Pancasila:\n1. Bintang Emas (Ketuhanan YME)\n2. Rantai Emas (Kemanusiaan)\n3. Pohon Beringin (Persatuan Indonesia)\n4. Kepala Banteng (Kerakyatan)\n5. Padi & Kapas (Keadilan Sosial)\n\nASEAN didirikan 8 Agustus 1967 di Bangkok oleh Indonesia, Malaysia, Filipina, Singapura, dan Thailand.",
            completed = false,
            createdBy = "Kak Rina Marlina"
        ),
        "mat_09" to LearningMaterial(
            title = "Pelestarian Lingkungan & Sosial Budaya",
            category = "C. Pengetahuan Umum",
            description = "Cinta alam sesuai Dasa Darma ke-2, pemilahan sampah 3R, dan budaya Jawa Barat.",
            objectives = "Menerapkan Reduce-Reuse-Recycle dan mengenal budaya Sunda Rancaekek.",
            content = "Gerakan 3R: Reduce (kurangi plastik sekali pakai), Reuse (gunakan ulang botol minum/tumbler saat latihan), Recycle (daur ulang kertas/kardus untuk hasta karya regu).",
            completed = false,
            createdBy = "Kak Rina Marlina"
        ),
        "mat_10" to LearningMaterial(
            title = "P3K Dasar & Keselamatan Luar Ruangan",
            category = "D. Kesehatan dan Keselamatan",
            description = "Pertolongan pertama pada luka ringan, mimisan, pingsan, dan mitigasi bencana gempa.",
            objectives = "Melakukan langkah aman P3K dan evakuasi gempa (Drop, Cover, Hold On).",
            content = "Langkah P3K Luka Ringan:\n1. Cuci tangan atau gunakan sarung tangan bersih.\n2. Bersihkan luka dengan air mengalir.\n3. Oleskan antiseptik dan tutup dengan kasa steril.\n\nKesiapsiagaan Gempa: Lindungi kepala di bawah meja kokoh, jauhi kaca, keluar tertib ke titik kumpul lapangan SDN Kencana Indah 02.",
            completed = false,
            createdBy = "Kak Hendra Wijaya"
        ),
        "mat_11" to LearningMaterial(
            title = "Pola Hidup Sehat & Kebersihan Perkemahan",
            category = "D. Kesehatan dan Keselamatan",
            description = "Gizi seimbang isi piringku, cuci tangan 6 langkah, dan sanitasi area perkemahan.",
            objectives = "Menjaga kebersihan tenda, alat makan, dan kebugaran sebelum berkegiatan.",
            content = "Selalu bawa botol minum pribadi, sarapan sebelum latihan atau perkemahan, dan jaga parit drainase di sekitar tenda tetap bersih.",
            completed = false,
            createdBy = "Kak Rina Marlina"
        ),
        "mat_12" to LearningMaterial(
            title = "Kepemimpinan Regu, Disiplin & Kemandirian",
            category = "E. Pendidikan Karakter",
            description = "Membangun jiwa pemimpin Pinru/Wapinru, kerja sama tim, tanggung jawab, dan kepedulian.",
            objectives = "Setiap anggota mampu memimpin doa/yel-yel dan bekerja sama menyelesaikan tugas regu.",
            content = "Sistem Beregu melatih anggota bertanggung jawab atas tugas masing-masing: Pinru memimpin koordinasi, Wapinru membantu kesiapan barisan, Logistik menjaga alat, dan semua anggota saling menolong dengan gembira.",
            completed = true,
            createdBy = "Kak Hendra Wijaya"
        )
    )

    fun quizQuestions(): List<Pair<String, QuizQuestion>> = listOf(
        "q_01" to QuizQuestion(
            category = "Pengetahuan kepramukaan",
            questionType = "Pilihan Ganda",
            prompt = "Siapakah Bapak Pandu Dunia yang mendirikan gerakan kepanduan?",
            options = listOf("Lord Robert Baden-Powell", "Sri Sultan Hamengkubuwono IX", "Ki Hajar Dewantara", "Jenderal Soedirman"),
            correctAnswer = "Lord Robert Baden-Powell",
            explanation = "Lord Robert Baden-Powell mendirikan gerakan kepanduan pada 1907 lewat perkemahan Pulau Brownsea."
        ),
        "q_02" to QuizQuestion(
            category = "Pengetahuan kepramukaan",
            questionType = "Pilihan Ganda",
            prompt = "Tanggal berapakah diperingati sebagai Hari Pramuka Indonesia?",
            options = listOf("14 Agustus", "17 Agustus", "20 Mei", "28 Oktober"),
            correctAnswer = "14 Agustus",
            explanation = "Gerakan Pramuka diresmikan oleh Presiden Soekarno pada tanggal 14 Agustus 1961."
        ),
        "q_03" to QuizQuestion(
            category = "Pengetahuan kepramukaan",
            questionType = "Benar atau Salah",
            prompt = "Regu putri di Basis SDN Kencana Indah 02 bernama Regu Bougenville dengan nomor Gudep 22.120.",
            options = listOf("Benar", "Salah"),
            correctAnswer = "Benar",
            explanation = "Gudep 22.119 untuk putra (Meong Congkok) dan 22.120 untuk putri (Bougenville)."
        ),
        "q_04" to QuizQuestion(
            category = "Semaphore",
            questionType = "Tebak Gambar",
            prompt = "Perhatikan isyarat bendera Semaphore berikut: tangan kanan di posisi jam 7-8 (miring bawah kiri) dan tangan kiri lurus ke bawah. Huruf apakah itu?",
            options = listOf("A", "B", "C", "D"),
            correctAnswer = "A",
            explanation = "Huruf A dalam Semaphore ditandai satu bendera miring 45° ke kiri bawah dan satu lurus ke bawah.",
            symbolHint = "SEMAPHORE_A"
        ),
        "q_05" to QuizQuestion(
            category = "Semaphore",
            questionType = "Tebak Gambar",
            prompt = "Isyarat Semaphore dengan satu tangan lurus tepat ke atas (jam 12) dan tangan lainnya lurus ke bawah (jam 6) menunjukkan huruf?",
            options = listOf("C", "D", "K", "L"),
            correctAnswer = "D",
            explanation = "Huruf D memiliki posisi bendera kanan tegak lurus ke atas (jam 12) dan kiri lurus ke bawah.",
            symbolHint = "SEMAPHORE_D"
        ),
        "q_06" to QuizQuestion(
            category = "Morse",
            questionType = "Tebak Sandi",
            prompt = "Terjemahkan kode Morse berikut:  ...  ---  ...",
            options = listOf("SOS", "OK", "PBB", "SDN"),
            correctAnswer = "SOS",
            explanation = "S = ... (tiga titik) dan O = --- (tiga garis), sehingga ... --- ... dibaca SOS.",
            symbolHint = "MORSE:... --- ..."
        ),
        "q_07" to QuizQuestion(
            category = "Morse",
            questionType = "Tebak Sandi",
            prompt = "Dalam Sandi Angka (A=1, B=2, ..., Z=26), kata apakah yang dibentuk oleh kode: 16 - 18 - 1 - 13 - 21 - 11 - 1?",
            options = listOf("PRAMUKA", "PEMBINA", "PENGGALANG", "PANCASILA"),
            correctAnswer = "PRAMUKA",
            explanation = "16=P, 18=R, 1=A, 13=M, 21=U, 11=K, 1=A -> PRAMUKA.",
            symbolHint = "SANDI:16-18-1-13-21-11-1"
        ),
        "q_08" to QuizQuestion(
            category = "Tali-temali",
            questionType = "Pilihan Ganda",
            prompt = "Simpul apakah yang digunakan untuk memulai dan mengakhiri ikatan pada sebatang tongkat?",
            options = listOf("Simpul Pangkal", "Simpul Mati", "Simpul Kembar", "Simpul Nelayan"),
            correctAnswer = "Simpul Pangkal",
            explanation = "Simpul pangkal berfungsi mengikat tali pada tiang atau tongkat sebagai awal/akhir ikatan pioneering."
        ),
        "q_09" to QuizQuestion(
            category = "PBB",
            questionType = "Pilihan Ganda",
            prompt = "Aba-aba 'Siap!' atau 'Jalan di tempat!' termasuk jenis aba-aba?",
            options = listOf("Aba-aba Peringatan", "Aba-aba Pelaksanaan", "Aba-aba Petunjuk", "Aba-aba Bebas"),
            correctAnswer = "Aba-aba Peringatan",
            explanation = "Aba-aba peringatan memberi tahu gerakan apa yang akan dilakukan sebelum kata pelaksanaan seperti 'Gerak!'."
        ),
        "q_10" to QuizQuestion(
            category = "Kesehatan",
            questionType = "Pilihan Ganda",
            prompt = "Tindakan pertama yang paling tepat saat teman mengalami luka gores ringan di lapangan adalah?",
            options = listOf("Mencuci luka dengan air bersih mengalir lalu memberi antiseptik", "Menutup luka dengan tanah", "Mengolesi pasta gigi", "Membiarkannya tanpa dibersihkan"),
            correctAnswer = "Mencuci luka dengan air bersih mengalir lalu memberi antiseptik",
            explanation = "Membersihkan luka dengan air mengalir mencegah infeksi sebelum diberi antiseptik dan kasa steril."
        ),
        "q_11" to QuizQuestion(
            category = "Wawasan kebangsaan",
            questionType = "Isian Singkat",
            prompt = "Tuliskan nama lambang sila ke-4 Pancasila (dua kata)!",
            options = emptyList(),
            correctAnswer = "Kepala Banteng",
            explanation = "Sila ke-4 Kerakyatan yang Dipimpin oleh Hikmat Kebijaksanaan dalam Permusyawaratan/Perwakilan dilambangkan Kepala Banteng."
        ),
        "q_12" to QuizQuestion(
            category = "Pengetahuan umum",
            questionType = "Benar atau Salah",
            prompt = "Arah Timur pada kompas bidik memiliki nilai azimuth 90 derajat.",
            options = listOf("Benar", "Salah"),
            correctAnswer = "Benar",
            explanation = "Utara = 0°/360°, Timur = 90°, Selatan = 180°, Barat = 270°."
        )
    )

    fun quizAttempts(): List<Pair<String, QuizAttempt>> = listOf(
        "qa_01" to QuizAttempt(participantName = "Raka Pratama", category = "Pengetahuan kepramukaan", score = 95, totalQuestions = 10, durationSeconds = 115),
        "qa_02" to QuizAttempt(participantName = "Siti Aisyah", category = "Semaphore", score = 90, totalQuestions = 10, durationSeconds = 128),
        "qa_03" to QuizAttempt(participantName = "Nadia Putri Kirana", category = "Morse", score = 85, totalQuestions = 10, durationSeconds = 140),
        "qa_04" to QuizAttempt(participantName = "Dimas Saputra", category = "Tali-temali", score = 80, totalQuestions = 10, durationSeconds = 152)
    )

    fun agendaEvents(): List<Pair<String, AgendaEvent>> = listOf(
        "ag_01" to AgendaEvent(
            title = "Latihan Rutin Pionering & Kompas",
            category = "Latihan rutin",
            date = "2026-12-04",
            time = "14:00 - 16:00",
            location = "Lapangan SDN Kencana Indah 02",
            description = "Praktik ikatan palang, kaki tiga, dan membaca azimuth kompas.",
            picName = "Kak Hendra Wijaya",
            participants = "Regu Meong Congkok & Bougenville",
            equipment = "Tongkat pramuka, tali pramuka 5m, kompas bidik",
            status = "Terjadwal",
            reminderEnabled = true
        ),
        "ag_02" to AgendaEvent(
            title = "Seleksi Regu Inti Lomba Tingkat II",
            category = "Seleksi regu",
            date = "2026-12-11",
            time = "13:30 - 16:30",
            location = "Aula & Lapangan SDN Kencana Indah 02",
            description = "Seleksi keterampilan PBB, Semaphore, Morse, dan P3K untuk utusan Kwarran.",
            picName = "Kak Rina Marlina",
            participants = "Anggota Kelas 5 & 6",
            equipment = "Bendera semaphore, peluit morse, buku SKU",
            status = "Terjadwal",
            reminderEnabled = true
        ),
        "ag_03" to AgendaEvent(
            title = "Perkemahan Sabtu Minggu (Persami) Basis",
            category = "Perkemahan",
            date = "2026-12-19",
            time = "08:00 - Selesai",
            location = "Halaman SDN Kencana Indah 02",
            description = "Persami akhir semester, api unggun, pentas seni, dan pelantikan Penggalang Ramu.",
            picName = "Kak Hendra Wijaya & Kak Rina",
            participants = "Seluruh Anggota Baristama",
            equipment = "Tenda regu, matras, perlengkapan P3K, senter",
            status = "Persiapan",
            reminderEnabled = true
        ),
        "ag_04" to AgendaEvent(
            title = "Bakti Sosial Kebersihan Lingkungan Sekolah",
            category = "Kegiatan sosial",
            date = "2026-12-26",
            time = "07:30 - 10:30",
            location = "Lingkungan RW 04 Kencana Indah",
            description = "Kerja bakti dan kampanye pemilahan sampah organik-anorganik.",
            picName = "Kak Rina Marlina",
            participants = "Seluruh Anggota",
            equipment = "Sarung tangan, kantong sampah pilah, sapu lidi",
            status = "Terjadwal",
            reminderEnabled = false
        ),
        "ag_05" to AgendaEvent(
            title = "Pelantikan Penggalang Ramu Gelombang 1",
            category = "Pelantikan",
            date = "2026-11-13",
            time = "14:00 - 16:00",
            location = "Lapangan Upacara SDN Kencana Indah 02",
            description = "Upacara pelantikan dan penyematan TKU Penggalang Ramu.",
            picName = "Kak Hendra Wijaya",
            participants = "8 Anggota Kelas 5 & 6",
            equipment = "Bendera Merah Putih, TKU Ramu, perangkat upacara",
            status = "Selesai",
            reminderEnabled = false,
            documentationNote = "8 anggota resmi dilantik dengan lancar."
        )
    )

    fun assessments(): List<Pair<String, MemberAssessment>> = listOf(
        "as_01" to MemberAssessment(
            memberId = "mem_01",
            date = "2026-11-28",
            periodLabel = "Semester Ganjil 2026",
            characterScores = mapOf(
                "Kedisiplinan" to 4L, "Tanggung jawab" to 4L, "Kerja sama" to 4L,
                "Kepemimpinan" to 4L, "Kemandirian" to 3L, "Keaktifan" to 4L, "Kepedulian" to 4L
            ),
            knowledgeScores = mapOf(
                "Pengetahuan kepramukaan" to 4L, "Pengetahuan umum" to 3L, "Pemahaman materi latihan" to 4L
            ),
            skillScores = mapOf(
                "Semaphore" to 4L, "Morse" to 3L, "Tali-temali" to 4L, "PBB" to 4L, "Pioneering" to 4L
            ),
            averageScore = 3.8,
            coachNotes = "Teladan kepemimpinan regu Meong Congkok, siap ikut LT II.",
            evaluatorName = "Kak Hendra Wijaya"
        ),
        "as_02" to MemberAssessment(
            memberId = "mem_07",
            date = "2026-11-28",
            periodLabel = "Semester Ganjil 2026",
            characterScores = mapOf(
                "Kedisiplinan" to 4L, "Tanggung jawab" to 4L, "Kerja sama" to 4L,
                "Kepemimpinan" to 4L, "Kemandirian" to 4L, "Keaktifan" to 4L, "Kepedulian" to 4L
            ),
            knowledgeScores = mapOf(
                "Pengetahuan kepramukaan" to 4L, "Pengetahuan umum" to 4L, "Pemahaman materi latihan" to 4L
            ),
            skillScores = mapOf(
                "Semaphore" to 4L, "Morse" to 4L, "Tali-temali" to 3L, "PBB" to 4L, "Pioneering" to 3L
            ),
            averageScore = 3.87,
            coachNotes = "Sangat unggul pada Semaphore, Morse, dan kekompakan regu Bougenville.",
            evaluatorName = "Kak Rina Marlina"
        ),
        "as_03" to MemberAssessment(
            memberId = "mem_03",
            date = "2026-11-28",
            periodLabel = "Semester Ganjil 2026",
            characterScores = mapOf(
                "Kedisiplinan" to 3L, "Tanggung jawab" to 3L, "Kerja sama" to 4L,
                "Kepemimpinan" to 3L, "Kemandirian" to 3L, "Keaktifan" to 3L, "Kepedulian" to 4L
            ),
            knowledgeScores = mapOf(
                "Pengetahuan kepramukaan" to 3L, "Pengetahuan umum" to 3L, "Pemahaman materi latihan" to 3L
            ),
            skillScores = mapOf(
                "Semaphore" to 3L, "Morse" to 2L, "Tali-temali" to 4L, "PBB" to 3L, "Pioneering" to 3L
            ),
            averageScore = 3.13,
            coachNotes = "Terampil tali-temali, perlu tambahan latihan kode Morse.",
            evaluatorName = "Kak Hendra Wijaya"
        )
    )

    fun achievements(): List<Pair<String, Achievement>> = listOf(
        "ach_01" to Achievement(
            title = "Juara 1 Lomba PBB & Yel-Yel Penggalang",
            level = "Kwartir Ranting Rancaekek",
            date = "2026-10-18",
            participantOrRegu = "Regu Meong Congkok",
            competitionCategory = "PBB & Ketangkasan",
            rank = "Juara 1",
            description = "Meraih nilai tertinggi dalam lomba PBB antarSD se-Kecamatan Rancaekek.",
            certificateNote = "Piagam No. 042/KWR-RCK/X/2026"
        ),
        "ach_02" to Achievement(
            title = "Juara 1 Lomba Semaphore & Morse Putri",
            level = "Kwartir Ranting Rancaekek",
            date = "2026-10-18",
            participantOrRegu = "Regu Bougenville",
            competitionCategory = "Teknik Kepramukaan",
            rank = "Juara 1",
            description = "Kecepatan dan ketepatan 100% dalam babak final pengiriman pesan sandi.",
            certificateNote = "Piagam No. 045/KWR-RCK/X/2026"
        ),
        "ach_03" to Achievement(
            title = "Juara 2 Pioneering Mini Tenda & Menara",
            level = "Kwartir Cabang Kab. Bandung",
            date = "2026-08-14",
            participantOrRegu = "Tim Gabungan Baristama",
            competitionCategory = "Pioneering",
            rank = "Juara 2",
            description = "Lomba peringatan Hari Pramuka ke-65 tingkat Kabupaten Bandung.",
            certificateNote = "Piagam Kwarcab 2026"
        ),
        "ach_04" to Achievement(
            title = "Regu Tergiat & Terbersih Persami",
            level = "Gugus Depan 22.119-22.120",
            date = "2025-12-20",
            participantOrRegu = "Regu Bougenville",
            competitionCategory = "Kemandirian & Kebersihan",
            rank = "Juara Umum",
            description = "Penghargaan kebersihan tenda dan kedisiplinan selama Persami 2025.",
            certificateNote = "Sertifikat Basis SDN Kencana Indah 02"
        )
    )

    fun inventoryItems(): List<Pair<String, InventoryItem>> = listOf(
        "inv_01" to InventoryItem(
            name = "Tenda Regu Kapasitas 8 Orang",
            category = "Perlengkapan perkemahan",
            quantity = 4,
            availableQty = 3,
            condition = "Baik",
            purchaseDate = "2025-02-10",
            storageLocation = "Gudang Pramuka Ruang A",
            notes = "Lengkap dengan pasak & tali guyline"
        ),
        "inv_02" to InventoryItem(
            name = "Tongkat Pramuka Bambu 160 cm",
            category = "Perlengkapan latihan",
            quantity = 30,
            availableQty = 26,
            condition = "Baik",
            purchaseDate = "2025-07-01",
            storageLocation = "Rak Tongkat Lapangan",
            notes = "Cat merah-putih Baristama"
        ),
        "inv_03" to InventoryItem(
            name = "Set Bendera Semaphore (Sepasang)",
            category = "Perlengkapan latihan",
            quantity = 12,
            availableQty = 12,
            condition = "Baik",
            purchaseDate = "2025-08-10",
            storageLocation = "Lemari Peralatan Latihan",
            notes = "Kain katun merah-kuning standar"
        ),
        "inv_04" to InventoryItem(
            name = "Kompas Bidik & Peta Pita Set",
            category = "Perlengkapan latihan",
            quantity = 6,
            availableQty = 6,
            condition = "Baik",
            purchaseDate = "2026-01-15",
            storageLocation = "Lemari Peralatan Latihan",
            notes = "Kalibrasi baik"
        ),
        "inv_05" to InventoryItem(
            name = "Tiang & Bendera Upacara Merah Putih + WOSM",
            category = "Perlengkapan upacara",
            quantity = 3,
            availableQty = 3,
            condition = "Baik",
            purchaseDate = "2024-08-01",
            storageLocation = "Ruang Guru / Gudep",
            notes = "Siap pakai untuk pelantikan"
        ),
        "inv_06" to InventoryItem(
            name = "Kotak P3K Lengkap & Tandu Lipat",
            category = "Peralatan P3K",
            quantity = 4,
            availableQty = 4,
            condition = "Baik",
            purchaseDate = "2026-03-05",
            storageLocation = "UKS / Pos P3K",
            notes = "Isi antiseptik, kasa, plester diperbarui Nov 2026"
        ),
        "inv_07" to InventoryItem(
            name = "Buku Induk, Stempel Gudep & Map Arsip",
            category = "Perlengkapan administrasi",
            quantity = 5,
            availableQty = 5,
            condition = "Baik",
            purchaseDate = "2025-01-12",
            storageLocation = "Lemari Arsip Gudep",
            notes = "Gudep 22.119-22.120"
        )
    )

    fun inventoryTransactions(): List<Pair<String, InventoryTransaction>> = listOf(
        "tx_01" to InventoryTransaction(
            itemId = "inv_01",
            itemName = "Tenda Regu Kapasitas 8 Orang",
            txType = "PINJAM",
            quantity = 1,
            borrowerOrNote = "Regu Meong Congkok - Simulasi Mendirikan Tenda",
            date = "2026-11-28"
        ),
        "tx_02" to InventoryTransaction(
            itemId = "inv_02",
            itemName = "Tongkat Pramuka Bambu 160 cm",
            txType = "PINJAM",
            quantity = 4,
            borrowerOrNote = "Latihan Pioneering Regu Bougenville",
            date = "2026-11-30"
        ),
        "tx_03" to InventoryTransaction(
            itemId = "inv_06",
            itemName = "Kotak P3K Lengkap & Tandu Lipat",
            txType = "MASUK",
            quantity = 2,
            borrowerOrNote = "Penambahan stok P3K persiapan Persami",
            date = "2026-11-15"
        )
    )

    fun galleryPhotos(): List<Pair<String, GalleryPhoto>> = listOf(
        "gal_01" to GalleryPhoto(
            title = "Latihan Pioneering Kaki Tiga",
            date = "2026-11-20",
            description = "Regu Meong Congkok & Bougenville berkolaborasi membangun menara kaki tiga.",
            category = "Latihan rutin",
            presetKey = "activity"
        ),
        "gal_02" to GalleryPhoto(
            title = "Persiapan Kemah Persami",
            date = "2026-11-10",
            description = "Simulasi pemasangan tenda regu di halaman SDN Kencana Indah 02.",
            category = "Perkemahan",
            presetKey = "hero"
        ),
        "gal_03" to GalleryPhoto(
            title = "Piala Juara 1 Kwarran Rancaekek",
            date = "2026-10-18",
            description = "Penyerahan piala juara PBB & Semaphore di Kwarran Rancaekek.",
            category = "Prestasi",
            presetKey = "trophy"
        ),
        "gal_04" to GalleryPhoto(
            title = "Belajar Sandi & Semaphore Bersama",
            date = "2026-11-06",
            description = "Sesi praktik teknik kepramukaan dan kuis beregu.",
            category = "Kegiatan basis",
            presetKey = "learning"
        )
    )

    fun announcements(): List<Pair<String, Announcement>> = listOf(
        "ann_01" to Announcement(
            title = "Persiapan Persami Semester Ganjil",
            body = "Seluruh anggota kelas 4, 5, dan 6 diharapkan membawa botol minum, buku SKU, dan tali pramuka pada latihan Jumat pukul 14.00 WIB.",
            author = "Kak Hendra Wijaya",
            date = "2026-12-01",
            pinned = true
        ),
        "ann_02" to Announcement(
            title = "Jadwal Seleksi Regu Inti LT II",
            body = "Seleksi keterampilan Semaphore, Morse, dan PBB dilaksanakan pada Jumat 11 Desember 2026 di Aula Sekolah.",
            author = "Kak Rina Marlina",
            date = "2026-11-29",
            pinned = false
        )
    )
}
