package com.gramawaste.tracker.ui.screen

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.database.FirebaseDatabase
import com.gramawaste.tracker.MainActivity
import com.gramawaste.tracker.R
import com.gramawaste.tracker.databinding.ActivitySplashBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    companion object {
        private const val SPLASH_DELAY_MS = 3000L  // 3 seconds
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Hide system UI for immersive splash
        window.decorView.systemUiVisibility = (
                android.view.View.SYSTEM_UI_FLAG_FULLSCREEN or
                        android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                        android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                )

        startAnimations()
        initFirebase()
        navigateAfterDelay()
    }

    // ─────────────────────────────────────────
    // Animations
    // ─────────────────────────────────────────
    private fun startAnimations() {
        // Logo bounce-in animation
        /*val bounceIn = AnimationUtils.loadAnimation(this, R.anim.bounce_in)
        binding.ivAppLogo.startAnimation(bounceIn)

        // App name fade-in (delayed)
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in_up)
        fadeIn.startOffset = 500
        binding.tvAppName.startAnimation(fadeIn)

        // Tagline fade-in (more delayed)
        val fadeIn2 = AnimationUtils.loadAnimation(this, R.anim.fade_in_up)
        fadeIn2.startOffset = 900
        binding.tvTagline.startAnimation(fadeIn2)

        // Kannada subtitle
        val fadeIn3 = AnimationUtils.loadAnimation(this, R.anim.fade_in_up)
        fadeIn3.startOffset = 1200
        binding.tvKannadaSubtitle.startAnimation(fadeIn3)

        // Loading bar slide-in
        val slideIn = AnimationUtils.loadAnimation(this, R.anim.slide_in_bottom)
        slideIn.startOffset = 1500
        binding.progressBarLoading.startAnimation(slideIn)
        binding.tvLoading.startAnimation(slideIn)

        // Swachh Bharat badge
        val fadeIn4 = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        fadeIn4.startOffset = 1800
        binding.tvSwachhBharat.startAnimation(fadeIn4)*/
    }

    // ─────────────────────────────────────────
    // Firebase Warm-up
    // ─────────────────────────────────────────
    private fun initFirebase() {
        // Enable offline persistence
        try {
            FirebaseDatabase.getInstance().setPersistenceEnabled(true)
        } catch (e: Exception) {
            // Already initialized
        }

        // Pre-warm Firebase connection
        val db = FirebaseDatabase.getInstance().reference
        db.child("tractor_location").keepSynced(true)
        db.child("blackspots").keepSynced(true)
    }

    // ─────────────────────────────────────────
    // Navigate to MainActivity
    // ─────────────────────────────────────────
    private fun navigateAfterDelay() {
        lifecycleScope.launch {
            // Update loading text progressively
            delay(1000)
            binding.tvLoading.text = "ಫೈರ್‌ಬೇಸ್ ಸಂಪರ್ಕ ಸ್ಥಾಪಿಸಲಾಗುತ್ತಿದೆ..."

            delay(800)
            binding.tvLoading.text = "ನಕ್ಷೆ ಲೋಡ್ ಆಗುತ್ತಿದೆ..."

            delay(700)
            binding.tvLoading.text = "ಸಿದ್ಧ! ✅"

            delay(500)

            // Navigate to MainActivity
            val intent = Intent(this@SplashActivity, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)

            // Slide transition
           // overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            finish()
        }
    }
}
