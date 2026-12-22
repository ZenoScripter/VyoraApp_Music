<div align="center">

<img src="docs/assets/vyora/banner.png" alt="Vyora" width="100%">

<br><br>

[![Release](https://img.shields.io/github/v/release/ZenoScripter/Vyora?style=for-the-badge&color=6C63FF&label=Rilis)](https://github.com/ZenoScripter/Vyora/releases/latest)
[![Lisensi](https://img.shields.io/badge/Lisensi-GPLv3-0B0B0D?style=for-the-badge)](LICENSE)
[![Platform](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://github.com/ZenoScripter/Vyora/releases/latest)
[![Stars](https://img.shields.io/github/stars/ZenoScripter/Vyora?style=for-the-badge&color=F5C518)](https://github.com/ZenoScripter/Vyora/stargazers)

**Pemutar musik Android yang gratis, tanpa iklan, dan tanpa pelacakan.**
Lirik tersinkron kata demi kata, unduhan offline, dan mendengarkan bareng di banyak perangkat.

[**Unduh APK**](https://github.com/ZenoScripter/Vyora/releases/latest) &nbsp;•&nbsp;
[Fitur](#fitur) &nbsp;•&nbsp;
[Tampilan](#tampilan) &nbsp;•&nbsp;
[Build](#build-dari-sumber) &nbsp;•&nbsp;
[Dukung pengembangan](#dukung-pengembangan) &nbsp;•&nbsp;
[Kredit](#author--kredit)

</div>

---

## Kenapa Vyora?

- **Gratis dan bersih.** Tanpa iklan, tanpa pelacakan, tanpa akun wajib.
- **Satu pemutar untuk semuanya.** Jutaan lagu, podcast, dan radio dalam satu aplikasi yang tidak mengganggu.
- **Dibuat untuk didengarkan.** Pemutaran tanpa jeda, lirik tersinkron, dan tampilan yang bisa kamu ganti sesuai selera.
- **Privat.** Statistik dan riwayat dengarmu dihitung di perangkat, tidak dikirim ke mana pun.
- **Terbuka.** Kode sumber tersedia penuh di bawah lisensi GPL v3.

## Tampilan

<div align="center">
<table>
  <tr>
    <td align="center"><img src="docs/screenshots/rewind-poster.jpg" width="200"><br><sub><b>Rewind</b><br>Tahunmu dalam musik</sub></td>
    <td align="center"><img src="docs/screenshots/rewind-top-artist.jpg" width="200"><br><sub><b>Artis teratas</b><br>Rekap tahunan</sub></td>
    <td align="center"><img src="docs/screenshots/koleksi-denyut.jpg" width="200"><br><sub><b>Denyut Mendengarkan</b><br>Statistik privat</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/unison.jpg" width="200"><br><sub><b>Unison</b><br>Banyak perangkat, satu suara</sub></td>
    <td align="center"><img src="docs/screenshots/dukung-qris.jpg" width="200"><br><sub><b>Dukung Vyora</b><br>Donasi lewat QRIS</sub></td>
    <td></td>
  </tr>
</table>
</div>

> Screenshot dapat diganti kapan saja: timpa file dengan nama yang sama di `docs/screenshots/`.

## Fitur

### Pemutaran dan audio
- Pemutaran tanpa jeda dengan mesin audio lengkap.
- Equalizer dengan preset AutoEQ untuk berbagai headphone.
- Lewati segmen otomatis (SponsorBlock) dan judul komunitas (DeArrow).

### Lirik
- **Lirik tersinkron kata demi kata.**
- **13 penyedia lirik** dengan urutan prioritas yang bisa diatur: YouTube Music, LRCLIB (Exact dan Search), LyricsPlus, Boidu, Unison, Binimum, NetEase, QQ Music, Kugou, YouTube Transcript, JioSaavn, dan Lyrics.ovh.

### Koleksi dan offline
- Unduhan offline lengkap dengan sampul dan tag.
- Koleksi pribadi: Favorit, Baru ditemukan, Pemutaran, Playlist, Album, dan Artis.
- Riwayat dengar dan **Denyut Mendengarkan**, statistik privat di perangkat.

### Penemuan
- **Orbit**: rak lagu yang paling sering kamu putar.
- **Rewind** tahunan, rekap musikmu dalam kartu yang bisa dibagikan.
- Jelajahi, podcast, dan radio langsung.

### Bersama
- **Unison**: dengarkan bareng di banyak perangkat lewat jaringan Wi-Fi yang sama, dengan mode host, tamu boleh menambah lagu, atau kolaboratif.

### Kustomisasi
- **11 tampilan beranda** (skin) yang bisa dipilih kapan saja.
- Tema terang dan gelap, serta pilihan ikon aplikasi.
- Banyak bahasa.

## Pasang

1. Buka halaman [Releases](https://github.com/ZenoScripter/Vyora/releases/latest).
2. Unduh file APK terbaru.
3. Buka file tersebut dan izinkan pemasangan dari sumber ini bila diminta.

Kebutuhan: Android 8.0 atau lebih baru.

## Build dari sumber

```bash
git clone https://github.com/ZenoScripter/Vyora.git
cd Vyora
./gradlew :app:assembleDebug
```

Build rilis yang ditandatangani lewat GitHub Actions memerlukan secret berikut
(**Settings → Secrets and variables → Actions**):

| Secret | Fungsi |
|---|---|
| `VYORA_KEYSTORE_BASE64` | Keystore `.jks` dalam base64 |
| `VYORA_KEYSTORE_PASSWORD` | Password keystore |
| `VYORA_KEY_ALIAS` | Alias key |
| `VYORA_KEY_PASSWORD` | Password key |
| `YOUTUBE_INNERTUBE_API_KEY` | Kunci API YouTube |
| `VYORA_CANVAS_RESOLVER_URL` | Alamat layanan Canvas |
| `VYORA_CANVAS_CLIENT_KEY` | Kunci klien Canvas |

## Dukung pengembangan

Vyora dikembangkan oleh satu orang, gratis, tanpa iklan dan pelacakan.
Kalau aplikasi ini membuat musikmu lebih baik, donasi kecil lewat **QRIS** sangat membantu agar proyek ini terus berjalan.

<div align="center">
<img src="docs/assets/vyora/qris.png" alt="QRIS untuk mendukung Vyora" width="320">
<br>
<sub>Scan dengan aplikasi bank atau e-wallet apa pun yang mendukung QRIS.</sub>
</div>

Dukungan lain yang tidak kalah berarti: beri bintang di repositori ini, laporkan bug, atau bagikan Vyora ke temanmu.

## Author & kredit

<div align="center">

<a href="https://github.com/ZenoScripter"><img src="https://github.com/ZenoScripter.png" width="96" style="border-radius:50%" alt="ZenoScripter"></a>

**ZenoScripter**
<br>
Pembuat dan maintainer Vyora
<br>
[GitHub](https://github.com/ZenoScripter)

</div>

### Proyek dasar

Vyora adalah turunan dari **Levyra** karya [LUC4N3X](https://github.com/LUC4N3X), dirilis di bawah GNU GPL v3. Terima kasih kepada pembuat aslinya atas fondasi proyek ini. Hak cipta dan atribusi aslinya dipertahankan sesuai lisensi.

### Proyek open source yang dipakai

- [PipePipeExtractor](https://github.com/InfinityLoop1308/PipePipeExtractor) and [NewPipeExtractor](https://github.com/TeamNewPipe/NewPipeExtractor) form the base of VyoraExtractor.
- [zemer-cipher](https://github.com/ZemerTeam/zemer-cipher) handles YouTube cipher deobfuscation and PoToken generation, with [faraday](https://github.com/MetrolistGroup/faraday) as a fallback config source.
- [Metrolist](https://github.com/MetrolistGroup/Metrolist) was a reference for renderer recovery and TTML lyrics parsing.
- [BitChord](https://github.com/kushagrasinghx/BitChord) inspired AutoMix. Vyora's mix engine myself, using [Beat This!](https://github.com/CPJKU/beat_this) to find beats and downbeats and [ONNX Runtime](https://github.com/microsoft/onnxruntime) to run that model on the device.
- [LRCLIB](https://lrclib.net/) provides line-synced lyrics, and [BetterLyrics](https://github.com/boidushya/better-lyrics) provides word-by-word TTML lyrics.
- [SponsorBlock](https://github.com/ajayyy/SponsorBlock) and [DeArrow](https://dearrow.ajay.app/) power segment skipping and community video titles.
- [AutoEq](https://github.com/jaakkopasanen/AutoEq) publishes the headphone measurements behind the AutoEQ preset catalog.
- [ByeDPI](https://github.com/hufrea/byedpi) and its Android wrapper [ByeDPIAndroid](https://github.com/dovecoteescapee/ByeDPIAndroid) run the optional local YouTube compatibility mode.

## Lisensi

Vyora dirilis di bawah [GNU General Public License v3.0](LICENSE).
Vyora adalah perangkat lunak independen dan tidak menyimpan musik. Kamu bertanggung jawab atas apa yang kamu putar, unduh, atau bagikan, serta atas hak untuk melakukannya. Pemberitahuan pihak ketiga ada di [THIRD_PARTY_NOTICES](docs/THIRD_PARTY_NOTICES.md).
