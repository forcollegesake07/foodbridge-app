package com.example.foodbridge

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var myWebView: WebView
    private lateinit var bottomNav: BottomNavigationView
    private var doubleBackToExitPressedOnce = false // Flag for the "Double Back" logic

    private val URL_LOGIN = "https://foodbridge.qzz.io/login.html"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        myWebView = findViewById(R.id.myWebView)
        bottomNav = findViewById(R.id.bottom_navigation)

        // Enable JavaScript
        myWebView.settings.javaScriptEnabled = true
        myWebView.settings.domStorageEnabled = true
        myWebView.settings.userAgentString = "AndroidApp"

        myWebView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                if (url == null) return

                // --- 1. LOGIN PAGE ---
                if (url.contains("login")) {
                    bottomNav.visibility = View.GONE
                    myWebView.evaluateJavascript(
                        "document.querySelector('nav').style.display = 'none'; " +
                                "var c = document.querySelector('.pt-24'); if(c) { c.classList.remove('pt-24'); c.style.paddingTop='20px'; }",
                        null
                    )
                }
                // --- 2. DASHBOARD (APP MODE) ---
                else if (url.contains("restaurant") || url.contains("orphanages")) {
                    bottomNav.visibility = View.VISIBLE

                    // DYNAMIC THEME (Green vs Orange)
                    if (url.contains("orphanages")) {
                        val greenStateList = ContextCompat.getColorStateList(this@MainActivity, R.color.nav_item_colors_green)
                        val greenBaseColor = ContextCompat.getColorStateList(this@MainActivity, R.color.brand_green)
                        bottomNav.itemIconTintList = greenStateList
                        bottomNav.itemTextColor = greenStateList
                        bottomNav.itemRippleColor = greenBaseColor
                    } else {
                        val orangeStateList = ContextCompat.getColorStateList(this@MainActivity, R.color.nav_item_colors)
                        val orangeBaseColor = ContextCompat.getColorStateList(this@MainActivity, R.color.brand_orange)
                        bottomNav.itemIconTintList = orangeStateList
                        bottomNav.itemTextColor = orangeStateList
                        bottomNav.itemRippleColor = orangeBaseColor
                    }

                    // INJECT JS: Clean UI
                    myWebView.evaluateJavascript(
                        """
                        var sb = document.getElementById('sidebar'); if(sb) sb.style.display = 'none';
                        var backdrop = document.getElementById('sidebar-backdrop'); if(backdrop) backdrop.style.display = 'none';
                        var mh = document.querySelector('.md\\:hidden.fixed.top-0'); if(mh) mh.style.display = 'none';
                        var main = document.getElementById('main-scroll-container');
                        if(main) { main.classList.remove('pt-20'); main.style.paddingTop = '10px'; main.style.paddingBottom = '80px'; }
                        var detailForm = document.querySelector('#tab-details form');
                        if(detailForm && !document.getElementById('app-logout-btn')) {
                            var btn = document.createElement('button');
                            btn.id = 'app-logout-btn'; btn.type = 'button';
                            btn.className = 'w-full mt-6 py-4 bg-red-50 text-red-500 font-bold text-base md:text-lg rounded-xl hover:bg-red-100 transition-all shadow-sm flex items-center justify-center gap-2';
                            btn.innerHTML = '<i class="fa-solid fa-right-from-bracket"></i> Sign Out';
                            btn.onclick = function() { logout(); };
                            detailForm.appendChild(btn);
                        }
                        """.trimIndent(), null
                    )
                }
                // --- 3. OTHER PAGES ---
                else {
                    bottomNav.visibility = View.GONE
                    myWebView.evaluateJavascript(
                        "document.querySelector('nav').style.display = 'none'; " +
                                "var c = document.querySelector('.pt-24'); if(c) { c.classList.remove('pt-24'); c.style.paddingTop='20px'; }",
                        null
                    )
                }
            }
        }

        myWebView.loadUrl(URL_LOGIN)

        bottomNav.setOnItemSelectedListener { item ->
            val currentUrl = myWebView.url ?: ""
            if (currentUrl.contains("restaurant") || currentUrl.contains("orphanages")) {
                when (item.itemId) {
                    R.id.nav_overview -> myWebView.evaluateJavascript("switchTab('overview')", null)
                    R.id.nav_alerts -> myWebView.evaluateJavascript("switchTab('alerts')", null)
                    R.id.nav_history -> myWebView.evaluateJavascript("switchTab('history')", null)
                    R.id.nav_details -> myWebView.evaluateJavascript("switchTab('details')", null)
                }
                true
            } else {
                myWebView.loadUrl(URL_LOGIN)
                true
            }
        }
    }

    // =========================================================
    //  THE FIXED "SMART BACK BUTTON" LOGIC
    // =========================================================
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        val currentUrl = myWebView.url ?: ""

        // CASE 1: DASHBOARD MODE (Restaurant or Orphanage)
        if (currentUrl.contains("restaurant") || currentUrl.contains("orphanages")) {
            // Logic: If double pressed, exit. If single pressed, force reset to Overview.

            if (doubleBackToExitPressedOnce) {
                super.onBackPressed() // Actually close the app
                return
            }

            // Force switch to Overview (Visual + Internal)
            this.doubleBackToExitPressedOnce = true
            Toast.makeText(this, "Press back again to exit", Toast.LENGTH_SHORT).show()

            // This fixes the "desync": We tell both Android AND the Website to go to Overview
            bottomNav.selectedItemId = R.id.nav_overview
            myWebView.evaluateJavascript("switchTab('overview')", null)

            // Reset the flag after 2 seconds
            Handler(Looper.getMainLooper()).postDelayed({
                doubleBackToExitPressedOnce = false
            }, 2000)
        }

        // CASE 2: NORMAL WEBPAGES (Terms, Google Login, etc.)
        else if (myWebView.canGoBack()) {
            myWebView.goBack() // Go back in history (e.g. Terms -> Login)
        }

        // CASE 3: STUCK? (No history, not dashboard) -> Force Login
        else if (!currentUrl.contains("login.html")) {
            myWebView.loadUrl(URL_LOGIN)
        }

        // CASE 4: ROOT (Login Page with no history) -> Close App
        else {
            super.onBackPressed()
        }
    }
}