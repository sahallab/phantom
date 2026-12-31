# Phantom

Emulator Java (J2ME/MIDP) untuk Android dengan shell konsol genggam
ungu-biru yang digambar sepenuhnya dengan code/vector: badan glossy,
baut, panel, tombol berkilau, dan LCD info kecil. Layar game besar
(640px pada lebar layar 720px, 89%), tanpa glass/glow/scanline di atas
game, dan satu sistem tombol MIDP yang jujur:

- D-pad: 2 / 4 / 6 / 8
- OK (fire): 5
- Softkey kiri/kanan: label mengikuti perintah game yang aktif
- Numpad 0-9, *, #: buka-tutup
- Satu tombol MENU emulator (jeda, tangkapan layar, pengaturan, keluar)

Tidak ada tombol Y/X/A/B dan tidak ada START/SELECT duplikat.

Package: `id.sahallab.phantom`. Tambah game `.jar`/`.jad` dari library,
dan Phantom memeriksa pembaruan dari GitHub Releases repo ini.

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
