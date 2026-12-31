# Phantom

Emulator Java (J2ME/MIDP) untuk Android dengan panel konsol genggam
hitam ungu-biru dari aset bersih: body panel berlubang layar + LCD,
dan tiap tombol adalah aset gambarnya sendiri yang ditekan — sentuhan
di aset, animasi tekan menggerakkan asetnya (mengecil, turun, lebih
terang), bukan tombol Android dan bukan kotak transparan di atas
gambar utuh. Loader mesin hanya menyediakan frame game + key; panel
konsol, LCD, softkey, menu, numpad, dan perpustakaan murni Phantom
dengan bahasa visual yang sama.

- Game fit di lubang layar 503x538 (master 720x1600), di tengah,
  latar hitam: Bounce 128x128 tampil penuh selebar lubang, game
  portrait lain fit setinggi lubang. Tanpa glass/glow/scanline di
  atas piksel game.
- LCD aset + teks dinamis: nama game, ukuran virtual, status.
- D-pad: -1 / -2 / -3 / -4 (atas/bawah/kiri/kanan)
- OK dan LOMPAT: fire -5 (OK konfirmasi, LOMPAT aksi)
- Softkey kiri/kanan: -6 / -7, aset kosong berlabel dinamis
  CONTINUE/BACK mengikuti perintah game yang aktif
- MENU: menu emulator (jeda, tangkapan layar, numpad, pengaturan,
  keluar)
- 123: numpad overlay panel gelap ungu, 0-9, *, #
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
