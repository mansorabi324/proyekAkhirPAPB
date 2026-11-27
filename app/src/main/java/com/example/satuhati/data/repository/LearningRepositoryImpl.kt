package com.example.satuhati.data.repository

import android.util.Log
import com.example.satuhati.data.local.dao.LearningDao
import com.example.satuhati.data.local.dao.PregnancyProfileDao
import com.example.satuhati.data.local.dao.QuizResultDao
import com.example.satuhati.data.local.entity.LearningModuleEntity
import com.example.satuhati.data.local.entity.PregnancyProfileEntity
import com.example.satuhati.data.local.entity.QuizResultEntity
import com.example.satuhati.domain.model.LearningModule
import com.example.satuhati.domain.model.ModuleReadingStatus
import com.example.satuhati.domain.model.PregnancyInfo
import com.example.satuhati.domain.model.QuizQuestion
import com.example.satuhati.domain.model.QuizResult
import com.example.satuhati.domain.repository.ILearningRepository
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LearningRepositoryImpl(
    private val learningDao: LearningDao,
    private val quizResultDao: QuizResultDao,
    private val pregnancyProfileDao: PregnancyProfileDao,
    private val externalScope: CoroutineScope? = null
) : ILearningRepository {

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Log.e("LearningRepository", "Unhandled coroutine error", throwable)
    }
    private val scope: CoroutineScope = externalScope ?: CoroutineScope(Dispatchers.IO + SupervisorJob() + exceptionHandler)

    val staticModules: List<LearningModule> = listOf(
        // ==========================================
        // TRIMESTER 1 (5 MODUL)
        // ==========================================
        LearningModule(
            id = "mod-t1-fisik-emosi",
            trimester = 1,
            title = "Perubahan Fisik & Emosional Ibu di Awal Kehamilan",
            summary = "Pahami lonjakan hormon estrogen dan hCG yang memicu perubahan suasana hati, kelelahan, dan sensitivitas indra penciuman.",
            estimatedMinutes = 4,
            contentSections = listOf(
                "Trimester pertama (minggu 1-13) ditandai dengan perubahan hormonal drastis. Hormon Human Chorionic Gonadotropin (hCG) dan progesteron melonjak tinggi untuk mempertahankan kehamilan, yang sering membuat ibu merasa sangat lelah walau cukup tidur.",
                "Perubahan fisik yang lazim terjadi meliputi payudara yang membengkak dan nyeri sentuh, frekuensi buang air kecil meningkat, dan sensitivitas penciuman yang tajam terhadap aroma tertentu.",
                "Secara emosional, ibu dapat mengalami fluktuasi suasana hati (mood swings) yang cepat antara rasa bahagia, cemas, dan mudah menangis. Ini adalah respons neurobiologis yang valid, bukan sekadar emosi yang dibuat-buat."
            ),
            husbandTips = "Validasi perasaan Bunda tanpa menghakimi. Jika Bunda tampak lelah atau sensitif, berikan pelukan hangat, ambil alih tugas rumah tangga, dan siapkan minuman hangat di pagi hari.",
            questions = listOf(
                QuizQuestion(
                    id = "q-t1-fe-1",
                    question = "Apa penyebab biologis utama perubahan suasana hati dan kelelahan ekstrem pada ibu di awal kehamilan?",
                    options = listOf(
                        "Ibu kurang berolahraga dan kurang tidur",
                        "Lonjakan hormon kehamilan seperti hCG dan progesteron",
                        "Penurunan drastis aliran darah ke seluruh tubuh",
                        "Pola makan yang terlalu banyak karbohidrat"
                    ),
                    correctOptionIndex = 1,
                    clinicalWarningTitle = "Adaptasi Hormonal Trimester Pertama",
                    clinicalExplanation = "Peningkatan hormon hCG dan progesteron secara cepat berperan penting menjaga dinding rahim, namun efek sampingnya memengaruhi neurotransmiter otak dan sistem metabolisme tubuh sehingga memicu rasa lelah dan perubahan suasana hati.",
                    coupleSharingPrompt = "Tanyakan pada Bunda aroma atau hal apa yang paling sering membuatnya merasa tidak nyaman belakangan ini."
                )
            )
        ),
        LearningModule(
            id = "mod-t1-nutrisi-folat",
            trimester = 1,
            title = "Kebutuhan Asam Folat & Nutrisi Penting Trimester 1",
            summary = "Pentingnya suplementasi asam folat 400 mcg untuk pencegahan spina bifida dan pemenuhan mikronutrien penting janin.",
            estimatedMinutes = 5,
            contentSections = listOf(
                "Trimester pertama adalah masa krusial organogenesis, yaitu pembentukan organ-organ vital janin. Salah satu proses paling penting adalah penutupan tabung saraf yang terjadi dalam 28 hari pertama kehamilan.",
                "Asam folat minimal 400 mcg per hari wajib dikonsumsi secara konsisten untuk mencegah cacat tabung saraf (Neural Tube Defects seperti anensefali dan spina bifida). Sumber makanan kaya folat antara lain bayam, brokoli, alpukat, dan kacang-kacangan.",
                "Selain asam folat, asupan cairan minimal 2 hingga 2,5 liter air per hari sangat dibutuhkan untuk mendukung peningkatan volume plasma darah dan cairan ketuban awal."
            ),
            husbandTips = "Letakkan suplemen asam folat di tempat yang mudah terlihat (misal di samping meja makan) dan siapkan segelas air putih untuk mengingatkan Bunda meminumnya di jam yang sama setiap hari.",
            questions = listOf(
                QuizQuestion(
                    id = "q-t1-nf-1",
                    question = "Kapan masa paling kritis konsumsi asam folat untuk mencegah cacat tabung saraf janin?",
                    options = listOf(
                        "Hanya saat mendekati waktu persalinan",
                        "Saat trimester ketiga ketika berat janin meningkat",
                        "Pada 28 hari pertama kehamilan hingga akhir trimester 1",
                        "Setelah bayi lahir saat masa pemberian ASI"
                    ),
                    correctOptionIndex = 2,
                    clinicalWarningTitle = "Pencegahan Cacat Tabung Saraf (NTD)",
                    clinicalExplanation = "Tabung saraf janin yang akan menjadi otak dan sumsum tulang belakang menutup pada minggu ke-3 hingga ke-4 kehamilan (28 hari pertama), sehingga suplementasi asam folat harus diminum sejak dini.",
                    coupleSharingPrompt = "Diskusikan jam minum vitamin harian Bunda agar suami dapat membantu mengingatkan dengan teratur."
                )
            )
        ),
        LearningModule(
            id = "mod-t1-morning-sickness",
            trimester = 1,
            title = "Mendampingi Istri Menghadapi Morning Sickness",
            summary = "Strategi praktis suami mengatasi mual muntah (emesis gravidarum) hingga deteksi tanda bahaya hiperemesis.",
            estimatedMinutes = 5,
            contentSections = listOf(
                "Mual dan muntah (morning sickness) dialami oleh lebih dari 70% ibu hamil pada trimester pertama akibat kenaikan hormon hCG dan relaksasi otot pencernaan.",
                "Trik Mengurangi Mual: Anjurkan Bunda makan dalam porsi kecil namun sering (misal tiap 2-3 jam), hindari perut kosong, konsumsi biskuit kering sebelum bangun dari tempat tidur, serta hindari makanan berlemak dan pedas.",
                "Tanda Bahaya Hiperemesis Gravidarum: Apabila Bunda muntah lebih dari 4-5 kali sehari, tidak bisa masuk makanan/cairan sama sekali selama 24 jam, berat badan turun drastis, atau urin berwarna pekat/jarang kencing, segera bawa ke faskes untuk penanganan dehidrasi."
            ),
            husbandTips = "Hindari memakai wewangian menyengat atau memasak makanan berbumbu tajam di dekat Bunda. Sediakan biskuit asin atau jahe hangat di dekat tempat tidur.",
            questions = listOf(
                QuizQuestion(
                    id = "q-t1-ms-1",
                    question = "Kondisi mual muntah kehamilan manakah yang mengharuskan suami segera membawa istri ke faskes?",
                    options = listOf(
                        "Mual ringan saat mencium aroma kopi di pagi hari",
                        "Muntah sesekali setelah makan nasi lalu merasa baikan",
                        "Tidak bisa minum cairan selama 24 jam, lemas, dan urin pekat",
                        "Hanya nafsu makan sedikit berkurang namun masih bisa minum"
                    ),
                    correctOptionIndex = 2,
                    clinicalWarningTitle = "Bahaya Hiperemesis Gravidarum",
                    clinicalExplanation = "Ketidakmampuan menahan cairan selama 24 jam disertai ketonuria dan dehidrasi berisiko membahayakan perfusi plasenta dan ginjal ibu, membutuhkan rehidrasi cairan intravena di fasilitas kesehatan.",
                    coupleSharingPrompt = "Sepakati bersama makanan atau camilan apa yang paling bisa diterima perut Bunda saat mual menyerang."
                )
            )
        ),
        LearningModule(
            id = "mod-t1-anc-awal",
            trimester = 1,
            title = "Pemeriksaan Kehamilan Awal (ANC 1) & Buku KIA",
            summary = "Langkah penting pemeriksaan antenatal terpadu pertama oleh dokter atau bidan serta kepemilikan Buku KIA.",
            estimatedMinutes = 5,
            contentSections = listOf(
                "Pemeriksaan Antenatal Care (ANC) pertama sebaiknya dilakukan sesegera mungkin saat mengetahui kehamilan atau sebelum usia 12 minggu kehamilan.",
                "Tujuan ANC Pertama: Memastikan lokasi kehamilan di dalam rahim (intrauterin), mendeteksi denyut jantung janin via USG, menentukan Hari Pertama Haid Terakhir (HPHT) untuk taksiran persalinan, serta skrining laboratorium dasar (Hb, golongan darah, rhesus, HBsAg, HIV, dan sifilis).",
                "Buku KIA (Kesehatan Ibu dan Anak): Pastikan Bunda mendapatkan Buku KIA berwarna merah muda dari faskes. Buku ini merupakan paspor kesehatan resmi yang mencatat seluruh rekam jejak tumbuh kembang janin."
            ),
            husbandTips = "Temani Bunda masuk ke ruang periksa dokter atau bidan. Jangan ragu mencatat penjelasan dokter dan simpan Buku KIA di tempat yang aman dan mudah dibawa saat kontrol.",
            questions = listOf(
                QuizQuestion(
                    id = "q-t1-anc-1",
                    question = "Mengapa suami sangat dianjurkan hadir mendampingi istri saat pemeriksaan ANC pertama?",
                    options = listOf(
                        "Hanya untuk mengurus pembayaran loket administrasi",
                        "Mengetahui riwayat kesehatan keluarga, memahami hasil USG, dan mendengar instruksi medis dokter secara langsung",
                        "Menggantikan dokter melakukan pemeriksaan fisik",
                        "Memastikan jenis kelamin janin yang belum terbentuk"
                    ),
                    correctOptionIndex = 1,
                    clinicalWarningTitle = "Kemitraan Suami dalam Layanan Kesehatan",
                    clinicalExplanation = "Kehadiran suami pada kunjungan pertama memungkinkan dokter menggali faktor risiko genetik keluarga serta memastikan suami memahami rencana suplemen dan tanda bahaya awal kehamilan.",
                    coupleSharingPrompt = "Catat daftar pertanyaan yang ingin ditanyakan berdua kepada dokter atau bidan pada kunjungan ANC berikutnya."
                )
            )
        ),
        LearningModule(
            id = "mod-t1-perkembangan-janin",
            trimester = 1,
            title = "Perkembangan Janin Trimester 1: Fondasi Kehidupan",
            summary = "Tahapan menakjubkan pembentukan sistem organ vital janin (organogenesis) dari minggu ke-1 hingga minggu ke-12.",
            estimatedMinutes = 4,
            contentSections = listOf(
                "Pada minggu ke-5 hingga ke-6, jantung janin mulai terbentuk dan berdetak dengan ritme cepat sekitar 110-160 denyut per menit, yang dapat diamati melalui USG transvaginal atau abdominal.",
                "Pada minggu ke-8 hingga ke-10, tunas tangan, jari-jemari, kelopak mata, dan struktur wajah mulai terbentuk secara proporsional. Embrio kini secara resmi disebut sebagai 'janin' (fetus).",
                "Menjelang akhir minggu ke-12, seluruh sistem organ dasar telah terbentuk dan janin berukuran sekitar 5-6 cm (sebesar buah jeruk nipis) dengan refleks gerak halus."
            ),
            husbandTips = "Mulai bangun kedekatan batin sejak trimester pertama. Menyapa calon buah hati bersama Bunda membantu menciptakan suasana rileks dan menstimulasi hormon kebahagiaan.",
            questions = listOf(
                QuizQuestion(
                    id = "q-t1-pj-1",
                    question = "Kapan denyut jantung janin biasanya pertama kali dapat dideteksi melalui pemeriksaan USG?",
                    options = listOf(
                        "Pada minggu ke-20 kehamilan",
                        "Sekitar minggu ke-6 hingga ke-7 kehamilan",
                        "Hanya saat trimester ketiga",
                        "Saat bayi sudah lahir"
                    ),
                    correctOptionIndex = 1,
                    clinicalWarningTitle = "Deteksi Aktivitas Jantung Janin",
                    clinicalExplanation = "Aktivitas denyut jantung janin (pulsasi tabung jantung primitif) mulai berdenyut sekitar 5,5 - 6 minggu kehamilan dan menjadi indikator kuat kehamilan intrauterin yang berkembang (viable).",
                    coupleSharingPrompt = "Luangkan waktu sejenak di malam hari untuk meletakkan tangan di perut Bunda dan mendoakan kesehatan calon buah hati."
                )
            )
        ),

        // ==========================================
        // TRIMESTER 2 (5 MODUL)
        // ==========================================
        LearningModule(
            id = "mod-t2-perkembangan-janin",
            trimester = 2,
            title = "Perkembangan Janin Trimester 2 & Gerakan Pertama",
            summary = "Mengenali sensasi tendangan pertama (quickening) dan perkembangan sensorik pendengaran janin.",
            estimatedMinutes = 5,
            contentSections = listOf(
                "Trimester kedua (minggu 14-27) sering disebut fase keemasan kehamilan karena keluhan mual berkurang dan energi ibu mulai pulih.",
                "Sensasi Quickening: Antara minggu ke-18 hingga ke-22, ibu mulai merasakan gerakan janin untuk pertama kalinya. Awalnya terasa seperti letupan gelembung atau kepakan sayap kupu-kupu halus di perut bawah.",
                "Pendengaran Janin: Sistem saraf pendengaran janin telah berkembang di minggu ke-20. Janin dapat mendengar suara detak jantung ibu, aliran darah, dan suara eksternal, terutama suara berfrekuensi rendah seperti suara ayah."
            ),
            husbandTips = "Ajak calon buah hati berbicara dengan mendekatkan suara ke perut Bunda. Janin mengenali pola suara ayah yang konsisten dan ini merangsang perkembangan koneksi saraf auditorik.",
            questions = listOf(
                QuizQuestion(
                    id = "q-t2-pj-1",
                    question = "Kapan ibu pada kehamilan pertama umumnya mulai merasakan gerakan janin (quickening)?",
                    options = listOf(
                        "Minggu ke-4 kehamilan",
                        "Antara minggu ke-18 hingga ke-22 kehamilan",
                        "Setelah minggu ke-38 kehamilan",
                        "Segera setelah pembuahan"
                    ),
                    correctOptionIndex = 1,
                    clinicalWarningTitle = "Pengenalan Gerakan Janin Pertama",
                    clinicalExplanation = "Pada ibu primigravida (kehamilan pertama), gerakan pertama biasanya dirasakan sekitar minggu ke-18-20 karena dinding perut belum terbiasa merasakan sensasi pergerakan janin di dalam cairan ketuban.",
                    coupleSharingPrompt = "Bagikan pengalaman saat pertama kali merasakan sentuhan gerakan janin bersama pasangan."
                )
            )
        ),
        LearningModule(
            id = "mod-t2-nutrisi-ibu",
            trimester = 2,
            title = "Nutrisi Optimal Trimester 2: Kalsium, Besi & DHA",
            summary = "Mendukung penulangan janin, pembentukan sel darah merah, pencegahan anemia, dan perkembangan otak.",
            estimatedMinutes = 5,
            contentSections = listOf(
                "Kebutuhan Kalsium (1200 mg/hari): Janin membutuhkan kalsium dalam jumlah tinggi untuk mineralisasi tulang dan benih gigi. Jika asupan kurang, kalsium akan diambil dari cadangan tulang ibu.",
                "Zat Besi & Pencegahan Anemia: Volume darah ibu meningkat hingga 50%. Tablet Tambah Darah (TTD) dengan minimal 60 mg besi elemental harus diminum setiap hari untuk mencegah anemia defisiensi besi dan berat badan lahir rendah (BBLR).",
                "Tips Minum Tablet Besi: Minum bersama air putih atau jus jeruk (vitamin C meningkatkan penyerapan). Jangan diminum bersamaan dengan teh, kopi, atau susu karena senyawa tanin dan kalsium menghambat penyerapan besi."
            ),
            husbandTips = "Sediakan buah kaya vitamin C seperti jeruk, pepaya, atau jambu biji untuk mendampingi Bunda saat meminum suplemen zat besi, dan ingatkan untuk membatasi konsumsi teh setelah makan.",
            questions = listOf(
                QuizQuestion(
                    id = "q-t2-nut-1",
                    question = "Mengapa konsumsi teh atau kopi sebaiknya dihindari saat meminum tablet tambah darah (zat besi)?",
                    options = listOf(
                        "Dapat menyebabkan mual berlebihan tanpa alasan klinis",
                        "Zat tanin dan kafein dalam teh/kopi mengikat zat besi sehingga menghambat penyerapannya di usus",
                        "Dapat membuat warna tablet berubah di dalam lambung",
                        "Menyebabkan janin lahir dengan berat badan berlebih"
                    ),
                    correctOptionIndex = 1,
                    clinicalWarningTitle = "Penyerapan Zat Besi Optimal",
                    clinicalExplanation = "Senyawa tanin dan polifenol dalam teh/kopi membentuk ikatan khelat dengan zat besi yang tidak dapat diserap oleh mukosa usus, meningkatkan risiko anemia pada kehamilan.",
                    coupleSharingPrompt = "Periksa bersama apakah stok suplemen kalsium dan tablet tambah darah Bunda masih mencukupi untuk 2 minggu ke depan."
                )
            )
        ),
        LearningModule(
            id = "mod-t2-perubahan-fisik-bengkak",
            trimester = 2,
            title = "Mengenal Perubahan Fisik & Kaki Bengkak Trimester 2",
            summary = "Pahami perbedaan pembengkakan kaki fisiologis normal vs tanda bahaya preeklamsia dan peran suami.",
            estimatedMinutes = 5,
            contentSections = listOf(
                "Pembengkakan pada kaki (edema dependen) adalah keluhan yang cukup umum terjadi pada trimester kedua dan ketiga akibat penumpukan cairan jaringan dan tekanan rahim pada pembuluh vena kava inferior.",
                "Perbedaan Bengkak Normal vs Tanda Bahaya:\n• Normal (Fisiologis): Muncul sore atau malam hari setelah berdiri lama, dan mereda setelah kaki diistirahatkan lebih tinggi dari pinggul.\n• Bahaya (Preeklamsia): Bengkak terjadi mendadak dan meluas ke jari tangan dan wajah, disertai sakit kepala berdenyut hebat, pandangan kabur, atau nyeri ulu hati.",
                "Pemantauan Tekanan Darah: Tekanan darah sistolik di atas 140 mmHg atau diastolik di atas 90 mmHg memerlukan evaluasi segera di faskes untuk skrining proteinuria."
            ),
            husbandTips = "Siapkan bantal penyangga kaki untuk Bunda saat berbaring santai, bantu memijat lembut pergelangan kaki ke arah atas, dan dampingi pemeriksaan tensi darah rutin.",
            questions = listOf(
                QuizQuestion(
                    id = "q-t2-bengkak-1",
                    question = "Kondisi pembengkakan kaki manakah yang mengindikasikan tanda bahaya preeklamsia dan butuh evaluasi medis darurat?",
                    options = listOf(
                        "Bengkak ringan di pergelangan kaki setelah seharian berbelanja",
                        "Bengkak mereda sempurna setelah bangun tidur di pagi hari",
                        "Bengkak mendadak pada wajah dan tangan disertai sakit kepala hebat serta mata berkunang-kunang",
                        "Bengkak yang hilang setelah dipijat lembut"
                    ),
                    correctOptionIndex = 2,
                    clinicalWarningTitle = "Deteksi Preeklamsia Berat",
                    clinicalExplanation = "Edema anasarka yang melibatkan wajah dan ekstremitas atas, disertai gejala serebral (sakit kepala berdenyut dan skotoma visual), merupakan tanda impending eklampsia yang membutuhkan penanganan magnesium sulfat di faskes.",
                    coupleSharingPrompt = "Simpan nomor kontak darurat bidan atau IGD rumah sakit rujukan terdekat di ponsel masing-masing."
                )
            )
        ),
        LearningModule(
            id = "mod-t2-peran-anc",
            trimester = 2,
            title = "Peran Aktif Suami dalam Pemeriksaan ANC Trimester 2",
            summary = "Pentingnya USG skrining anomali usia 20-24 minggu dan pemantauan kurva tumbuh kembang janin.",
            estimatedMinutes = 5,
            contentSections = listOf(
                "Kunjungan ANC Trimester 2: Bertujuan mengevaluasi pertumbuhan janin, tinggi fundus uteri, detak jantung janin, serta skrining komplikasi maternal seperti diabetes gestasional.",
                "USG Detail / Anomali Scan (20-24 minggu): Pemeriksaan USG khusus untuk mengevaluasi anatomi lengkap organ janin (struktur otak, 4 bilik jantung, lambung, ginjal, tulang belakang, dan insersi tali pusat).",
                "Kenaikan Berat Badan Ibu: Suami perlu memahami target kenaikan berat badan sehat (rata-rata 0,4-0,5 kg per minggu untuk BMI normal) agar nutrisi ibu seimbang tanpa kelebihan gula/lemak berlebih."
            ),
            husbandTips = "Jadwalkan USG anatomi di minggu ke-20 sampai 24. Berperanlah sebagai mitra dialog dokter dengan menanyakan posisi plasenta dan kecukupan cairan ketuban.",
            questions = listOf(
                QuizQuestion(
                    id = "q-t2-anc-1",
                    question = "Apa fokus utama pemeriksaan USG skrining anatomi pada usia kehamilan 20-24 minggu?",
                    options = listOf(
                        "Hanya untuk mengetahui warna rambut janin",
                        "Mengevaluasi kelengkapan struktur organ internal dan mendeteksi anomali kongenital sejak dini",
                        "Menentukan tanggal pasti persalinan yang tidak bisa berubah lagi",
                        "Memastikan janin sudah bisa berjalan di dalam rahim"
                    ),
                    correctOptionIndex = 1,
                    clinicalWarningTitle = "Skrining Anomali Kongenital",
                    clinicalExplanation = "Pada usia 20-24 minggu, rasio ukuran organ janin terhadap cairan ketuban optimal untuk visualisasi detail struktur anatomi jantung, sistem saraf, dan organ abdomen.",
                    coupleSharingPrompt = "Diskusikan jadwal cuti atau izin kerja suami untuk mendampingi jadwal USG penting ini."
                )
            )
        ),
        LearningModule(
            id = "mod-t2-aktivitas-dukungan",
            trimester = 2,
            title = "Aktivitas Bersama & Dukungan Suami di Trimester Bahagia",
            summary = "Membimbing jalan pagi santai, senam hamil teratur, dan mempererat bonding suami-istri.",
            estimatedMinutes = 4,
            contentSections = listOf(
                "Aktivitas Fisik yang Dianjurkan: Jalan santai 20-30 menit di pagi hari, prenatal yoga, atau berenang membantu memperkuat otot dasar panggul, memperbaiki sirkulasi, dan mengurangi keluhan sakit pinggang.",
                "Kenyamanan Tidur: Rahim yang membesar menekan pembuluh darah besar vena kava bila ibu tidur terlentang. Posisi tidur terbaik adalah miring ke kiri dengan bantal di antara kedua lutut untuk melancarkan aliran darah ke janin.",
                "Kesehatan Mental Ibu: Libatkan diri dalam obrolan harian yang menyenangkan. Suasana hati ibu yang tenang memicu pelepasan endorfin yang berdampak positif pada perkembangan sistem saraf janin."
            ),
            husbandTips = "Temani Bunda jalan pagi santai di akhir pekan. Siapkan bantal tidur khusus ibu hamil (maternity pillow) untuk menopang punggung dan perut saat tidur miring ke kiri.",
            questions = listOf(
                QuizQuestion(
                    id = "q-t2-akt-1",
                    question = "Mengapa posisi tidur miring ke sisi kiri sangat direkomendasikan pada kehamilan trimester kedua dan ketiga?",
                    options = listOf(
                        "Agar bayi tidak bergerak terlalu aktif di malam hari",
                        "Mencegah rahim menekan pembuluh darah vena kava inferior sehingga sirkulasi darah ke plasenta optimal",
                        "Membuat proses pencernaan berhenti sepenuhnya",
                        "Hanya karena preferensi kenyamanan tanpa alasan medis"
                    ),
                    correctOptionIndex = 1,
                    clinicalWarningTitle = "Posisi Sirkulasi Uteroplasenta",
                    clinicalExplanation = "Posisi miring kiri membebaskan vena kava inferior dari kompresi berat rahim, memaksimalkan aliran darah balik ke jantung ibu dan suplai oksigen ke janin.",
                    coupleSharingPrompt = "Atur posisi bantal tempat tidur malam ini agar Bunda merasa nyaman tidur miring ke kiri."
                )
            )
        ),

        // ==========================================
        // TRIMESTER 3 (5 MODUL)
        // ==========================================
        LearningModule(
            id = "mod-t3-persiapan-persalinan",
            trimester = 3,
            title = "Perencanaan & Persiapan Matang Menuju Persalinan (P4K)",
            summary = "Penerapan Program P4K: pemilihan fasilitas kesehatan rujukan, persiapan dana, dan pendonor darah siaga.",
            estimatedMinutes = 5,
            contentSections = listOf(
                "Memasuki trimester ketiga (minggu 28-40), keluarga harus menerapkan prinsip P4K (Program Perencanaan Persalinan dan Pencegahan Komplikasi).",
                "Komponen Kunci Perencanaan:\n1. Siapa penolong persalinan dan di fasilitas mana persalinan direncanakan?\n2. Moda transportasi darurat apa yang siap siaga 24 jam?\n3. Siapa anggota keluarga bergolongan darah sama yang siap menjadi pendonor darah siaga jika terjadi komplikasi perdarahan?\n4. Kesiapan dana persalinan dan keaktifan kartu BPJS Kesehatan / asuransi.",
                "Pasang stiker P4K di pintu atau jendela depan rumah sebagai penanda bagi kader dan tenaga kesehatan di lingkungan tempat tinggal."
            ),
            husbandTips = "Simpan nomor telepon ambulans, bidan, dan sopir siaga di panggilan cepat (speed dial). Pastikan kendaraan keluarga selalu memiliki bahan bakar cukup.",
            questions = listOf(
                QuizQuestion(
                    id = "q-t3-p4k-1",
                    question = "Apa fungsi utama penyiapan pendonor darah siaga dalam rencana persalinan P4K?",
                    options = listOf(
                        "Untuk formalitas administrasi rumah sakit",
                        "Tindakan preventif antisipasi jika terjadi komplikasi perdarahan pasca persalinan yang membutuhkan transfusi cepat",
                        "Mengganti darah ibu secara berkala sebelum melahirkan",
                        "Hanya diperlukan pada operasi caesar"
                    ),
                    correctOptionIndex = 1,
                    clinicalWarningTitle = "Kesiapsiagaan Hemoragi Obstetri",
                    clinicalExplanation = "Perdarahan pasca persalinan (HPP) adalah salah satu penyebab utama mortalitas maternal. Memiliki donor darah bergolongan sama yang telah teridentifikasi memangkas waktu krusial dalam situasi emergensi.",
                    coupleSharingPrompt = "Pastikan Anda dan pasangan sudah mencatat minimal 2 nama kerabat dengan golongan darah yang cocok sebagai pendonor siaga."
                )
            )
        ),
        LearningModule(
            id = "mod-t3-tanda-persalinan",
            trimester = 3,
            title = "Tanda Pasti Persalinan: Kontraksi Asli vs Palsu",
            summary = "Kenali his persalinan inpartu sesungguhnya, pelepasan lendir darah (bloody show), dan ketuban pecah.",
            estimatedMinutes = 6,
            contentSections = listOf(
                "Membedakan Kontraksi Palsu (Braxton Hicks) vs Kontraksi Asli (Inpartu):\n• Kontraksi Palsu: Irama tidak teratur, intensitas tidak meningkat, terasa di perut depan bawah, dan mereda saat ibu berjalan santai atau beristirahat.\n• Kontraksi Asli: Interval teratur, semakin lama semakin sering (misal tiap 5 menit), durasi kontraksi semakin panjang (40-60 detik), rasa nyeri menjalar dari pinggang belakang ke perut bawah, dan tidak hilang dengan istirahat.",
                "Bloody Show: Keluarnya lendir kental bercampur bercak darah kecokelatan atau kemerahan akibat penipisan dan pembukaan leher rahim (serviks).",
                "Pecah Ketuban: Keluarnya cairan bening jernih tanpa rasa mulas atau menyemprot. Segera ke faskes jika ketuban pecah untuk mencegah infeksi intrauterin."
            ),
            husbandTips = "Gunakan stopwatch atau timer aplikasi saat Bunda mulai mengeluh perut kencang. Hitung dari awal satu kontraksi sampai awal kontraksi berikutnya. Berangkat ke faskes bila pola 5-1-1 tercapai (kontraksi tiap 5 menit, durasi 1 menit, berlangsung 1 jam).",
            questions = listOf(
                QuizQuestion(
                    id = "q-t3-tp-1",
                    question = "Karakteristik utama yang membedakan kontraksi persalinan asli dengan kontraksi palsu adalah:",
                    options = listOf(
                        "Kontraksi asli akan hilang seketika saat ibu berbaring tidur",
                        "Kontraksi asli memiliki interval teratur yang semakin rapat, semakin kuat, dan durasinya semakin lama",
                        "Kontraksi asli hanya terasa sesaat di pagi hari saja",
                        "Kontraksi palsu menyebabkan pembukaan leher rahim secara cepat"
                    ),
                    correctOptionIndex = 1,
                    clinicalWarningTitle = "Fase Kemajuan Inpartu",
                    clinicalExplanation = "Kontraksi inpartu sejati didorong oleh pelepasan prostaglandin dan oksitosin endogen yang menyebabkan pemendekan serat miometrium serta pendataran dan pembukaan serviks bertahap.",
                    coupleSharingPrompt = "Latih bersama cara menggunakan stopwatch untuk menghitung jeda kontraksi persalinan."
                )
            )
        ),
        LearningModule(
            id = "mod-t3-tanda-bahaya",
            trimester = 3,
            title = "Deteksi Dini Tanda Bahaya Kehamilan Trimester 3",
            summary = "Waspadai perdarahan jalan lahir, gerakan janin berkurang drastis, dan ketuban pecah dini.",
            estimatedMinutes = 6,
            contentSections = listOf(
                "Trimester ketiga memerlukan kewaspadaan tinggi suami. Jangan menunggu jadwal kontrol jika menemukan salah satu tanda bahaya emergensi berikut:",
                "1. Perdarahan Jalan Lahir: Perdarahan merah segar baik tanpa nyeri (waspada plasenta previa) atau disertai perut kaku seperti papan (solusio plasenta).\n2. Gerakan Janin Berkurang Drastis: Janin normal bergerak minimal 10 kali dalam rentang 12 jam (kick count). Gerakan yang melemah tajam menandakan gawat janin (fetal distress).\n3. Ketuban Pecah Dini: Keluarnya cairan ketuban sebelum ada tanda inpartu.\n4. Gejala Impending Eklampsia: Sakit kepala hebat yang tidak reda dengan obat, pandangan buram, mual hebat, atau nyeri ulu hati.",
                "Tindakan Suami: Langsung bawa ibu ke Instalasi Gawat Darurat (IGD) rumah sakit PONEK atau faskes terdekat tanpa menunda waktu."
            ),
            husbandTips = "Bantu Bunda menghitung gerakan janin setiap hari setelah makan siang atau malam. Jika dalam 2 jam gerakan kurang dari 10 kali setelah ibu makan dan minum manis, segera konsultasikan ke bidan atau dokter.",
            questions = listOf(
                QuizQuestion(
                    id = "q-t3-tb-1",
                    question = "Berapa batas minimal hitungan gerakan janin (kick count) yang menandakan janin dalam kondisi sehat dalam 12 jam?",
                    options = listOf(
                        "Cukup 1-2 kali gerakan saja per hari",
                        "Minimal 10 kali gerakan jelas yang dirasakan ibu",
                        "Harus bergerak tanpa henti setiap detik",
                        "Gerakan tidak perlu dipantau jika sudah trimester 3"
                    ),
                    correctOptionIndex = 1,
                    clinicalWarningTitle = "Pemantauan Kesejahteraan Janin (Fetal Well-being)",
                    clinicalExplanation = "Penurunan gerakan janin di bawah 10 kali dalam 12 jam merupakan indikator potensial hipoksia janin kronis atau insufisiensi plasenta yang memerlukan pemeriksaan Kardiotokografi (CTG) darurat.",
                    coupleSharingPrompt = "Tentukan waktu tenang setiap hari (misal jam 8 malam) untuk fokus menghitung tendangan janin berdua."
                )
            )
        ),
        LearningModule(
            id = "mod-t3-tas-persalinan",
            trimester = 3,
            title = "Daftar Perlengkapan Tas Persalinan (Hospital Bag)",
            summary = "Menyiapkan tas bersalin ibu, bayi, dan dokumen administrasi suami sejak usia kehamilan 36 minggu.",
            estimatedMinutes = 4,
            contentSections = listOf(
                "Tas persalinan sebaiknya sudah dikemas rapi dan siap dibawa sejak usia kehamilan menginjak 36 minggu, karena persalinan aterm dapat terjadi kapan saja antara minggu ke-37 hingga ke-42.",
                "Tas Ibu: 3-4 set pakaian daster kancing depan (ramah menyusui), kain jarik, bra menyusui, celana dalam sekali pakai, pembalut nifas ukuran panjang, dan perlengkapan mandi pribadi.",
                "Tas Bayi: 3 set baju bayi newborn, popok bayi baru lahir, bedong katun lembut, sarung tangan dan kaos kaki bayi, topi bayi, dan selimut gendong untuk kepulangan.",
                "Tas Dokumen Suami: Buku KIA (wajib), KTP asli & fotokopi suami-istri, Kartu Keluarga, kartu BPJS Kesehatan / asuransi, charger ponsel, dan uang tunai secukupnya."
            ),
            husbandTips = "Letakkan tas persalinan di dekat pintu keluar kamar atau langsung di bagasi mobil keluarga agar tidak ada barang esensial yang tertinggal saat kontraksi mendadak datang.",
            questions = listOf(
                QuizQuestion(
                    id = "q-t3-bag-1",
                    question = "Kapan waktu ideal tas perlengkapan persalinan (hospital bag) sudah selesai disiapkan secara lengkap?",
                    options = listOf(
                        "Saat ketuban sudah pecah di rumah",
                        "Ketika usia kehamilan memasuki minggu ke-36",
                        "Setelah pembukaan persalinan mencapai lengkap",
                        "Hanya saat tiba di ruang bersalin rumah sakit"
                    ),
                    correctOptionIndex = 1,
                    clinicalWarningTitle = "Kesiapsiagaan Aterm (Full Term)",
                    clinicalExplanation = "Mulai minggu ke-37, kehamilan dikategorikan cukup bulan (aterm). Persiapan tas di minggu ke-36 mencegah kepanikan dan memastikan dokumen penting tidak tercecer saat inpartu dimulai spontan.",
                    coupleSharingPrompt = "Cocokkan daftar barang tas persalinan bersama pasangan malam ini."
                )
            )
        ),
        LearningModule(
            id = "mod-t3-pendamping-persalinan",
            trimester = 3,
            title = "Peran Suami Siaga di Ruang Bersalin",
            summary = "Teknik counterpressure untuk meredakan nyeri punggung sakrum, bimbingan napas, dan afirmasi positif.",
            estimatedMinutes = 5,
            contentSections = listOf(
                "Kehadiran suami di ruang bersalin terbukti secara klinis dapat memperpendek durasi persalinan dan mengurangi kebutuhan obat penahan nyeri.",
                "Teknik Counterpressure: Saat kontraksi datang, letakkan pangkal telapak tangan Anda di bagian tulang ekor (sakrum) Bunda dan berikan tekanan mantap ke arah dalam. Tekanan ini mengimbangi tekanan kepala bayi pada panggul ibu dan meredakan nyeri tajam.",
                "Bimbingan Napas: Ingatkan Bunda untuk tidak menahan napas. Pimpin ritme napas panjang: tarik melalui hidung dan hembuskan perlahan melalui mulut secara relaks.",
                "Dukungan Afirmasi: Katakan kalimat penguatan seperti 'Bunda luar biasa', 'Setiap kontraksi membawa kita semakin dekat dengan buah hati kita'. Hindari panik atau mengeluh lelah di depan istri."
            ),
            husbandTips = "Siapkan air minum dengan sedotan agar Bunda dapat minum dengan mudah di antara jeda kontraksi, dan siapkan handuk kecil dingin untuk menyeka keringat di dahi Bunda.",
            questions = listOf(
                QuizQuestion(
                    id = "q-t3-pp-1",
                    question = "Bagaimana cara melakukan teknik counterpressure yang tepat untuk membantu meredakan nyeri kontraksi persalinan istri?",
                    options = listOf(
                        "Menekan perut depan istri sekuat tenaga",
                        "Memberikan tekanan mantap dengan pangkal telapak tangan pada area tulang belakang sakrum bawah saat kontraksi datang",
                        "Meminta istri menahan napas sepanjang waktu",
                        "Menepuk-nepuk pundak istri tanpa tekanan"
                    ),
                    correctOptionIndex = 1,
                    clinicalWarningTitle = "Manajemen Nyeri Non-Farmakologis",
                    clinicalExplanation = "Counterpressure pada area lumbosakral merangsang serabut saraf sensorik berdiameter besar (teori Gate Control), menutup gerbang transmisi sinyal nyeri viseral kontraksi ke sistem saraf pusat.",
                    coupleSharingPrompt = "Latih teknik pijatan counterpressure sakrum bersama Bunda sebelum hari persalinan tiba."
                )
            )
        ),

        // ==========================================
        // PASCA SALIN / POSTPARTUM (5 MODUL)
        // ==========================================
        LearningModule(
            id = "mod-t4-pemulihan-ibu",
            trimester = 4,
            title = "Pemulihan Fisik Ibu pada Masa Nifas (42 Hari)",
            summary = "Memantau lokia, perawatan luka perineum atau operasi caesar, serta tanda bahaya infeksi nifas.",
            estimatedMinutes = 5,
            contentSections = listOf(
                "Masa nifas (puerperium) berlangsung selama 6 minggu (42 hari) pasca persalinan, di mana organ reproduksi ibu mengalami proses involusi kembali ke ukuran semula.",
                "Tahapan Pengeluaran Lokia (Darah Nifas):\n• Lokia Rubra (hari 1-3): Berwarna merah segar berisi darah dan sisa desidua.\n• Lokia Serosa (hari 4-9): Berwarna kecokelatan/kuning kecokelatan.\n• Lokia Alba (hari 10-14+): Berwarna putih kekuningan bening.",
                "Tanda Bahaya Nifas yang Harus Diwaspadai: Perdarahan deras membasahi lebih dari 2 pembalut dalam 1 jam, lokia berbau busuk menyengat, demam menggigil di atas 38°C, atau luka jahitan bengkak memerah dan bernanah."
            ),
            husbandTips = "Pastikan Bunda mengonsumsi makanan tinggi protein (ikan gabus, telur, daging tanpa lemak) dan vitamin C untuk mempercepat penyembuhan luka jahitan, serta bantu ingatkan jadwal kontrol nifas ke bidan/dokter.",
            questions = listOf(
                QuizQuestion(
                    id = "q-t4-pi-1",
                    question = "Gejala nifas manakah yang merupakan tanda bahaya infeksi dan harus segera diperiksakan ke dokter?",
                    options = listOf(
                        "Lokia berwarna merah kecokelatan tanpa bau menusuk pada hari ke-5",
                        "Pengeluaran darah berbau busuk menyengat disertai demam tinggi menggigil di atas 38°C",
                        "Rasa sedikit pegal di area panggul saat duduk",
                        "Merasa haus setelah selesai menyusui bayi"
                    ),
                    correctOptionIndex = 1,
                    clinicalWarningTitle = "Pencegahan Sepsis Puerperalis",
                    clinicalExplanation = "Lokia berbau busuk disertai febris merupakan tanda endometritis atau infeksi saluran genital nifas (sepsis puerperalis) yang memerlukan terapi antibiotika spektrum luas segera.",
                    coupleSharingPrompt = "Sepakati jadwal kontrol nifas dan imunisasi perdana bayi bersama bidan atau dokter keluarga."
                )
            )
        ),
        LearningModule(
            id = "mod-t4-dukungan-nifas",
            trimester = 4,
            title = "Dukungan Suami: Membagi Peran Domestik Pasca Melahirkan",
            summary = "Mengambil alih pekerjaan rumah tangga dan memberi kesempatan ibu tidur cukup untuk regenerasi sel tubuh.",
            estimatedMinutes = 4,
            contentSections = listOf(
                "Kelelahan ekstrem akibat kurang tidur adalah musuh utama pemulihan fisik ibu dan pemicu utama stres yang menghambat aliran ASI.",
                "Peran Nyata Suami: Suami bukan sekadar 'membantu', melainkan berbagi tanggung jawab sebagai tim orang tua yang setara.",
                "Strategi Pembagian Tugas: Ambil alih urusan mencuci pakaian bayi, memasak atau membeli makanan bergizi, menyapu, mengurus administrasi akta kelahiran, dan membatasi kunjungan tamu yang berlebihan di minggu-minggu awal agar Bunda memiliki waktu istirahat tenang."
            ),
            husbandTips = "Saat bayi tertidur di siang hari, dorong Bunda untuk ikut beristirahat tidur. Jaga ketenangan rumah dan gantikan tugas menggendong bayi saat Bunda butuh waktu mandi santai atau tidur.",
            questions = listOf(
                QuizQuestion(
                    id = "q-t4-dn-1",
                    question = "Mengapa istirahat dan tidur yang cukup sangat krusial bagi ibu nifas?",
                    options = listOf(
                        "Hanya agar ibu tidak mengeluh lelah",
                        "Mendukung pemulihan jaringan sel tubuh, menjaga imunitas, dan melancarkan hormon prolaktin & oksitosin untuk produksi ASI",
                        "Agar ibu tidak perlu menyusui bayinya",
                        "Membuat berat badan ibu langsung kembali ke sebelum hamil"
                    ),
                    correctOptionIndex = 1,
                    clinicalWarningTitle = "Fisiologi Laktasi & Pemulihan Seluler",
                    clinicalExplanation = "Stres fisik dan kelelahan kronis meningkatkan hormon kortisol yang menghambat pelepasan hormon oksitosin, mengganggu refleks let-down ASI dan memperlambat involusi uteri.",
                    coupleSharingPrompt = "Diskusikan pembagian tugas malam hari (seperti menyendawakan bayi atau mengganti popok) agar Bunda tidak terbangun sendirian."
                )
            )
        ),
        LearningModule(
            id = "mod-t4-dukungan-asi",
            trimester = 4,
            title = "Dukungan Penuh ASI Eksklusif & Pijat Oksitosin",
            summary = "Peran hormon oksitosin, teknik pelekatan bayi yang benar, dan panduan praktis pijat oksitosin oleh suami.",
            estimatedMinutes = 6,
            contentSections = listOf(
                "Keberhasilan ASI Eksklusif selama 6 bulan pertama sangat dipengaruhi oleh dukungan suami sebagai 'Ayah ASI'.",
                "Fisiologi ASI:\n• Hormon Prolaktin: Menghasilkan ASI di dalam kantung kelenjar susu, distimulasi oleh hisapan bayi.\n• Hormon Oksitosin (Love Hormone): Memeras kantung kelenjar agar ASI mengalir keluar (Let-Down Reflex). Hormon ini sangat peka terhadap suasana hati ibu yang tenang, bahagia, dan merasa disayangi.",
                "Panduan Pijat Oksitosin Suami: Ibu duduk bersandar ke depan dengan nyaman. Suami menggunakan kedua ibu jari mengepal, memijat memutar di kedua sisi tulang belakang (jarak 2-3 cm dari tulang tengah) dari tengkuk leher turun hingga batas tali bra selama 5-10 menit.",
                "Pelekatan yang Benar: Seluruh puting dan sebagian besar areola bawah masuk ke mulut bayi, bibir bayi terlipat keluar (dower), dan dagu bayi menempel erat pada payudara ibu."
            ),
            husbandTips = "Siapkan segelas air minum hangat dan camilan bergizi setiap kali Bunda mulai menyusui. Lakukan pijat oksitosin lembut di malam hari saat produksi ASI terasa kurang lancar.",
            questions = listOf(
                QuizQuestion(
                    id = "q-t4-asi-1",
                    question = "Faktor apakah yang paling efektif memicu pelepasan hormon oksitosin untuk melancarkan aliran ASI ibu?",
                    options = listOf(
                        "Memaksa ibu minum jamu pahit dalam jumlah banyak",
                        "Suasana hati ibu yang merasa aman, tenang, bahagia, serta mendapat pijatan relaksasi oksitosin dari suami",
                        "Memberikan susu formula selingan tanpa indikasi medis",
                        "Membiarkan ibu menyusui sendirian di ruangan tertutup"
                    ),
                    correctOptionIndex = 1,
                    clinicalWarningTitle = "Refleks Let-Down Oksitosin",
                    clinicalExplanation = "Oksitosin adalah hormon yang dipicu oleh stimulasi emosi positif dan sentuhan kasih sayang. Kecemasan atau rasa sakit dapat memblokir refleks ejeksi ASI secara mendadak.",
                    coupleSharingPrompt = "Praktikkan pijat oksitosin selama 5 menit malam ini untuk membantu Bunda lebih rileks."
                )
            )
        ),
        LearningModule(
            id = "mod-t4-perawatan-bayi",
            trimester = 4,
            title = "Keterampilan Dasar Suami: Merawat Bayi Baru Lahir",
            summary = "Panduan aman menyangga leher bayi, mengganti popok, merawat tali pusat terbuka, dan teknik menenangkan bayi.",
            estimatedMinutes = 5,
            contentSections = listOf(
                "Menjadi ayah baru membutuhkan keterampilan praktis yang diasah melalui latihan langsung tanpa ragu-ragu.",
                "Prinsip Memegang Bayi: Otot leher bayi baru lahir belum kuat menopang kepala. Selalu sangga bagian belakang kepala dan leher bayi dengan telapak tangan atau lekukan siku saat menggendong.",
                "Perawatan Tali Pusat: Berdasarkan rekomendasi Kemenkes & WHO, tali pusat harus dirawat secara BERSIH dan KERING. Jangan membubuhi alkohol, betadine, atau ramuan apapun. Cukup bungkus longgar dengan kasa kering atau biarkan terbuka di atas garis popok.",
                "Menyendawakan Bayi (Burping): Setelah menyusu, gendong bayi dengan posisi dagu di bahu Anda dan tepuk punggungnya lembut untuk mengeluarkan udara lambung agar tidak gumoh."
            ),
            husbandTips = "Ambil bagian dalam memandikan bayi di pagi hari atau memakaikan popok baru. Sentuhan kulit ke kulit (skin-to-skin contact) antara ayah dan bayi memperkuat bonding dan menstabilkan suhu tubuh bayi.",
            questions = listOf(
                QuizQuestion(
                    id = "q-t4-pb-1",
                    question = "Bagaimana cara perawatan tali pusat bayi baru lahir yang benar menurut standar medis saat ini?",
                    options = listOf(
                        "Diberikan serbuk kunyit atau ramuan tradisional agar cepat lepas",
                        "Diolesi alkohol 70% dan ditutup plester sangat rapat",
                        "Dibersihkan dengan air matang jika kotor, lalu dikeringkan dan dibiarkan bersih tanpa obat apapun",
                        "Diberikan bedak bayi setiap habis mandi"
                    ),
                    correctOptionIndex = 2,
                    clinicalWarningTitle = "Standar Perawatan Tali Pusat Kering",
                    clinicalExplanation = "Perawatan tali pusat terbuka dan kering (dry cord care) terbukti klinis mempercepat pelepasan tali pusat dan meminimalkan kolonisasi bakteri anaerob penyebab tetanus neonatorum atau omfalitis.",
                    coupleSharingPrompt = "Bagi jadwal harian memandikan bayi dan mengganti popok agar ayah semakin terampil dan percaya diri."
                )
            )
        ),
        LearningModule(
            id = "mod-t4-emosi-postpartum",
            trimester = 4,
            title = "Mengenali Baby Blues vs Postpartum Depression (PPD)",
            summary = "Deteksi dini perubahan suasana hati pasca salin, pencegahan depresi, dan kapan harus mencari bantuan profesional.",
            estimatedMinutes = 5,
            contentSections = listOf(
                "Penurunan drastis hormon estrogen dan progesteron setelah plasenta lahir memicu perubahan kimiawi otak yang memengaruhi kestabilan emosi ibu baru.",
                "Baby Blues (Normal & Sementara):\n• Dialami hingga 80% ibu baru pada hari ke-3 sampai ke-10 pasca salin.\n• Gejala: Mudah menangis tanpa sebab jelas, cemas, mudah tersinggung, namun ibu masih bisa merawat bayinya dan gejala mereda sendiri dalam 1-2 minggu dengan dukungan keluarga.",
                "Postpartum Depression (PPD - Butuh Bantuan Medis):\n• Gejala berlangsung lebih dari 2 minggu dengan intensitas berat.\n• Gejala: Merasa putus asa mendalam, rasa tidak mampu merawat bayi, tidak merasakan ikatan cinta pada bayi, serangan panik berat, atau pikiran melukai diri sendiri/bayi.",
                "Peran Suami: Suami adalah jaring pengaman utama. Jangan pernah meremehkan perasaan istri dengan kata-kata 'kamu berlebihan'. Dengarkan dengan empati dan segera bawa ke psikolog atau psikiater jika ada tanda PPD."
            ),
            husbandTips = "Peluk Bunda setiap hari, tanyakan 'Apa yang bisa kubantu hari ini?', dan pastikan Bunda merasa didengar dan dihargai atas perjuangannya melahirkan buah hati.",
            questions = listOf(
                QuizQuestion(
                    id = "q-t4-ep-1",
                    question = "Kapan keluhan perubahan emosional pasca salin harus dicurigai sebagai Postpartum Depression (PPD) yang membutuhkan bantuan profesional?",
                    options = listOf(
                        "Bila ibu merasa menangis haru sesaat setelah bayi lahir",
                        "Bila perasaan sedih, putus asa, dan ketidakmampuan merawat bayi berlangsung lebih dari 2 minggu tanpa henti",
                        "Hanya jika ibu menolak makan sayuran",
                        "Bila ibu meminta suami menggantikan popok bayi di malam hari"
                    ),
                    correctOptionIndex = 1,
                    clinicalWarningTitle = "Deteksi Dini Depresi Pasca Salin",
                    clinicalExplanation = "Jika gejala afektif bertahan melebihi 14 hari post partum, kondisi telah melampaui fase adaptasi transien baby blues dan memenuhi kriteria klinis depresi pasca salin yang memerlukan psikoterapi atau intervensi medis.",
                    coupleSharingPrompt = "Sepakati bahwa suami akan menjadi pendengar yang aman kapanpun Bunda merasa lelah atau kewalahan."
                )
            )
        )
    )

    init {
        // Seed or sync modules into database safely
        scope.launch {
            try {
                val entities = staticModules.map {
                    LearningModuleEntity(
                        id = it.id,
                        trimester = it.trimester,
                        title = it.title,
                        summary = it.summary,
                        estimatedMinutes = it.estimatedMinutes,
                        contentBody = it.contentSections.joinToString("\n\n"),
                        husbandTips = it.husbandTips,
                        isRead = it.isRead,
                        readingStatus = it.readingStatus.name,
                        lastReadAt = it.lastReadAt
                    )
                }
                learningDao.insertModules(entities)
            } catch (e: Throwable) {
                Log.e("LearningRepository", "Error seeding learning modules: ${e.message}", e)
            }
        }
    }

    override fun getModules(): Flow<List<LearningModule>> {
        return combine(
            learningDao.getAllModules(),
            quizResultDao.getAllQuizResults()
        ) { entities, quizResults ->
            val entityMap = entities.associateBy { it.id }
            val latestQuizMap = quizResults.groupBy { it.moduleId }
                .mapValues { entry -> entry.value.maxByOrNull { it.completedAt } }

            staticModules.map { staticMod ->
                val entity = entityMap[staticMod.id]
                val latestQuiz = latestQuizMap[staticMod.id]

                val readingStatus = when (entity?.readingStatus) {
                    ModuleReadingStatus.COMPLETED.name -> ModuleReadingStatus.COMPLETED
                    ModuleReadingStatus.READING.name -> ModuleReadingStatus.READING
                    else -> if (entity?.isRead == true) ModuleReadingStatus.COMPLETED else ModuleReadingStatus.NOT_STARTED
                }

                staticMod.copy(
                    isRead = readingStatus == ModuleReadingStatus.COMPLETED,
                    readingStatus = readingStatus,
                    lastReadAt = entity?.lastReadAt,
                    latestScore = latestQuiz?.score,
                    isQuizPassed = latestQuiz?.isPassed
                )
            }
        }
    }

    override fun getModuleById(id: String): Flow<LearningModule?> = flow {
        val static = staticModules.find { it.id == id }
        emit(static)
    }

    override suspend fun updateReadingStatus(id: String, status: ModuleReadingStatus) {
        withContext(Dispatchers.IO) {
            learningDao.updateReadingStatus(id, status.name, System.currentTimeMillis())
        }
    }

    override suspend fun markModuleAsRead(id: String) {
        withContext(Dispatchers.IO) {
            learningDao.markAsRead(id, System.currentTimeMillis())
        }
    }

    override suspend fun saveQuizResult(result: QuizResult) {
        withContext(Dispatchers.IO) {
            val entity = QuizResultEntity.fromDomain(result)
            quizResultDao.insertQuizResult(entity)
            // Also update module reading status as completed when quiz is done
            learningDao.markAsRead(result.moduleId, System.currentTimeMillis())
        }
    }

    override fun getQuizResults(): Flow<List<QuizResult>> {
        return quizResultDao.getAllQuizResults().map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getQuizResultsForModule(moduleId: String): Flow<List<QuizResult>> {
        return quizResultDao.getQuizResultsByModule(moduleId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getLatestQuizResult(): Flow<QuizResult?> {
        return quizResultDao.getLatestQuizResult().map { it?.toDomain() }
    }

    override fun getPregnancyInfo(coupleId: String?): Flow<PregnancyInfo> {
        val flow = if (coupleId.isNullOrBlank()) {
            pregnancyProfileDao.getLatestProfile()
        } else {
            pregnancyProfileDao.getProfile(coupleId)
        }
        return flow.map { entity ->
            if (entity != null && entity.hphtMillis > 0) {
                PregnancyInfo.calculateFromHpht(entity.hphtMillis)
            } else {
                PregnancyInfo(hasPregnancyData = false)
            }
        }
    }

    override suspend fun saveHpht(coupleId: String, hphtMillis: Long) {
        withContext(Dispatchers.IO) {
            val id = coupleId.ifBlank { "default_couple" }
            pregnancyProfileDao.insertOrUpdateProfile(
                PregnancyProfileEntity(
                    coupleId = id,
                    hphtMillis = hphtMillis,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }
}
