# Phantom

Emulator Java (J2ME/MIDP) untuk Android dengan panel konsol genggam
hitam ungu-biru dari aset bersih: body panel berlubang layar + LCD,
dan tiap tombol adalah aset gambarnya sendiri yang ditekan — sentuhan
di aset, animasi tekan menggerakkan asetnya (mengecil, turun, lebih
terang), bukan tombol Android dan bukan kotak transparan di atas
gambar utuh. Loader mesin hanya menyediakan frame game + key; panel
konsol, LCD, softkey, menu, numpad, dan perpustakaan murni Phantom
dengan bahasa visual yang sama.

- Layout layar lebar v0.4.0: lubang layar persegi 640x640 di master
  720x1600 (89% lebar HP), skala integer nearest: Bounce 128x128
  tampil 640x640 persis 5x, game lain kelipatan integer terbesar
  yang muat (240x320 jadi 480x640), sisa lubang latar hitam,
  bayangan dalam frame di tepi lubang saja.
- LCD strip 640x56 tenang + teks dinamis nama game, ukuran, status;
  tap LCD jeda/lanjut, tahan menu emulator.
- D-pad 4 tombol pisah: -1 / -2 / -3 / -4, titik tengah sejajar
  LOMPAT (center y=1105 master).
- LOMPAT: atas -1 (lompat Bounce), OK di atasnya: fire -5.
- Baris bawah CONTINUE/BACK/MENU/123: softkey -6 / -7 aset kosong
  berlabel dinamis mengikuti perintah game yang aktif (tanpa
  perintah label kosong, tidak menipu), MENU menu emulator,
  123 numpad overlay 0-9, *, #.
- Multi-touch: tiap aset tombol bisa ditekan bersamaan.

Package: `id.sahallab.phantom`. Tambah game `.jar`/`.jad` dari
perpustakaan. Repo ini publik dan Phantom memeriksa pembaruan dari
GitHub Releases tanpa token.

## Atribusi

Phantom adalah fork dari
[J2ME-Loader](https://github.com/nikita36078/J2ME-Loader) versi 1.8.2
(commit 7e978c5), yang merupakan fork dari
[J2meLoader](https://github.com/NaikSoftware/J2meLoader), dengan
implementasi Mascot Capsule dari [JL-Mod](https://github.com/woesss/JL-Mod)
oleh woesss.

> Copyright 2017-2024 Nikita Shakarun dan para kontributor J2ME-Loader.
> Licensed under the [Apache License, Version 2.0](http://www.apache.org/licenses/LICENSE-2.0).
> Lihat berkas [LICENSE](LICENSE) dan [NOTICE](NOTICE).

Perubahan Phantom (shell, pemetaan tombol, nama/package, pembaruan
dalam aplikasi) juga dirilis di bawah Apache License 2.0.
