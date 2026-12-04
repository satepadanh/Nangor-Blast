# Nangor Blast

**Tugas Besar IF2010 Pemrograman Berorientasi Objek 2026 · Kelompok K1-G · Map A — Green Garden**

Nangor Blast adalah permainan aksi satu pemain berbasis grid yang dibuat dengan Java. Pemain mengendalikan Deeper untuk menjelajahi reruntuhan Green Garden, membuka jalur dengan bom, dan mengumpulkan Power-Up. Untuk menang, kalahkan lima Normal Enemy dan bos Draco, lalu capai pintu keluar sebelum waktu habis.

[Cara menjalankan](#cara-menjalankan) · [Kontrol](#kontrol) · [Aturan permainan](#aturan-permainan) · [Daftar fitur](#daftar-fitur) · [Pembagian tugas](#pembagian-tugas) · [Pengujian](#pengujian)

## Cara menjalankan

### Kebutuhan

- **JDK 17 atau lebih baru** untuk kompilasi dan eksekusi.
- **Apache Maven** untuk build dan pengelolaan dependensi. Maven mengambil Lanterna 3.1.2 pada build pertama.
- **Terminal interaktif** untuk mode CLI atau **akses desktop** untuk mode Swing.

Buka terminal di root proyek yang berisi `pom.xml` dan folder `config/`, lalu periksa Java dan Maven.

```bash
java -version
mvn -version
```

### Kompilasi dan mode CLI

```bash
mvn compile
mvn exec:java
```

Untuk kompilasi dan menjalankan game dalam satu langkah, gunakan `mvn compile exec:java`. Pengguna GNU Make dapat memakai `make -f MakeFile build` untuk kompilasi, `make -f MakeFile run` untuk menjalankan game, dan `make -f MakeFile clean` untuk membersihkan hasil build.

Di Windows, gunakan Ubuntu WSL dengan JDK dan Maven terpasang di dalam WSL. Dari PowerShell yang berada di root proyek, perintah ini menampilkan CLI langsung di terminal.

```powershell
wsl -d Ubuntu -- env JAVA_TOOL_OPTIONS=-Djava.awt.headless=true mvn compile exec:java
```

### Mode GUI Swing

Jalankan perintah berikut dari terminal dengan akses desktop, misalnya PowerShell dengan JDK dan Maven Windows.

```bash
mvn compile exec:java "-Dexec.args=--gui"
```

Swing menggunakan aturan dan kontrol permainan yang sama. GUI menampilkan papan pixel art, HUD, legenda ikon, sprite pemain yang mengikuti arah horizontal, serta penanda peringatan dan serangan aktif Draco.

## Kontrol

Pada CLI, tekan tombol langsung tanpa Enter. Di GUI, klik jendela game untuk memberi fokus ke kontrol keyboard.

| Layar | Tombol | Aksi |
| --- | --- | --- |
| Menu utama | `1` | Mulai permainan |
| Menu utama | `2` | Buka **How to Play** |
| Menu utama | `3` | Keluar |
| How to Play | `Esc` | Kembali ke menu utama |
| Bermain | `W` / `A` / `S` / `D` | Bergerak ke atas / kiri / bawah / kanan |
| Bermain | `1` / `2` / `3` | Pilih Normal Bomb / Pumped Bomb / Remote Bomb |
| Bermain | `B` | Pasang bom terpilih di posisi Deeper |
| Bermain | `Q` | Ledakkan seluruh Remote Bomb aktif milik Deeper |
| Bermain | `P` atau `Esc` | Jeda permainan |
| Dijeda | `P` atau `Esc` | Lanjutkan permainan |
| Dijeda | `R` | Ulang sesi dari awal |
| Dijeda | `M` | Kembali ke menu utama |
| Layar WIN / LOSE | `M` atau `Esc` | Kembali ke menu utama |

## Aturan permainan

### Green Garden dan Player

- Peta Green Garden berukuran **14 kolom × 10 baris** dan dimuat dari [`config/greeen_garden.txt`](config/greeen_garden.txt). Game memvalidasi ukuran, simbol, titik spawn, dan jalur menuju Draco serta pintu keluar.
- Deeper mulai dengan **3 nyawa**, **300 detik**, kapasitas **1 bom**, dan jangkauan ledakan **1 tile**. Dinding permanen, blok, bom aktif, dan musuh menghalangi pergerakan.
- Kontak dengan musuh, serangan Draco, dan ledakan dapat mengurangi satu nyawa. Selama masih punya nyawa, Deeper respawn di titik awal atau tile kosong terdekat dan memperoleh kekebalan selama **1,5 detik**. Upgrade bertahan setelah respawn dan direset saat memulai ulang sesi.
- Pada peta CLI, `P` adalah Deeper, `E` adalah Normal Enemy, `B` adalah Draco, dan `X` adalah pintu keluar. `#` menunjukkan dinding permanen, `D` menunjukkan Destructible Block, dan `R` menunjukkan Reinforced Block.

### Bom dan ledakan

| Bom | Pemicu | Jangkauan dan efek |
| --- | --- | --- |
| Normal Bomb (`o`) | Fuse **3 detik** | Mengikuti jangkauan pemain. Memberi 1 damage kepada Draco yang rentan. |
| Pumped Bomb (`O`) | Fuse **4,5 detik** | Jangkauan pemain +2 tile, maksimum 7 tile. Menghancurkan Reinforced Block dan memberi 2 damage kepada Draco yang rentan. |
| Remote Bomb (`@`) | `Q` setelah memperoleh Remote Detonator | Mengikuti jangkauan pemain dan memberi 1 damage kepada Draco yang rentan. |

Ledakan (`*` di CLI) berlangsung **0,5 detik** dan menyebar dari pusat ke empat arah. Blok menghentikan jalaran pada arahnya, dan ledakan dapat memicu bom aktif lain. Deeper bisa terkena ledakan bom sendiri. Slot bom kembali saat ledakan selesai.

### Power-Up

Remote Detonator tersedia satu tile di kanan spawn. Destructible Block yang hancur memiliki peluang **30%** untuk menjatuhkan satu Power-Up acak.

| Power-Up | Efek |
| --- | --- |
| Bomb Up | Tambah 1 slot bom, maksimum 3 |
| Fire Up | Tambah 1 tile jangkauan ledakan, maksimum 5 |
| Speed Up | Tambah 50% dari kecepatan awal, maksimum 2× kecepatan awal |
| Heart | Tambah 1 nyawa, maksimum 5 |
| Remote Detonator | Buka pilihan Remote Bomb agar bisa dipasang dan diledakkan manual |

### Musuh, Draco, dan skor

Normal Enemy bergerak dengan patroli atau mengejar Deeper saat masuk jarak deteksi. Draco memiliki **8 HP** dan masuk fase 2 saat HP mencapai **4**. Pola serangannya mencakup **Fire Breath**, **Bite**, **Swoop**, dan **Wing Gust**. Tile peringatan ditandai selama **1 detik** sebelum serangan aktif. Draco rentan selama **4 detik pertama dari cooldown 5 detik** setelah Fire Breath atau Swoop.

Kekalahan Normal Enemy memberi **100 poin**, dan kekalahan Draco memberi **500 poin**. Untuk **WIN**, kalahkan seluruh musuh dan injak tile keluar. Bonus WIN adalah **100 poin per nyawa tersisa** ditambah **10 poin per detik penuh yang tersisa**. **LOSE** terjadi ketika nyawa atau timer mencapai nol.

## Daftar fitur

| ID | Fitur | Status | Implementasi |
| --- | --- | --- | --- |
| F00 | Inisialisasi permainan | Tersedia | Memuat dan memvalidasi Green Garden, membuat pemain dan musuh dari titik spawn, serta memulai timer dan skor sesi. |
| F01 | Player | Tersedia | Gerak empat arah, collision, pilihan bom, damage, respawn, kekebalan, dan batas upgrade. |
| F02 | Bomb | Tersedia | Normal, Pumped, dan Remote Bomb dengan aturan fuse, detonasi, dan kapasitas. |
| F03 | Explosion | Tersedia | Penyebaran empat arah, chain reaction, kerusakan blok, dan damage per aktivasi. |
| F04 | Block | Tersedia | Indestructible, Destructible, dan Reinforced Block dengan aturan penghancuran masing-masing. |
| F05 | Enemy | Tersedia | Patroli dan chase Normal Enemy serta dua fase Draco dengan peringatan, serangan, dan cooldown. |
| F06 | Power-Up | Tersedia | Lima jenis item, pickup, drop dari Destructible Block, dan penguncian Remote Bomb. |
| F07 | Map | Tersedia | Peta A Green Garden berukuran 14 × 10 dengan validasi layout dan titik spawn. |
| F08 | Score | Tersedia | Poin kekalahan musuh, bonus WIN, skor pada HUD, dan skor akhir. |
| F09 | Game Flow | Tersedia | Menu, How to Play, input real-time, timer, pause, restart, WIN, dan LOSE. |
| B01 | Bonus GUI | Tersedia | Antarmuka Swing dengan peta dan sprite pixel art, HUD, serta indikator serangan Draco. |

## Pembagian tugas

Pembagian berikut merujuk pada [PDF Pembagian Tugas Anggota K1-G](docs/K1_G_PembagianTugas.pdf).

| Nama | NIM | Fitur dan tanggung jawab |
| --- | --- | --- |
| Muhammad Kafka Ghaisan Yusuf | 18225107 | F01 Player, input pada F09 Game Flow, dan F06 Power-Up. |
| Azka Fathiyya Haryadi | 18225041 | F05 Enemy serta User Interface untuk F08 Score dan F09 Game Flow. |
| Lana Dzakira Cahyadi | 18225099 | Core, Utils, dan Main untuk F00 Inisialisasi Permainan dan F09 Game Flow. |
| Tirta Wening Putri Harsono | 18225095 | F02 Bomb, F03 Explosion, F04 Block, dan F07 Map. |

## Struktur kode dan desain

| Lokasi | Isi |
| --- | --- |
| [`src/main/java/nangorblast/`](src/main/java/nangorblast/) | `Main` sebagai titik masuk, `core` untuk model dan alur sesi, serta paket player, bomb, block, enemy, map, powerups, input, utils, dan UI. |
| [`src/main/resources/green-garden/`](src/main/resources/green-garden/) | Atlas pixel art untuk peta, karakter, bom, ledakan, dan Power-Up. |
| [`src/test/java/`](src/test/java/) | Smoke test input, Player, dan Power-Up. |
| [`config/`](config/) dan [`docs/`](docs/) | Konfigurasi Green Garden dan dokumen pembagian tugas. |
| [`pom.xml`](pom.xml) dan [`MakeFile`](MakeFile) | Dependensi dan otomasi kompilasi, run, serta pembersihan build. |

- **Strategy.** `NormalEnemy` mendelegasikan pemilihan langkah kepada `MovementBehavior` dengan strategi `PatrolMovement` dan `ChaseMovement`.
- **Factory Method.** Subkelas `BombFactory` membuat `NormalBomb`, `PumpedBomb`, atau `RemoteBomb` melalui kontrak yang sama.
- **SOLID.** `MapLoader` menangani parsing sedangkan `MapValidator` menangani validasi (Single Responsibility). Subkelas `Block` mendefinisikan reaksinya sendiri melalui `onHit()` (Open/Closed). `InputHandler` bergantung pada kontrak `GameActions` dan `IntSupplier` (Dependency Inversion).
- **PBO dan concurrency.** Hierarki `Bomb`, `Block`, dan `Enemy` memakai inheritance, abstraksi, dan polimorfisme. Koleksi generik menyimpan entitas dan posisi. `InvalidMapException` menangani konfigurasi peta yang tidak valid. Pada CLI, thread pembaca keyboard memasukkan tombol ke antrean, dan game loop memproses aksi serta memperbarui sesi.

## Pengujian

Jalankan smoke test dari root proyek di Ubuntu WSL, Linux, atau macOS.

```bash
mvn -B test-compile
java -cp target/test-classes:target/classes InputSmoke
java -cp target/test-classes:target/classes PlayerPowerUpSmoke
```

Di PowerShell native, kutip classpath dan gunakan pemisah titik koma `;`.

```powershell
mvn -B test-compile
java -cp "target/test-classes;target/classes" InputSmoke
java -cp "target/test-classes;target/classes" PlayerPowerUpSmoke
```

`InputSmoke` memeriksa pemetaan tombol, pemilihan bom, pengiriman aksi, pause, dan restart. `PlayerPowerUpSmoke` memeriksa respawn, kekebalan, retensi upgrade, pickup Remote Detonator, dan pencegahan drop berulang.

**Skenario demo.** Mulai dengan `1`, ambil Remote Detonator dengan `D`, pilih Remote Bomb dengan `3`, lalu pasang dengan `B`. Menjauh dan tekan `Q` untuk melihat ledakan serta slot kembali. Saat menghadapi Draco, hindari tile peringatan dan serang dalam fase rentan. Setelah semua musuh kalah, capai pintu keluar untuk melihat skor akhir.

## Dokumen pengumpulan

Paket Milestone 2 mencakup source code, buklet PDF A5 maksimal 15 halaman, dan satu log aktivitas gabungan kelompok. [GitHub Releases](https://github.com/satepadanh/Nangor-Blast/releases)
