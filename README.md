# Nangor Blast

**Tugas Besar IF2010 Pemrograman Berorientasi Objek 2026 · Kelompok K1-G · Map A — Green Garden**

Nangor Blast adalah permainan Java untuk satu pemain yang berjalan di terminal. Pemain mengendalikan Deeper di peta Green Garden berukuran 14 × 10 tile. Tujuan permainan sesuai spesifikasi v1.2 adalah mengalahkan lima Normal Enemy dan bos Draco, lalu mencapai pintu keluar sebelum nyawa atau waktu habis.

[Cara menjalankan](#cara-kompilasi-dan-menjalankan) · [Kontrol dan demo](#kontrol-cli) · [Status fitur](#status-fitur) · [Pembagian tugas](#pembagian-tugas) · [Pengujian](#pengujian)

## Cara kompilasi dan menjalankan

Siapkan **JDK 17 atau lebih baru**, **Apache Maven**, dan terminal interaktif. Maven memasang Lanterna 3.1.2 dari dependensi di `pom.xml` saat build. Koneksi internet diperlukan jika dependensinya belum tersimpan di cache Maven.

Untuk menilai versi utama, gunakan branch `main` atau checkout commit yang dicantumkan pada release. Buka terminal di root proyek yang berisi `pom.xml` dan folder `config/`. Di Windows, gunakan Ubuntu WSL untuk menjalankan CLI dan pastikan Java serta Maven tersedia di dalam WSL.

```bash
java -version
mvn -version
mvn compile
mvn exec:java
```

Kompilasi dan jalankan dalam satu langkah dengan `mvn compile exec:java`. Jika memakai GNU Make, jalankan `make -f MakeFile build` untuk kompilasi atau `make -f MakeFile run` untuk menjalankan game.

### Bonus GUI Swing

CLI berjalan secara default. Untuk membuka GUI Swing dari `main`, jalankan perintah berikut dari terminal dengan akses desktop.

```bash
mvn compile exec:java "-Dexec.args=--gui"
```

GUI menyediakan menu, peta pixel art, HUD, pause, dan restart. Pemasangan bom, ledakan, dan WIN belum aktif pada snapshot ini.

## Kontrol CLI

Tekan tombol langsung di terminal game. Perintah tidak perlu diakhiri Enter.

| Layar | Tombol | Aksi |
| --- | --- | --- |
| Menu utama | `1`, `2`, `3` | Mulai game, tampilkan **How to Play**, atau keluar. Pada snapshot `main` ini, bantuan dan pilihan menu tampil dalam satu layar. |
| Bermain | `W` / `A` / `S` / `D` | Atas / kiri / bawah / kanan. |
| Bermain | `1` / `2` / `3` | Pilih Normal / Pumped / Remote Bomb. Remote perlu dibuka dengan Remote Detonator. |
| Bermain | `B` / `Q` | Kontrol pemasangan bom / detonasi Remote. Pada snapshot `main` ini, keduanya menampilkan pesan bahwa aksi belum tersedia. |
| Bermain | `P` atau `Esc` | Jeda permainan. |
| Dijeda | `P` atau `Esc`, `R`, `M` | Lanjutkan, ulang sesi, atau kembali ke menu utama. |
| Layar hasil | `M` atau `Esc` | Kembali ke menu utama. |

**Demo singkat untuk penilaian.** Tekan `1` untuk memulai. Dari spawn, coba `W` untuk melihat pemain tertahan dinding. Tekan `3` untuk melihat Remote masih terkunci, lalu `D` untuk mengambil item `r` dan `3` untuk memilih Remote. HUD menampilkan jenis bom yang dipilih. Tekan `P` untuk menjeda timer, lalu `R` untuk memulai ulang. Setelah restart, timer kembali ke 300 detik dan Remote terkunci kembali. Untuk keluar, tekan `P`, `M`, lalu `3`.

## Green Garden

File peta yang dimuat adalah [`config/greeen_garden.txt`](config/greeen_garden.txt). Simbol pada file peta terdiri dari `#` (dinding permanen), `D` (Destructible Block), `R` (Reinforced Block), `.` (lantai), `P` (spawn pemain), `E` (spawn Normal Enemy), `B` (spawn Draco), dan `X` (pintu keluar). Reinforced Block hanya dapat dihancurkan oleh Pumped Bomb. Item `r` yang terlihat di game adalah Remote Detonator.

Pemain mulai dengan 3 nyawa, kapasitas 1 bom, dan jangkauan 1 tile. Batas upgrade adalah 5 nyawa, 3 bom aktif, jangkauan 5 tile, dan kecepatan 2× kecepatan awal. Saat menerima damage melalui model, pemain yang masih punya nyawa kembali ke spawn atau tile kosong terdekat dengan kekebalan selama 1,5 detik.

Aturan target penilaian untuk skor adalah 100 per Normal Enemy, 500 untuk Draco, serta bonus khusus WIN sebesar 100 per nyawa tersisa dan 10 per detik tersisa. Sesi berakhir LOSE jika waktu atau nyawa habis. Status penerapan skor dan WIN tercantum di bawah.

## Status fitur

Tabel ini mengikuti kode `main` pada snapshot **`bf3013b`**. Perubahan yang masih berada di branch lain dicatat terpisah.

| ID | Fitur | Status pada `main` |
| --- | --- | --- |
| F00 | Inisialisasi permainan | **Sebagian.** Peta dimuat dan divalidasi, pemain dibuat, dan timer mulai dari 300 detik. Sesi belum membuat lima Normal Enemy dan Draco dari titik spawn peta. |
| F01 | Player | **Sebagian.** Gerak, collision, atribut awal, batas upgrade, pilihan bom, damage pada model, dan respawn tersedia. Damage dari ledakan dan musuh belum tersambung ke sesi biasa. |
| F02 | Bomb | **Sebagian.** Jenis bom, pemilihan di HUD, penguncian Remote, dan penghitung slot pemain tersedia. Pemasangan, fuse, dan detonasi lewat keyboard belum tersambung. |
| F03 | Explosion | **Belum berjalan.** Kelas ledakan tersedia sebagai kerangka. Area ledakan, chain reaction, dan penerapan damage dalam sesi belum aktif. |
| F04 | Block | **Sebagian.** Tiga tipe blok tampil dan menghalangi gerak. `Game.hitBlock()` menerapkan aturan penghancuran dan menghapus blok, tetapi belum dipanggil oleh ledakan dalam permainan. |
| F05 | Enemy | **Sebagian.** Model Normal Enemy dan Draco tersedia. Spawn sesi, patroli/chase yang aktif, dan serangan Draco belum berjalan. |
| F06 | Power-Up | **Sebagian.** Lima efek Power-Up tersedia. Pickup dan reset Remote Detonator berjalan di CLI. Jalur penghancuran blok mendukung satu roll drop 30% per Destructible Block dan sudah diuji lewat pemanggilan langsung. Drop dari ledakan masih menunggu F03. |
| F07 | Map | **Berjalan.** Green Garden 14 × 10 dimuat dari file. Validasi memeriksa simbol, ukuran, jumlah spawn dan exit, serta jalur potensial ke bos dan exit dengan memperhitungkan blok yang dapat dihancurkan. |
| F08 | Score | **Sebagian.** HUD dan layar hasil punya tampilan skor. Poin dari kekalahan musuh dan bonus WIN belum aktif. |
| F09 | Game Flow | **Sebagian.** Menu, input real-time, pause/resume, restart, timer, dan LOSE tersedia. WIN serta loop update bom dan musuh belum aktif. |
| B01 | GUI | **Berjalan untuk alur yang tersedia.** GUI Swing opsional bisa dibuka dari `main` dengan argumen `--gui`. |

### Pekerjaan di luar `main`

- **F09 — [PR #9](https://github.com/satepadanh/Nangor-Blast/pull/9).** Pembacaan keyboard CLI berjalan di thread terpisah. How to Play punya layar sendiri dan `Esc` mengembalikan pemain ke menu. PR masih terbuka pada saat dokumentasi ini dibuat.
- **B01 — [branch `kafka-swing-gui`](https://github.com/satepadanh/Nangor-Blast/tree/kafka-swing-gui).** Branch ini menambahkan sprite pemain yang menghadap kiri atau kanan saat bergerak. Perubahan arah sprite belum masuk ke snapshot `main` ini.

## Pembagian tugas

Nama, NIM, dan tanggung jawab berikut mengikuti [PDF Pembagian Tugas Anggota K1-G](docs/K1_G_PembagianTugas.pdf).

| Nama | NIM | Fitur dan tanggung jawab |
| --- | --- | --- |
| Muhammad Kafka Ghaisan Yusuf | 18225107 | F01 Player, input pada F09 Game Flow, dan F06 Power-Up. |
| Azka Fathiyya Haryadi | 18225041 | F05 Enemy dan User Interface pada F08 Score serta F09 Game Flow. |
| Lana Dzakira Cahyadi | 18225099 | Core, Utils, dan Main untuk F00 Inisialisasi Permainan serta F09 Game Flow. |
| Tirta Wening Putri Harsono | 18225095 | F02 Bomb, F03 Explosion, F04 Block, dan F07 Map. |

## Pengujian

Jalankan perintah berikut dari root proyek di Ubuntu WSL, Linux, atau macOS. Kedua smoke test berupa program Java dengan method `main`.

```bash
mvn -B test-compile
java -cp target/test-classes:target/classes InputSmoke
java -cp target/test-classes:target/classes PlayerPowerUpSmoke
```

Di PowerShell native, kutip classpath dan gunakan pemisah titik koma `;`, misalnya `java -cp "target/test-classes;target/classes" InputSmoke`.

| Tes | Cakupan |
| --- | --- |
| `InputSmoke` | Pemetaan tombol, pilihan bom, dispatch aksi `B` dan `Q` pada objek simulasi, pause, dan restart. |
| `PlayerPowerUpSmoke` | Respawn saat spawn terisi, kekebalan 1,5 detik, pencegahan damage berulang dari satu aktivasi, retensi upgrade, pickup dan reset Remote, serta drop blok tanpa duplikasi melalui `Game.hitBlock()`. |

## Struktur kode dan penerapan PBO

| Lokasi | Isi |
| --- | --- |
| [`src/main/java/nangorblast/`](src/main/java/nangorblast/) | Titik masuk `Main`, loop dan state di `core`, serta paket terpisah untuk player, input, power-up, map, block, bomb, enemy, dan UI. |
| [`src/test/java/`](src/test/java/) | Smoke test untuk input, Player, dan Power-Up. |
| [`config/`](config/) | Layout Green Garden yang dibaca saat sesi dimulai. |
| [`docs/`](docs/) | Dokumen pembagian tugas kelompok. |
| [`pom.xml`](pom.xml) dan [`MakeFile`](MakeFile) | Dependensi dan otomasi build serta run. |

- **Inheritance, abstraksi, dan polimorfisme.** `Block` mendefinisikan kontrak `onHit()`. Setiap subkelas menentukan responsnya terhadap jenis bom. `Game.hitBlock()` memakai kontrak itu untuk menghapus blok yang hancur.
- **Generics, Collections, dan Exceptions.** `Game` menyimpan entitas dengan `List<T>` dan memakai `Set<Position>` untuk pencarian respawn. `MapLoader` dan `MapValidator` melaporkan peta yang tidak valid lewat `InvalidMapException`.
- **Contoh SOLID.** Parsing dan validasi peta ditangani kelas berbeda. `InputHandler` menerima input dan aksi lewat `IntSupplier` dan `GameActions`. Respons terhadap jenis bom didelegasikan kepada tipe `Block`.
- **Status pola desain dan concurrency.** Struktur Strategy terlihat pada `MovementBehavior` dengan implementasi patrol dan chase, tetapi belum dipakai untuk pergerakan musuh pada sesi. Hierarki `BombFactory` masih berupa kerangka Factory Method. Pemisahan thread input CLI tersedia pada [PR #9](https://github.com/satepadanh/Nangor-Blast/pull/9).

Paket pengumpulan Milestone 2 mencakup source code, buklet PDF A5 maksimal 15 halaman, dan log aktivitas gabungan. Pada saat dokumentasi ini dibuat, [halaman Releases](https://github.com/satepadanh/Nangor-Blast/releases) belum memuat paket pengumpulan.
