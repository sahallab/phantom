# Phantom - catatan desain dan QC

Basis: J2ME-Loader 1.8.2 commit 7e978c5 (Apache 2.0, LICENSE + NOTICE).
Package `id.sahallab.phantom`, nama Phantom.

## Aturan shell (dari audit roxmax, tidak diulang)
- Game 640px pada lebar 720px (89%), bezel tipis digambar code.
- Tanpa gambar shell utuh, tanpa glass/glow/scanline di atas game.
- Satu sistem MIDP: D-pad 2/4/6/8, OK fire 5, softkey kiri/kanan
  berlabel perintah aktif, numpad 0-9 * # buka-tutup, satu MENU.
- Tanpa Y/X/A/B, tanpa START/SELECT duplikat, label = fungsi asli.
- LCD info hanya strip kecil di atas game, bukan panel kedua.
- Softkey label event-driven (callback saat perintah berubah),
  bukan polling.
- Tombol digambar code (PhantomButton), label teks terpisah.

## QC sebelum rilis
- Unit test PhantomKeyMap: dpad/OK/softkey/numpad, tanpa duplikat
  fungsi, lebar game 640/720.
- CI guard: grep glass/glow/scanline dan label duplikat.
- Performa: tidak ada layer alpha full-frame di atas Canvas GL;
  VirtualKeyboard upstream tidak dibuat (shell menggantikannya),
  jadi tidak ada overlay keyboard yang digambar tiap frame.
