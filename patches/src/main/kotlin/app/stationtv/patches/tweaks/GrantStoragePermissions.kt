package app.stationtv.patches.tweaks

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.stationtv.patches.shared.Constants.COMPATIBILITY_STATIONTV
import org.w3c.dom.Element

val grantStoragePermissionsPatch = patch(
    name = "Grant storage permissions",
    description = "Adds external storage permissions to the manifest so the tuner service can detect recording storage. Experimental: the app declares no storage permission and its SD mount check is stubbed, so this alone may not make recording work. The added permissions still have to be granted in Android settings.",
    default = false
) {
    compatibleWith(COMPATIBILITY_STATIONTV)

    execute {
        document("AndroidManifest.xml").use { manifestDocument ->
            val manifest = manifestDocument.documentElement
            val declared = manifest.getElementsByTagName("uses-permission").let { nodes ->
                (0 until nodes.length).map { (nodes.item(it) as Element).getAttribute("android:name") }
            }
            listOf(
                "android.permission.READ_EXTERNAL_STORAGE",
                "android.permission.WRITE_EXTERNAL_STORAGE"
            ).filter { it !in declared }.forEach { permission ->
                val element = manifestDocument.createElement("uses-permission")
                element.setAttribute("android:name", permission)
                manifest.appendChild(element)
            }
        }
    }
}
