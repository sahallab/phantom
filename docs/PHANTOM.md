# Phantom - catatan desain dan QC

Basis: J2ME-Loader 1.8.2 commit 7e978c5 (Apache 2.0, LICENSE + NOTICE).
Package `id.sahallab.phantom`, nama Phantom. Versi 0.4.0 (versionCode 5).

## Panel konsol v0.4.0 (layout layar lebar)
- Master 720x1600 `layout-lebar/master-final.png`, generator
  `tools/make_layout_lebar.py` (prosedural supersample, rect terkunci
  `layout-lebar/manifest-layout-rapi.json`), koordinat di
  `PhantomLayout` + `phantom-manifest.json`. Panel diskala fit-center
  ke layar, sisa tepi latar hitam.
- Layar game persegi 40,170 640x640 (89% lebar), LCD strip 40,830
  640x56 tenang, D-pad 4 pisah titik tengah y=1105 sejajar LOMPAT,
  OK di atas LOMPAT, CONTINUE/BACK/MENU/123 baris bawah y=1400.
- Skala integer nearest: Canvas.updateSize menynap onWidth/onHeight
  ke kelipatan integer virtual bila muat minimal 2x (Bounce 128x5=640
  di master; di HP lebih besar kelipatan 128 terbesar yang muat
  lubang perangkat), filter bitmap dipaksa mati di MicroLoader.
  Di bawah 2x fit biasa. SoftBar bounds kosong jadi tidak menggeser.
- Body panel membawa soket + bingkai + lubang; tiap tombol asetnya
  sendiri (`PhantomAssetButton`) ditekan dengan animasi pada aset
  (scale 0.93 + turun + terang), soket terlihat saat ditekan.
  Bingkai bayangan dalam (`phantom_screen_frame`) di tepi lubang
  saja, tengah transparan, tanpa sentuh.
- LCD strip aset kosong + teks dinamis satu baris; tap jeda/lanjut,
  tahan menu. Softkey aset kosong label dinamis mengikuti perintah
  game, tanpa fallback menipu. D-pad layar List/Form: fokus
  displayable + key Android langsung ke view-nya.
- Satu sistem MIDP: D-pad -1/-2/-3/-4, LOMPAT atas -1, OK fire -5,
  softkey -6/-7, MENU emulator, 123 numpad. Tanpa Y/X/A/B, START,
  SELECT duplikat.
- Repo publik sahallab/phantom; pembaruan dalam aplikasi dari GitHub
  Releases tanpa token (browser_download_url publik).

## QC sebelum rilis
- Unit test PhantomKeyMap (mapping -1..-7, LOMPAT=-1 OK=-5, softkey
  label jujur, numpad) + PhantomLayout (rect terkunci, sejajar
  y=1105, fit-center, Bounce 640 integer 5x, portrait integer).
- Recomposed dari aset di disk vs master: selisih dilaporkan
  generator; overlay rect di atas master sebagai bukti layout.
- CI guard: grep glass/glow/scanline, SHAPE_TAP, kelas shell lama,
  token updater; aset konsol + screen_frame wajib ada; rect layar
  640 dan versi 0.4.0.
- Performa: tidak ada layer alpha full-frame di atas Canvas GL
  selain bingkai tepi lubang; VirtualKeyboard upstream tidak dibuat.
