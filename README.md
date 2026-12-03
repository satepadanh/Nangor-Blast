# Nangor-Blast
Tugas Besar IF2010 OOP - Nangor Blast (Green Garden)

## Menjalankan game

Jalankan dari root repo dengan JDK 17 atau lebih baru dan Maven.

```sh
mvn compile exec:java
```

Mode Swing opsional di desktop:

```sh
mvn compile exec:java -Dexec.args=--gui
```

Pilih Start Game, gunakan WASD untuk bergerak, dan tekan 1/2/3 untuk memilih bom. Tekan P atau Esc untuk pause dan resume. Di menu pause, R memulai ulang dan M kembali ke menu utama. Tombol B dan Q mengikuti ketersediaan sistem bom di core.

mvn -q test-compile &&
java -cp target/test-classes:target/classes InputSmoke &&
java -cp target/test-classes:target/classes PlayerPowerUpSmoke
