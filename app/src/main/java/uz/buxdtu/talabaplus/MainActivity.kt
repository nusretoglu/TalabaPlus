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
import uz.buxdtu.talabaplus.model.Fan
import uz.buxdtu.talabaplus.model.NamunaMalumot
import uz.buxdtu.talabaplus.util.GpaCalculator
import java.util.Calendar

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
        bindStudent()
        bindResults()
        setUpDebugOverlay()

        if (savedInstanceState == null) {
            EntranceMotion.play(
                listOf(
                    binding.logoStage,
                    binding.tvTitle,
                    binding.tvWelcome,
                    binding.tvTagline,
                    binding.versionChip,
                    binding.studentCard,
                    binding.resultCard,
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

    /** 1-daraja: talaba ma'lumotlari, yosh va 3 ta fanning oddiy o'rtachasi. */
    private fun bindStudent() {
        val talaba = NamunaMalumot.talaba
        val joriyYil = Calendar.getInstance().get(Calendar.YEAR)
        val yosh = GpaCalculator.yosh(talaba.tugilganYil, joriyYil)
        val (b1, b2, b3) = NamunaMalumot.kiritishlar.map { GpaCalculator.ballgaOgir(it.ballMatni) ?: 0 }
        val oddiyOrtacha = GpaCalculator.formatla(GpaCalculator.oddiyOrtacha(b1, b2, b3))

        val xulosa = getString(R.string.student_summary, talaba.ism, talaba.familiya, yosh, oddiyOrtacha)
        binding.tvStudentSummary.text = xulosa
        binding.tvStudentDetails.text = getString(
            R.string.student_details,
            talaba.kurs,
            talaba.guruh,
            GpaCalculator.telefonMatni(talaba, getString(R.string.phone_missing)),
        )
        Log.d(TAG, xulosa)
    }

    /** 2- va 3-daraja: xavfsiz o'girish, vaznli o'rtacha, shkalalar, stipendiya va jadval. */
    private fun bindResults() {
        var notogriSoni = 0
        val fanlar = NamunaMalumot.kiritishlar.map { kiritish ->
            val ball: Int? = GpaCalculator.ballgaOgir(kiritish.ballMatni)
            if (ball == null) notogriSoni++
            Fan(kiritish.nomi, kiritish.kredit, ball ?: 0)
        }
        val ortacha = GpaCalculator.vaznliOrtacha(fanlar)
        val jadval = GpaCalculator.jadval(fanlar)
        val natija = getString(
            R.string.result_values,
            GpaCalculator.formatla(ortacha),
            GpaCalculator.formatla(GpaCalculator.beshBallik(ortacha), 1),
            GpaCalculator.formatla(GpaCalculator.tortBallik(ortacha)),
        )
        val stipendiya = if (GpaCalculator.stipendiyaBormi(fanlar)) R.string.yes else R.string.no

        binding.tvTable.text = jadval
        binding.tvResult.text = natija
        binding.tvInvalid.isVisible = notogriSoni > 0
        binding.tvInvalid.text = getString(R.string.result_invalid, notogriSoni)
        binding.tvScholarship.text = getString(R.string.result_scholarship, getString(stipendiya))

        (jadval.lines() + natija.lines() + binding.tvInvalid.text + binding.tvScholarship.text)
            .forEach { Log.d(TAG, it.toString()) }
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
        // Debug yorlig'i oxirgi qatorni yopib qo'ymasligi uchun qo'shimcha joy
        val debugSpace = if (BuildConfig.DEBUG) resources.getDimensionPixelSize(R.dimen.space_32) else 0
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            // Yuqori inset ildizda: surilgan kontent holat paneli ostiga kirmaydi
            binding.root.updatePadding(top = bars.top)
            binding.content.updatePadding(
                left = basePadding + bars.left,
                right = basePadding + bars.right,
                bottom = basePadding + bars.bottom + debugSpace,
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
