// Update 1: Menambahkan dokumentasi kode
// Update 2: Finalisasi simulasi
// 1. CLASS PEMBELI
class Pembeli(val nama: String, saldoAwal: Double) {
    // ENKAPSULASI: Saldo adalah data sensitif, tidak boleh diubah langsung (=)
    var saldo: Double = saldoAwal
        private set // Hanya bisa dibaca dari luar, diubah dari dalam class

    // Custom Setter / Jalur Resmi untuk memotong saldo
    fun kurangiSaldo(totalTagihan: Double): Boolean {
        if (saldo >= totalTagihan) {
            saldo -= totalTagihan
            return true
        }
        return false
    }
}

// 2. CLASS SISTEM TICKETING EVENT BEM
class SistemTicketing(val namaEvent: String, kuotaAwal: Int, private val kodePromoValid: String) {
    // ENKAPSULASI: Kuota sangat sensitif, tidak boleh di-bypass.
    var kuota: Int = kuotaAwal
        private set 
    
    val hargaTiket: Double = 100000.0 // Asumsi harga tiket 100rb

    // JALUR RESMI & VALIDASI ATURAN BISNIS (Custom Setter)
    fun prosesPembelian(pembeli: Pembeli, jumlahBeli: Int, inputKodePromo: String) {
        println("\n--- Memproses $jumlahBeli tiket untuk ${pembeli.nama} ---")

        // Validasi Aturan Bisnis 1: Kode Promo
        if (inputKodePromo != kodePromoValid) {
            println("❌ GAGAL: Pembelian ditolak! Kode Promo '$inputKodePromo' salah atau kadaluarsa.")
            return
        }

        // Validasi Aturan Bisnis 2: Kuota Habis (Sold Out)
        if (jumlahBeli > kuota) {
            println("❌ GAGAL: Pembelian ditolak! Kuota Tiket Habis (Sold Out) atau tidak mencukupi. Sisa: $kuota tiket.")
            return
        }

        val totalHarga = hargaTiket * jumlahBeli

        // Validasi Ekstra: Cek Saldo Pembeli
        if (!pembeli.kurangiSaldo(totalHarga)) {
            println("❌ GAGAL: Saldo tidak mencukupi! (Saldo ${pembeli.nama}: Rp${pembeli.saldo}, Tagihan: Rp$totalHarga)")
            return
        }

        // Jika semua validasi lolos, update data (Sukses)
        kuota -= jumlahBeli
        println("✅ SUKSES: Transaksi sah! ${pembeli.nama} berhasil membeli $jumlahBeli tiket.")
        println("   [UPDATE] Sisa Kuota Event: $kuota | Sisa Saldo ${pembeli.nama}: Rp${pembeli.saldo}")
    }
}

// 3. CLASS PANITIA
class Panitia(val nama: String) {
    fun cekStatusEvent(sistem: SistemTicketing) {
        println("\n[INFO PANITIA] Panitia ${nama} mengecek event ${sistem.namaEvent}. Sisa kuota saat ini: ${sistem.kuota}")
    }
}

// ==========================================
// SIMULASI MAIN FUNCTION
// ==========================================
fun main() {
    println("=== SISTEM TICKETING KONSER BEM ITK ===")
    
    // Inisialisasi Objek
    val eventKonser = SistemTicketing(namaEvent = "Konser Dies Natalis", kuotaAwal = 3, kodePromoValid = "BEMITK2025")
    val panitia = Panitia("Zuda")
    val pembeli1 = Pembeli("Andi", 500000.0)
    val pembeli2 = Pembeli("Budi", 300000.0)
    val pembeli3 = Pembeli("Citra", 500000.0)

    panitia.cekStatusEvent(eventKonser)

    // 1. SIMULASI GAGAL: Aktor menginputkan Kode Promo yang salah
    println("\n>> SIMULASI GAGAL 1 (Promo Salah)")
    eventKonser.prosesPembelian(pembeli1, 1, "PROMOABAL")

    // 2. SIMULASI SUKSES: Transaksi sah, kuota & saldo ter-update
    println("\n>> SIMULASI SUKSES")
    eventKonser.prosesPembelian(pembeli1, 2, "BEMITK2025") 
    // Andi beli 2 tiket (200rb). Sisa kuota event jadi 1. Saldo Andi jadi 300rb.

    // 3. SIMULASI GAGAL: Kuota Habis (Sold Out)
    println("\n>> SIMULASI GAGAL 2 (Sold Out / Kuota Tidak Cukup)")
    eventKonser.prosesPembelian(pembeli2, 2, "BEMITK2025") 
    // Budi mau beli 2, tapi sisa kuota tinggal 1. Harus ditolak oleh sistem.
    
    panitia.cekStatusEvent(eventKonser)
}