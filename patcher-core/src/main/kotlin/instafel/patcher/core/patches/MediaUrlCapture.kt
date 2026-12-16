/*
 * Media URL Capture patch for Instafel forks.
 *
 * Every network request Instagram makes is built by TigonRequestBuilder(method, url). This patch
 * hands each address to venista.app.media.UrlCatalog, which keeps the links to photos, video and
 * audio so the Media saver can download them on demand.
 */

package instafel.patcher.core.patches

import instafel.patcher.core.utils.Log
import instafel.patcher.core.utils.patch.InstafelPatch
import instafel.patcher.core.utils.patch.InstafelTask
import instafel.patcher.core.utils.patch.PInfos

@PInfos.PatchInfo(
    name = "Media URL Capture",
    shortname = "media_url_capture",
    desc = "Records the media links Instagram loads so the Media saver can download them",
    isSingle = true
)
class MediaUrlCapture : InstafelPatch() {

    override fun initializeTasks() = mutableListOf<InstafelTask>(

        @PInfos.TaskInfo("Capture addresses in the request builder")
        object : InstafelTask() {
            override fun execute() {
                val files = smaliUtils.getSmaliFilesByName("TigonRequestBuilder")
                    .filter { it.name == "TigonRequestBuilder.smali" }
                if (files.size != 1) {
                    failure("Expected one TigonRequestBuilder class, found ${files.size}.")
                    return
                }
                val file = files.first()
                val content = smaliUtils.getSmaliFileContent(file.absolutePath).toMutableList()
                if (content.any { it.contains("UrlCatalog;->record") }) { success("Already patched, skipping."); return }

                val ctor = content.indexOfFirst {
                    it.trim() == ".method public constructor <init>(Ljava/lang/String;Ljava/lang/String;)V"
                }
                if (ctor < 0) { failure("Request constructor (method, url) not found."); return }

                // first real instruction of the constructor; p0 = this, p1 = method, p2 = url
                val first = (ctor + 1 until content.size).firstOrNull {
                    val t = content[it].trim()
                    t.isNotEmpty() && !t.startsWith(".") && !t.startsWith("#") && !t.startsWith(":")
                } ?: run { failure("Request constructor has no code."); return }

                content.add(
                    first,
                    "    invoke-static {p2}, Lvenista/app/media/UrlCatalog;->record(Ljava/lang/String;)V\n\n" +
                        "    invoke-static {p1, p2}, Lvenista/app/trace/Trace;->http(Ljava/lang/String;Ljava/lang/String;)V\n"
                )
                smaliUtils.writeContentIntoFile(file.absolutePath, content)
                Log.info("URL capture added in ${file.name} before line ${first + 1}")
                success("Every request address now reaches the media catalog.")
            }
        }
    )
}
