# FCLDriverPlugin

Template plugin driver Vulkan kustom untuk FoldCraftLauncher (FCL). Bungkus file `.so` driver menjadi APK memakai template ini, pasang APK-nya, lalu pilih driver tersebut di FCL pada menu *Pengaturan Versi → Driver*.

## Kontrak plugin

FCL mengenali plugin driver melalui metaData di manifest APK plugin:

| metaData | Keterangan | Contoh | Default |
|---|---|---|---|
| `fclPlugin` | Wajib bernilai `true` | `true` | wajib |
| `driver` | Nama driver yang ditampilkan di launcher | `Turnip 24.3.2`, `PanVK 27.0.0` | wajib |
| `driver_lib` | Nama file library driver, harus ada di jniLibs APK | `libvulkan_freedreno.so`, `libvulkan_panfrost.so` | `libvulkan_freedreno.so` |
| `driver_gpu` | Keluarga GPU yang dituju driver: `adreno` / `mali` / `any` | panvk diisi `mali` | `adreno` |

Semua nilai di atas dikonfigurasi lewat `manifestPlaceholders` di `app/build.gradle.kts`. Saat ini template sudah berisi nilai contoh PanVK 27.0.0 (Mesa 27.0.0, port kbase), jadi bisa langsung dibangun tanpa perubahan.

## Membuat plugin driver

1. **Tambahkan library driver**
   Letakkan `.so` driver di `app/src/main/jniLibs/arm64-v8a/`, beserta `.so` lain yang menjadi dependensinya.

   - Turnip (Adreno): `libvulkan_freedreno.so`
   - panvk (Mali): **`libvulkan_panfrost.so`** (nama library ICD panvk Mesa mengikuti panfrost, jadi bukan `libvulkan_panvk.so`)

2. **Ubah `app/build.gradle.kts`**

   ```kotlin
   // nama aplikasi
   resValue("string","app_name","PanVK 27.0.0")
   // akhiran nama paket (harus unik per driver agar beberapa plugin bisa terpasang bersamaan)
   applicationIdSuffix = ".panvk2700"

   manifestPlaceholders["driver"] = "PanVK 27.0.0"
   manifestPlaceholders["driverLib"] = "libvulkan_panfrost.so"
   manifestPlaceholders["driverGpu"] = "mali"
   ```

3. **Bangun dan pasang**

   ```bash
   ./gradlew assembleRelease
   ```

   Pasang APK yang dihasilkan, lalu pilih driver tersebut di FCL pada *Pengaturan Versi → Driver*.

## Build otomatis lewat GitHub Actions

Workflow di `.github/workflows/build.yml` otomatis menjalankan `./gradlew assembleRelease` setiap kali ada push ke `main`, pull request, atau dijalankan manual, lalu mengunggah APK-nya sebagai artifact.

- **Build biasa**: buka tab *Actions* → *Build APK* → pilih run terbaru → unduh artifact `FCLDriverPlugin-apk`.
- **Release**: buat dan push tag berawalan `v` (mis. `git tag v1.0.0 && git push origin v1.0.0`). Workflow akan membuat GitHub Release dan melampirkan APK di dalamnya.
- **Signing**: jika secret `KEYSTORE_BASE64` (keystore `.jks` yang di-encode base64), `KEYSTORE_PASSWORD`, `KEY_ALIAS`, dan `KEY_PASSWORD` diatur di *Settings → Secrets and variables → Actions*, APK ditandatangani dengan keystore tersebut. Jika tidak diatur, APK ditandatangani dengan keystore debug sehingga tetap bisa dipasang di perangkat.

## Cara FCL memuat driver

- FCL mengoper direktori library native hasil ekstraksi plugin sebagai `DRIVER_PATH` ke proses game; linker hook mencegat `android_dlopen_ext` milik loader libvulkan dan memuat library driver sesuai `driver_lib` dari direktori tersebut.
- Jalur driver kustom hanya diaktifkan bila keluarga GPU perangkat cocok dengan `driver_gpu`; jika tidak cocok, FCL memakai driver sistem.
- Pemeriksaan Vulkan sebelum peluncuran menilai dukungan tiap versi MC berdasarkan versi/ekstensi/fitur yang benar-benar terdeteksi; bila inisialisasi driver gagal, FCL otomatis kembali ke driver sistem dan memberi pemberitahuan.
- `driver_lib` / `driver_gpu` memerlukan versi FCL yang mendukung pemuatan driver kustom (versi lama yang hanya membawa Turnip akan mengabaikan kedua kunci ini).

## Referensi

- Build driver Turnip: [K11MCH1/AdrenoToolsDrivers](https://github.com/K11MCH1/AdrenoToolsDrivers)
- panvk (Mali, kernel kbase): [zenithblue-oss/panvk-kbase-android](https://github.com/zenithblue-oss/panvk-kbase-android), [FristOneRR-Panvk-Driver](https://github.com/FristOneRR/FristOneRR-Panvk-Driver)
  (panvk dari Mesa upstream hanya mendukung kernel mainline panfrost/panthor, sedangkan perangkat Mali produksi memakai mali_kbase — gunakan build port kbase di atas)
- Issue terkait: [FoldCraftLauncher #1614](https://github.com/FCL-Team/FoldCraftLauncher/issues/1614), [#1937](https://github.com/FCL-Team/FoldCraftLauncher/issues/1937)
