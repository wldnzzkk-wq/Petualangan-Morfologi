package com.example.data

import com.example.model.MorphologyQuestion

object MorphologyQuestions {
    val all: List<MorphologyQuestion> = listOf(
        MorphologyQuestion(
            id = 1,
            title = "Tantangan 1 — Mengenal Morfologi",
            topic = "Pengertian Morfologi",
            question = "Apa yang dimaksud dengan morfologi dalam ilmu bahasa?",
            options = listOf(
                "Ilmu yang mempelajari bunyi bahasa.",
                "Ilmu yang mempelajari pembentukan kata dan struktur kata.",
                "Ilmu yang mempelajari susunan kalimat.",
                "Ilmu yang mempelajari makna suatu paragraf."
            ),
            correctIndex = 1,
            explanation = "Morfologi merupakan cabang linguistik yang mempelajari struktur internal kata dan proses pembentukan kata."
        ),
        MorphologyQuestion(
            id = 2,
            title = "Tantangan 2 — Mengenal Morfem",
            topic = "Pengertian Morfem",
            question = "Satuan bahasa terkecil yang memiliki makna atau fungsi gramatikal disebut ...",
            options = listOf(
                "Fonem.",
                "Morfem.",
                "Kalimat.",
                "Paragraf."
            ),
            correctIndex = 1,
            explanation = "Morfem merupakan satuan gramatikal terkecil yang memiliki makna atau fungsi tertentu dalam pembentukan kata."
        ),
        MorphologyQuestion(
            id = 3,
            title = "Tantangan 3 — Morfem Bebas",
            topic = "Morfem Bebas & Terikat",
            question = "Manakah contoh morfem bebas?",
            options = listOf(
                "ber-",
                "me-",
                "rumah",
                "-kan"
            ),
            correctIndex = 2,
            explanation = "Morfem bebas seperti “rumah” dapat berdiri sendiri sebagai kata utuh, sedangkan morfem terikat (ber-, me-, -kan) harus melekat pada bentuk lain."
        ),
        MorphologyQuestion(
            id = 4,
            title = "Tantangan 4 — Afiksasi",
            topic = "Proses Afiksasi",
            question = "Proses pembentukan kata dengan menambahkan imbuhan pada bentuk dasar disebut ...",
            options = listOf(
                "Reduplikasi.",
                "Komposisi.",
                "Afiksasi.",
                "Abreviasi."
            ),
            correctIndex = 2,
            explanation = "Afiksasi adalah proses pembentukan kata melalui penambahan afiks atau imbuhan pada bentuk dasar."
        ),
        MorphologyQuestion(
            id = 5,
            title = "Tantangan 5 — Prefiks",
            topic = "Prefiks (Awalan)",
            question = "Kata “bermain” terbentuk melalui penambahan imbuhan ...",
            options = listOf(
                "Akhiran.",
                "Awalan.",
                "Sisipan.",
                "Pengulangan."
            ),
            correctIndex = 1,
            explanation = "Kata “bermain” terbentuk dari bentuk dasar “main” yang mendapat prefiks atau awalan ber-."
        ),
        MorphologyQuestion(
            id = 6,
            title = "Tantangan 6 — Sufiks",
            topic = "Sufiks (Akhiran)",
            question = "Imbuhan yang diletakkan pada akhir kata disebut ...",
            options = listOf(
                "Prefiks.",
                "Infiks.",
                "Sufiks.",
                "Konfiks."
            ),
            correctIndex = 2,
            explanation = "Sufiks merupakan imbuhan yang diletakkan di akhir bentuk dasar, misalnya akhiran -kan pada kata “bacakan” atau -an pada kata “makanan”."
        ),
        MorphologyQuestion(
            id = 7,
            title = "Tantangan 7 — Infiks",
            topic = "Infiks (Sisipan)",
            question = "Manakah contoh kata yang menggunakan sisipan atau infiks?",
            options = listOf(
                "Gemetar.",
                "Berjalan.",
                "Makanan.",
                "Rumah-rumah."
            ),
            correctIndex = 0,
            explanation = "Kata “gemetar” terbentuk dari bentuk dasar “getar” yang mendapatkan sisipan (infiks) -em- di tengah kata."
        ),
        MorphologyQuestion(
            id = 8,
            title = "Tantangan 8 — Reduplikasi",
            topic = "Reduplikasi (Pengulangan)",
            question = "Kata “rumah-rumah” terbentuk melalui proses ...",
            options = listOf(
                "Afiksasi.",
                "Komposisi.",
                "Reduplikasi.",
                "Abreviasi."
            ),
            correctIndex = 2,
            explanation = "Reduplikasi merupakan proses pengulangan bentuk dasar, baik utuh maupun sebagian, seperti kata “rumah” menjadi “rumah-rumah”."
        ),
        MorphologyQuestion(
            id = 9,
            title = "Tantangan 9 — Komposisi",
            topic = "Komposisi (Pemajemukan)",
            question = "Gabungan dua kata atau lebih yang membentuk makna baru disebut ...",
            options = listOf(
                "Komposisi.",
                "Afiksasi.",
                "Reduplikasi.",
                "Infleksi."
            ),
            correctIndex = 0,
            explanation = "Komposisi atau pemajemukan merupakan proses menggabungkan dua bentuk dasar atau lebih untuk membentuk satuan makna baru, misalnya “rumah sakit”."
        ),
        MorphologyQuestion(
            id = 10,
            title = "Tantangan 10 — Abreviasi",
            topic = "Abreviasi (Pemendekan)",
            question = "Kata “UNNES” merupakan contoh pembentukan kata melalui proses ...",
            options = listOf(
                "Reduplikasi.",
                "Afiksasi.",
                "Abreviasi.",
                "Komposisi."
            ),
            correctIndex = 2,
            explanation = "Abreviasi merupakan proses pemendekan kata atau gabungan kata. “UNNES” adalah singkatan/akronim dari Universitas Negeri Semarang."
        )
    )

    val instructionsList: List<String> = listOf(
        "Pemain akan menjelajahi Negeri Morfologi melalui satu jalur petualangan.",
        "Terdapat 10 titik tantangan yang harus diselesaikan.",
        "Setiap tantangan berisi pertanyaan tentang pembentukan kata dan morfem.",
        "Pilih jawaban yang dianggap benar.",
        "Jawaban benar akan menambah skor (+10 poin).",
        "Jawaban salah akan mengurangi satu nyawa.",
        "Pemain memiliki 3 nyawa.",
        "Jika seluruh nyawa habis, permainan berakhir.",
        "Selesaikan seluruh tantangan untuk mencapai Kastel Morfologi."
    )

    val aboutTopics: List<String> = listOf(
        "Morfologi",
        "Morfem",
        "Afiksasi",
        "Reduplikasi",
        "Komposisi",
        "Abreviasi"
    )
}
