/*
 * Reel cache capture patch for Instafel forks.
 *
 * Instagram keeps every user's story tray entry in com.instagram.reels.store.ReelResponseCache as
 * it loads them (REST: /feed/reels_tray/, /feed/user/<id>/story/, highlights). The cache's add
 * method takes (String key, List items, boolean). We hand that list to venista MediaCapture, which
 * serializes each reel (a Pando tree) to JSON and keeps it — the owner, the story media with its
 * tappable mentions and expiry, and a broadcast object when the user is live. Resolving from our
 * stored JSON survives Instagram's model-class reshuffles, unlike the old live-model finders.
 */

package instafel.patcher.core.patches

import instafel.patcher.core.utils.Log
import instafel.patcher.core.utils.patch.InstafelPatch
import instafel.patcher.core.utils.patch.InstafelTask
import instafel.patcher.core.utils.patch.PInfos

@PInfos.PatchInfo(
    name = "Reel Cache Capture",
    shortname = "reel_cache_capture",
    desc = "Captures stories and live broadcasts from Instagram's own reel cache as JSON",
    isSingle = true
)
class ReelCacheCapture : InstafelPatch() {

    override fun initializeTasks() = mutableListOf<InstafelTask>(

        @PInfos.TaskInfo("Hook the reel cache's add method")
        object : InstafelTask() {
            override fun execute() {
                // official 460 keeps the class name but under …/reels/store/responsecache/
                val files = smaliUtils.getSmaliFilesByName("ReelResponseCache.smali")
                    .filter { it.absolutePath.replace('\\', '/').endsWith("/reels/store/responsecache/ReelResponseCache.smali") }
                if (files.size != 1) {
                    // fail-soft: a future Instagram version may rename/move this. Don't break the whole
                    // build — skip capture (reports will show cache.reel=0 so we notice) and move on.
                    Log.info("ReelResponseCache not found (${files.size}); skipping reel capture (app still builds).")
                    success("Reel cache class not found on this base; capture skipped.")
                    return
                }
                val file = files.first()
                val content = smaliUtils.getSmaliFileContent(file.absolutePath).toMutableList()

                // the add method: (String key, List items, boolean). Its obfuscated name varies, so
                // match by descriptor, not name.
                val sig = "(Ljava/lang/String;Ljava/util/List;Z)V"
                val mStart = content.indexOfFirst {
                    val t = it.trim()
                    t.startsWith(".method") && t.endsWith(sig)
                }
                if (mStart < 0) {
                    Log.info("No add method $sig in ReelResponseCache; skipping reel capture (app still builds).")
                    success("Reel cache add method not found on this base; capture skipped.")
                    return
                }
                val mEnd = (mStart until content.size).firstOrNull { content[it].trim() == ".end method" }
                    ?: run { failure("Add method is unterminated."); return }
                val body = content.subList(mStart, mEnd)
                if (body.any { it.contains("MediaCapture;->considerReels") }) {
                    success("Already patched, skipping.")
                    return
                }

                // instance method: p0=this, p1=String key, p2=List items, p3=boolean
                val first = (mStart + 1 until mEnd).firstOrNull {
                    val t = content[it].trim()
                    t.isNotEmpty() && !t.startsWith(".") && !t.startsWith("#") && !t.startsWith(":")
                } ?: run { failure("Add method has no code."); return }

                val call = "    invoke-static {p2}, Lvenista/app/features/MediaCapture;->considerReels(Ljava/util/List;)V\n"
                content.add(first, call)
                smaliUtils.writeContentIntoFile(file.absolutePath, content)
                Log.info("Reel cache capture added in ${file.name} before line ${first + 1}")
                success("Every cached reel now reaches MediaCapture.")
            }
        }
    )
}
