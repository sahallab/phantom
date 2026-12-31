# Phantom - catatan desain dan QC

Basis: J2ME-Loader 1.8.2 commit 7e978c5 (Apache 2.0, LICENSE + NOTICE).
Package `id.sahallab.phantom`, nama Phantom. Versi 0.3.0 (versionCode 3).

## Panel konsol v0.3.0 (aset bersih)
- Master 720x1600, koordinat di `PhantomLayout` + `phantom-manifest.json`
  (salinan manifest aset bersih). Panel diskala fit-center ke layar,
  sisa tepi latar hitam.
- Body panel di bawah (lubang layar + LCD, bekas tombol dibersihkan).
  Surface game tepat di lubang layar 117,54 503x538; Canvas loader
  fit-center di dalam surface itu, jadi Bounce 128x128 tampil 503x503
  penuh selebar lubang dan game portrait fit setinggi lubang, sisa
  lubang hitam. Profil Bounce dipaksa virtual 128x128 di MicroLoader
  (tanpa splash hantu), latar Canvas hitam.
- Tiap tombol adalah asetnya sendiri (`PhantomAssetButton`, ImageView):
  touch di aset, animasi tekan pada aset (scale 0.93 + turun +
  brightness). Bukan Android Button, bukan area tap transparan di atas
  gambar utuh. Multi-touch per aset (root splitMotionEvents).
- LCD aset di lubangnya + teks dinamis (nama game, ukuran, status)
  menutupi tulisan bawaan aset. Softkey aset kosong + label dinamis
  CONTINUE/BACK mengikuti perintah game (event-driven, bukan polling).
- Loader dipisah: mesin hanya frame + key; panel/perpustakaan/menu/
  numpad bahasa visual hitam ungu-biru yang sama. Numpad overlay panel
  gelap ungu, tombol aset softkey kosong + label angka 0-9 * #.
- Satu sistem MIDP: D-pad -1/-2/-3/-4, OK + LOMPAT fire -5,
  softkey -6/-7, MENU emulator (jeda/screenshot/pengaturan/keluar),
  123 numpad. Tanpa Y/X/A/B, START, SELECT duplikat.
- Repo publik sahallab/phantom; pembaruan dalam aplikasi dari GitHub
  Releases tanpa token (browser_download_url publik).

## QC sebelum rilis
- Unit test PhantomKeyMap (mapping -1..-7, OK=LOMPAT=-5, softkey label,
  numpad, tanpa duplikat selain pasangan fire) + PhantomLayout
  (rect manifest, fit-center, Bounce 503, portrait fit lubang).
- Render komposit QC dari aset + koordinat layout sebelum push.
- CI guard: grep glass/glow/scanline, SHAPE_TAP, kelas shell lama,
  token updater; aset konsol wajib ada; versi 0.3.0.
- Performa: tidak ada layer alpha full-frame di atas Canvas GL;
  VirtualKeyboard upstream tidak dibuat (shell menggantikannya).
