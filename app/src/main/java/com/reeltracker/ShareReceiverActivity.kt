package com.reeltracker

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast

class ShareReceiverActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val raw = intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
        val normalizedLink = InstagramLinkParser.extractFromText(raw)

        if (intent.action == Intent.ACTION_SEND && normalizedLink != null) {
            val prefs = getSharedPreferences("shared_reels", MODE_PRIVATE)
            val links = prefs.getStringSet("links", emptySet()).orEmpty().toMutableSet()
            links.add(normalizedLink)
            prefs.edit().putStringSet("links", links).apply()
            Toast.makeText(this, "Reels bağlantısı arşiv listesine eklendi.", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(this, "Geçerli bir Instagram Reels bağlantısı bulunamadı.", Toast.LENGTH_LONG).show()
        }
        startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP))
        finish()
    }
}
