package com.example.shizukudemo

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.shizukudemo.databinding.ActivityMainBinding
import rikka.shizuku.Shizuku

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    companion object {
        private const val SHIZUKU_PERMISSION_REQUEST_CODE = 1001
    }

    // Dipanggil ketika binder Shizuku berhasil terhubung (Shizuku baru dijalankan/app baru dibuka)
    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        runOnUiThread { updateStatus() }
    }

    // Dipanggil ketika Shizuku berhenti/service mati
    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        runOnUiThread { updateStatus() }
    }

    // Dipanggil setelah user menjawab dialog izin Shizuku
    private val permissionResultListener =
        Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
            if (requestCode == SHIZUKU_PERMISSION_REQUEST_CODE) {
                runOnUiThread {
                    val granted = grantResult == PackageManager.PERMISSION_GRANTED
                    binding.tvOutput.text = if (granted) {
                        "Izin Shizuku diberikan."
                    } else {
                        "Izin Shizuku ditolak."
                    }
                    updateStatus()
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // "Sticky" listener: langsung dipanggil jika binder sudah tersedia saat listener didaftarkan
        Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
        Shizuku.addBinderDeadListener(binderDeadListener)
        Shizuku.addRequestPermissionResultListener(permissionResultListener)

        binding.btnRequestPermission.setOnClickListener { requestShizukuPermission() }
        binding.btnRunId.setOnClickListener { runShellCommand(arrayOf("sh", "-c", "id")) }
        binding.btnRunPmList.setOnClickListener {
            runShellCommand(arrayOf("sh", "-c", "pm list packages"))
        }

        updateStatus()
    }

    override fun onDestroy() {
        super.onDestroy()
        Shizuku.removeBinderReceivedListener(binderReceivedListener)
        Shizuku.removeBinderDeadListener(binderDeadListener)
        Shizuku.removeRequestPermissionResultListener(permissionResultListener)
    }

    /** Mengecek apakah service Shizuku sedang berjalan & apakah izin sudah diberikan. */
    private fun updateStatus() {
        val isRunning = Shizuku.pingBinder()
        binding.tvStatus.text = when {
            !isRunning -> getString(R.string.status_not_running)
            hasShizukuPermission() -> getString(R.string.status_running_granted)
            else -> getString(R.string.status_running_no_permission)
        }
    }

    private fun hasShizukuPermission(): Boolean {
        return try {
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        } catch (e: Exception) {
            false
        }
    }

    private fun requestShizukuPermission() {
        if (!Shizuku.pingBinder()) {
            binding.tvOutput.text = "Shizuku belum berjalan. Buka & aktifkan aplikasi Shizuku dulu."
            return
        }
        if (hasShizukuPermission()) {
            binding.tvOutput.text = "Izin sudah diberikan sebelumnya."
            updateStatus()
            return
        }
        Shizuku.requestPermission(SHIZUKU_PERMISSION_REQUEST_CODE)
    }

    /** Menjalankan perintah shell dengan hak akses Shizuku (identitas shell/ADB). */
    private fun runShellCommand(command: Array<String>) {
        if (!Shizuku.pingBinder()) {
            binding.tvOutput.text = "Shizuku belum berjalan."
            return
        }
        if (!hasShizukuPermission()) {
            binding.tvOutput.text = "Izin Shizuku belum diberikan. Tekan tombol \"Minta Izin Shizuku\" dulu."
            return
        }
        try {
            val output = ShizukuShellUtils.exec(command)
            binding.tvOutput.text = output
        } catch (e: Exception) {
            binding.tvOutput.text = "Gagal menjalankan perintah: ${e.message}"
        }
    }
}
