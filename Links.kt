package com.arc.academia.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

fun openUrl(ctx: Context, url: String): Boolean {
    return try {
        val i = Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(i)
        true
    } catch (e: ActivityNotFoundException) {
        false
    } catch (e: Exception) {
        false
    }
}

fun extractUrl(text: String): String {
    val m = Regex("https?://\\S+").find(text) ?: return ""
    return m.value.trimEnd('.', ',', ')', ']', '"', '\'')
}

fun ytSearch(q: String): String = "https://www.youtube.com/results?search_query=" + Uri.encode(q)
fun googleSearch(q: String): String = "https://www.google.com/search?q=" + Uri.encode(q)

const val CLAUDE_PROJECTS_URL = "https://claude.ai/projects"
