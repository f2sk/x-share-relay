package com.f2sk.xrelay

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast

/**
 * 共有されたテキストをXの投稿画面へ渡し直す。
 * YouTubeは FLAG_ACTIVITY_NEW_DOCUMENT 付きでXを起動し、Xが本文を取りこぼすため、
 * 新しいIntentを作って NEW_TASK だけで起動する。
 */
class RelayActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val text = intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString().orEmpty()
        if (text.isBlank()) {
            Toast.makeText(this, "共有された文字列が空です", Toast.LENGTH_SHORT).show()
        } else {
            forward(withTitle(shortenYouTube(text)))
        }
        finish() // NoDisplay のため onCreate 内で必ず終了する
    }

    /** 本文中のYouTubeのURLから追跡用の si を外し、動画と配信は youtu.be の短縮形にする */
    private fun shortenYouTube(text: String): String =
        Regex("https?://(?:(?:www|m)\\.)?(?:youtube\\.com|youtu\\.be)/\\S+").replace(text) { shortenUrl(it.value) }

    private fun shortenUrl(url: String): String {
        val uri = Uri.parse(url)
        val path = uri.pathSegments
        // 短縮形にできる動画ID。ショートや再生リスト等は null（元の形のまま si だけ外す）
        val id = when {
            uri.host == "youtu.be" -> path.firstOrNull()
            path.firstOrNull() == "watch" -> uri.getQueryParameter("v")
            path.firstOrNull() == "live" -> path.getOrNull(1)
            else -> null
        }
        val out = if (id != null) Uri.Builder().scheme("https").authority("youtu.be").appendPath(id)
                  else uri.buildUpon().clearQuery()
        for (name in uri.queryParameterNames) {
            if (name == "si" || (id != null && name == "v")) continue
            out.appendQueryParameter(name, uri.getQueryParameter(name))
        }
        return out.build().toString()
    }

    /** YouTubeは動画タイトルを件名に入れてくる。Xは件名を無視するので「タイトル URL」にまとめる */
    private fun withTitle(text: String): String {
        val title = intent.getCharSequenceExtra(Intent.EXTRA_SUBJECT)?.toString()?.trim().orEmpty()
        return if (title.isEmpty() || text.contains(title)) text else "$title $text"
    }

    private fun forward(text: String) {
        val send = Intent(Intent.ACTION_SEND).setType("text/plain")
            .setClassName("com.twitter.android", "com.twitter.composer.ComposerActivity")
            .putExtra(Intent.EXTRA_TEXT, text)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            startActivity(send)
        } catch (e: ActivityNotFoundException) {
            // Xの更新で入口の名前が変わった場合などは投稿用URLで開く
            val web = Uri.parse("https://x.com/intent/post?text=" + Uri.encode(text))
            startActivity(Intent(Intent.ACTION_VIEW, web).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
}
