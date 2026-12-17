package app.template.patches.chat

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private val ids = setOf(
    "live_chat_input_action_panel",
    "immersive_live_chat_overlay_container",
    "immersive_live_scrim_top",
)

@Suppress("unused")
val hideLiveChatPatch = resourcePatch(
    name = "Hide immersive live chat",
    description = "Hides the live chat overlay and input box.",
    default = true
) {
    compatibleWith(
        Compatibility(
            name = "YouTube",
            packageName = "com.google.android.youtube",
            apkFileType = ApkFileType.APK,
            appIconColor = 0xFF0033,
            targets = listOf(AppTarget(version = null))
        )
    )

    execute {
        var count = 0
        get("res").listFiles().orEmpty()
            .filter { it.name.startsWith("layout") }
            .flatMap { it.listFiles().orEmpty().toList() }
            .filter { file -> ids.any { it in file.readText() } }
            .forEach { file ->
                document("res/${file.parentFile.name}/${file.name}").use { doc ->
                    val nodes = doc.getElementsByTagName("*")
                    for (i in 0 until nodes.length) {
                        val e = nodes.item(i) as Element
                        if (e.getAttribute("android:id").substringAfter('/') in ids) {
                            e.setAttribute("android:layout_width", "0.0dip")
                            e.setAttribute("android:layout_height", "0.0dip")
                            e.setAttribute("android:visibility", "gone")
                            count++
                        }
                    }
                }
            }
        check(count > 0) { "No chat views found" }
    }
}
