/*
 * Story mentions for Instafel forks.
 *
 * Instagram's media parser reads "reel_mentions" with one parseFromJsonParser call per mention.
 * Every parsed mention is handed to instafel.app.media.StoryMentions.mention(), and the media
 * object the parser finally returns to StoryMentions.media(), which files the mentioned
 * @usernames under that story. The story screen shows a small "@" tag from that.
 */
package instafel.patcher.core.patches

import instafel.patcher.core.utils.Log
import instafel.patcher.core.utils.patch.InstafelPatch
import instafel.patcher.core.utils.patch.InstafelTask
import instafel.patcher.core.utils.patch.PInfos

@PInfos.PatchInfo(
    name = "Story Mentions",
    shortname = "story_mentions",
    desc = "Shows which accounts a story mentions",
    isSingle = true
)
class StoryMentionsHook : InstafelPatch() {
    override fun initializeTasks() = mutableListOf<InstafelTask>(
        @PInfos.TaskInfo("Hand parsed mentions and finished stories to StoryMentions")
        object : InstafelTask() {
            override fun execute() {
                val key = Regex("""^\s*const-string(?:/jumbo)?\s+[vp]\d+,\s*"reel_mentions"\s*$""")
                for (file in smaliUtils.getSmaliFilesByName("/")) {
                    if (file.path.contains("/instafel/")) continue
                    val text = file.readText()
                    if (!text.contains("\"reel_mentions\"") || !text.contains("parseFromJsonParser")) continue
                    val content = text.lines().toMutableList()
                    val at = content.indexOfFirst { key.matches(it) }
                    if (at < 0) continue
                    // the parse call for one mention follows the key within a few dozen lines
                    var mentionAt = -1
                    for (j in at + 1 until minOf(content.size, at + 80)) {
                        if (content[j].contains("->parseFromJsonParser(")) {
                            val mr = (j + 1 until minOf(content.size, j + 4)).firstOrNull { content[it].trim().startsWith("move-result-object") }
                            if (mr != null) { mentionAt = mr; break }
                        }
                        if (content[j].trim().startsWith(".end method")) break
                    }
                    if (mentionAt < 0) continue
                    val start = (at downTo 0).first { content[it].trim().startsWith(".method") }
                    val end = (at until content.size).first { content[it].trim() == ".end method" }
                    val returnsObj = !content[start].trim().endsWith(")V")
                    if (!returnsObj) continue
                    // 1) after each parsed mention
                    val r = content[mentionAt].trim().split(Regex("\\s+")).last()
                    val indent = content[mentionAt].takeWhile { it == ' ' }
                    content.add(mentionAt + 1, "\n${indent}invoke-static/range {$r .. $r}, Linstafel/app/media/StoryMentions;->mention(Ljava/lang/Object;)V\n")
                    // 2) before the finished media is returned
                    var n = 0
                    var j = end + 1
                    while (j > start) {
                        val m = Regex("""^(\s*)return-object\s+([vp]\d+)\s*$""").matchEntire(content[j])
                        if (m != null) {
                            val (ind, reg) = m.destructured
                            content.add(j, "${ind}invoke-static/range {$reg .. $reg}, Linstafel/app/media/StoryMentions;->media(Ljava/lang/Object;)V\n")
                            n++
                        }
                        j--
                    }
                    if (n == 0) continue
                    smaliUtils.writeContentIntoFile(file.absolutePath, content)
                    Log.info("Story mentions: ${file.name}, mention register $r, $n return(s)")
                    success("Mentions hooked in ${file.name} ($n return(s))")
                    return
                }
                failure("Media parser with reel_mentions not found.")
            }
        },
    )
}
