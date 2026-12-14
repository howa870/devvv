/*
 * View Once patch for Instafel forks (written from scratch).
 *
 * Instagram parses each disappearing photo/video and voice message into a model from JSON that has
 * "view_mode" and "seen_count". Before those parsers return, the model is handed to
 * instafel.app.features.ViewOnce, which makes it permanent when the switch is on.
 */

package instafel.patcher.core.patches

import instafel.patcher.core.utils.Log
import instafel.patcher.core.utils.patch.InstafelPatch
import instafel.patcher.core.utils.patch.InstafelTask
import instafel.patcher.core.utils.patch.PInfos

@PInfos.PatchInfo(
    name = "View Once",
    shortname = "view_once",
    desc = "Adds a switch that keeps view-once photos and voice messages replayable",
    isSingle = true
)
class ViewOncePatch : InstafelPatch() {

    override fun initializeTasks() = mutableListOf<InstafelTask>(

        @PInfos.TaskInfo("Hand parsed media models to the view-once switch")
        object : InstafelTask() {
            override fun execute() {
                val returnObject = Regex("""^return-object ([vp]\d+)$""")
                var done = 0
                for (file in smaliUtils.getSmaliFilesByName("/")) {
                    val path = file.absolutePath
                    if (!path.endsWith(".smali") || path.contains("/instafel/")) continue
                    val raw = file.readText()
                    if (!raw.contains("\"view_mode\"") || !raw.contains("\"seen_count\"")) continue
                    if (raw.contains("features/ViewOnce;->keep")) { done++; continue }

                    val content = raw.lines().toMutableList()
                    val start = content.indexOfFirst {
                        it.startsWith(".method") && it.contains(" unsafeParseFromJson(")
                    }
                    if (start < 0) continue
                    val end = (start until content.size).firstOrNull { content[it].trim() == ".end method" } ?: continue
                    val body = content.subList(start, end)
                    if (body.none { it.contains("\"view_mode\"") } || body.none { it.contains("\"seen_count\"") }) continue

                    // bottom-up, so earlier line numbers stay valid; /range works for any register
                    for (i in end downTo start) {
                        val register = returnObject.find(content[i].trim())?.groupValues?.get(1) ?: continue
                        content.add(
                            i,
                            "    invoke-static/range {$register .. $register}, " +
                                "Linstafel/app/features/ViewOnce;->keep(Ljava/lang/Object;)V\n"
                        )
                    }
                    smaliUtils.writeContentIntoFile(path, content)
                    Log.info("View-once switch added in ${file.name}")
                    done++
                }
                if (done == 0) { failure("View-once media parsers not found."); return }
                success("View-once switch added to $done parser(s).")
            }
        }
    )
}
