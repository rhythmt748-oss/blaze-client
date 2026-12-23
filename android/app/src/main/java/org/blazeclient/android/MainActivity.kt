package org.blazeclient.android

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.text.InputType
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.json.JSONObject
import java.net.URL
import java.net.HttpURLConnection
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val worker = Executors.newSingleThreadExecutor()
    private lateinit var status: TextView
    private lateinit var versionsList: LinearLayout
    private lateinit var selectedVersion: TextView
    private lateinit var accountStatus: TextView
    private var selectedId: String? = null
    private val preferences by lazy { getSharedPreferences("blaze_client", MODE_PRIVATE) }

    private val screenBackground = Color.rgb(20, 17, 18)
    private val accent = Color.rgb(255, 105, 45)
    private val panel = Color.rgb(39, 32, 33)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = screenBackground
        window.navigationBarColor = screenBackground

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 20)
            setBackgroundColor(screenBackground)
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        val title = TextView(this).apply {
            text = "🔥 BLAZE CLIENT"
            textSize = 28f
            setTextColor(accent)
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "MINECRAFT: JAVA EDITION"
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY)
            setPadding(0, 8, 0, 24)
        }
        val accountHeading = sectionHeading("PLAYER PROFILE")
        accountStatus = TextView(this).apply {
            textSize = 15f
            setTextColor(Color.WHITE)
            setPadding(4, 8, 4, 12)
        }
        val addProfile = Button(this).apply {
            text = "ADD OFFLINE PROFILE"
            setTextColor(Color.WHITE)
            setBackgroundColor(accent)
            setOnClickListener { showAddOfflineProfileDialog() }
        }
        status = TextView(this).apply {
            text = "Loading Minecraft version catalog…"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(4, 16, 4, 16)
        }
        selectedVersion = TextView(this).apply {
            text = "Selected version: none"
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(4, 8, 4, 16)
        }
        val refresh = Button(this).apply {
            text = "REFRESH VERSIONS"
            setTextColor(Color.WHITE)
            setBackgroundColor(accent)
            setOnClickListener { loadVersions() }
        }
        val section = sectionHeading("AVAILABLE RELEASES")
        versionsList = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        val note = TextView(this).apply {
            text = "Development preview: offline profiles are stored on this device. Microsoft sign-in, downloading Minecraft files, installing an ARM64 Java runtime, and launching the game are not implemented yet."
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(4, 24, 4, 12)
        }

        content.addView(title)
        content.addView(subtitle)
        content.addView(accountHeading)
        content.addView(accountStatus)
        content.addView(addProfile)
        content.addView(status)
        content.addView(selectedVersion)
        content.addView(refresh)
        content.addView(section)
        content.addView(versionsList)
        content.addView(note)
        scroll.addView(content)
        root.addView(scroll)
        setContentView(root)
        refreshAccountStatus()
        loadVersions()
    }

    private fun sectionHeading(label: String) = TextView(this).apply {
        text = label
        textSize = 13f
        setTextColor(accent)
        setPadding(4, 20, 4, 8)
    }

    private fun refreshAccountStatus() {
        val username = preferences.getString("offline_username", null)
        accountStatus.text = if (username.isNullOrBlank()) {
            "No player profile selected"
        } else {
            "Offline profile: $username"
        }
    }

    private fun showAddOfflineProfileDialog() {
        val input = EditText(this).apply {
            hint = "Enter a username"
            inputType = InputType.TYPE_CLASS_TEXT
            setSingleLine(true)
            setText(preferences.getString("offline_username", ""))
        }
        AlertDialog.Builder(this)
            .setTitle("Add offline profile")
            .setMessage("Choose a local player name (3–16 letters, numbers, or underscores).")
            .setView(input)
            .setNegativeButton("CANCEL", null)
            .setPositiveButton("SAVE") { _, _ ->
                val username = input.text.toString().trim()
                if (username.matches(Regex("[A-Za-z0-9_]{3,16}"))) {
                    preferences.edit().putString("offline_username", username).apply()
                    refreshAccountStatus()
                    status.text = "Saved offline profile. This profile is local and does not sign in to Microsoft."
                } else {
                    AlertDialog.Builder(this)
                        .setTitle("Invalid username")
                        .setMessage("Use 3–16 characters: letters, numbers, or underscores.")
                        .setPositiveButton("OK", null)
                        .show()
                }
            }
            .show()
    }

    private fun loadVersions() {
        status.text = "Connecting to the official Minecraft version catalog…"
        versionsList.removeAllViews()
        worker.execute {
            var connection: HttpURLConnection? = null
            try {
                connection = (URL("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json").openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15000
                    readTimeout = 15000
                    requestMethod = "GET"
                }
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                val manifest = JSONObject(body)
                val latest = manifest.getJSONObject("latest").getString("release")
                val versions = manifest.getJSONArray("versions")
                val releases = mutableListOf<Pair<String, String>>()
                for (i in 0 until versions.length()) {
                    val item = versions.getJSONObject(i)
                    if (item.optString("type") == "release") {
                        releases.add(item.getString("id") to item.getString("url"))
                        if (releases.size >= 30) break
                    }
                }
                runOnUiThread {
                    status.text = "Connected • Latest release: $latest"
                    releases.forEach { (id, _) ->
                        val button = Button(this).apply {
                            text = if (id == latest) "★  $id  (LATEST)" else id
                            isAllCaps = false
                            textSize = 15f
                            setTextColor(Color.WHITE)
                            setBackgroundColor(if (id == selectedId) accent else panel)
                            setOnClickListener {
                                selectedId = id
                                selectedVersion.text = "Selected version: $id"
                                status.text = "Selected $id. Game installation is the next development step."
                                loadVersionsButtonColors()
                            }
                        }
                        versionsList.addView(button, LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = 6 })
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    status.text = "Could not load versions. Check your internet connection and tap Refresh."
                }
            } finally {
                connection?.disconnect()
            }
        }
    }

    private fun loadVersionsButtonColors() {
        for (i in 0 until versionsList.childCount) {
            val view = versionsList.getChildAt(i)
            if (view is Button) {
                val id = view.text.toString().removePrefix("★  ").removeSuffix("  (LATEST)")
                view.setBackgroundColor(if (id == selectedId) accent else panel)
            }
        }
    }

    override fun onDestroy() {
        worker.shutdownNow()
        super.onDestroy()
    }
}
