package uz.buxdtu.talabaplus

import android.animation.ObjectAnimator
import android.content.ClipData
import android.content.ClipboardManager
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import uz.buxdtu.talabaplus.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var orbitAnimator: ObjectAnimator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyWindowInsets()

        bindContent()
        setUpDebugOverlay()

        if (savedInstanceState == null) {
            EntranceMotion.play(
                listOf(
                    binding.logoStage,
                    binding.tvTitle,
                    binding.tvWelcome,
                    binding.tvTagline,
                    binding.versionChip,
                    binding.deviceCard,
                    binding.tvFooter,
                )
            )
        }
        Log.d(TAG, "onCreate")
    }

    private fun bindContent() {
        binding.tvTitle.text = getString(R.string.app_name)
        binding.tvWelcome.text = getString(R.string.welcome)
        binding.tvVersion.text = getString(R.string.version_format, BuildConfig.VERSION_NAME)

        val device = DeviceInfo.fromBuild()
        val unknown = getString(R.string.unknown_value)
        binding.tvManufacturer.text = device.manufacturer.ifEmpty { unknown }
        binding.tvModel.text = device.model.ifEmpty { unknown }
        binding.tvApi.text = getString(R.string.api_format, device.sdkInt, device.release.ifEmpty { unknown })

        binding.tvFooter.text = getString(R.string.lab_footer, BuildConfig.BUILD_TYPE)
    }

    /** Debug yig'mada pastki-o'ng burchakda ekran nomi; bosilsa nusxa olinadi. Release'da ko'rinmaydi. */
    private fun setUpDebugOverlay() {
        binding.tvDebugScreen.isVisible = BuildConfig.DEBUG
        if (!BuildConfig.DEBUG) return
        binding.tvDebugScreen.text = SCREEN_NAME
        binding.tvDebugScreen.setOnClickListener {
            val clipboard = getSystemService(ClipboardManager::class.java)
            clipboard?.setPrimaryClip(ClipData.newPlainText(SCREEN_NAME, SCREEN_NAME))
            Toast.makeText(this, R.string.copied, Toast.LENGTH_SHORT).show()
        }
    }

    private fun applyWindowInsets() {
        val basePadding = binding.content.paddingTop
        val debugMargin = resources.getDimensionPixelSize(R.dimen.space_12)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            binding.content.updatePadding(
                left = basePadding + bars.left,
                top = basePadding + bars.top,
                right = basePadding + bars.right,
                bottom = basePadding + bars.bottom,
            )
            binding.tvDebugScreen.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                rightMargin = debugMargin + bars.right
                bottomMargin = debugMargin + bars.bottom
            }
            insets
        }
    }

    override fun onStart() {
        super.onStart()
        orbitAnimator = EntranceMotion.startOrbit(binding.ivOrbit)
        Log.d(TAG, "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause")
    }

    override fun onStop() {
        orbitAnimator?.cancel()
        orbitAnimator = null
        super.onStop()
        Log.d(TAG, "onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy")
    }

    companion object {
        private const val TAG = "TalabaPlus"
        private const val SCREEN_NAME = "MainActivity"
    }
}
